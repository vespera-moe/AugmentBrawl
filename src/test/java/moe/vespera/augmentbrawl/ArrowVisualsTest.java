package moe.vespera.augmentbrawl;

import static org.junit.jupiter.api.Assertions.*;

import moe.vespera.augmentbrawl.ArrowVisuals.Frame;
import moe.vespera.augmentbrawl.ArrowVisuals.Packet;
import moe.vespera.augmentbrawl.core.Vec;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.*;
import org.mockbukkit.mockbukkit.*;

import java.util.*;
import java.util.logging.*;

class ArrowVisualsTest {
    private static final Vec EAST = new Vec(2.8, 0, 0);

    @Test
    void arrowRotationsPointAlongTheVelocityForEveryQuadrantAndSteepShots() {
        for (double x : new double[] {-1, 0, 1})
            for (double y : new double[] {-1, 0, 1})
                for (double z : new double[] {-1, 0, 1}) {
                    Vec v = new Vec(x, y, z);
                    if (v.length() == 0) continue;
                    Frame frame = Frame.at(new Vec(3, 1.6, 4), v, false);
                    assertEquals(new Vec(3, Terrain.BASE + 1.6, 4), frame.position());
                    assertEquals(v, frame.motion());
                    double yaw = Math.toRadians(frame.yaw()), pitch = Math.toRadians(frame.pitch());
                    Vec axis =
                            new Vec(
                                    Math.sin(yaw) * Math.cos(pitch),
                                    Math.sin(pitch),
                                    Math.cos(yaw) * Math.cos(pitch));
                    assertEquals(0, axis.distance(v.unit()), 1e-6);
                    Frame held = Frame.at(Vec.ZERO, v, true);
                    assertEquals(Vec.ZERO, held.motion());
                    assertEquals(frame.yaw(), held.yaw());
                    assertEquals(frame.pitch(), held.pitch());
                }
    }

    private static final class Capture implements ArrowVisuals.Transport {
        final List<String> messages = new ArrayList<>();
        int id, moves, spawns, removes, shooter;
        boolean incompatible;

        @Override
        public int nextId() {
            return ++id;
        }

        private Packet packet(String kind, int id) {
            return viewer -> messages.add(kind + id + "/" + viewer.getName());
        }

        @Override
        public Packet spawn(int id, UUID uuid, int owner, Frame frame) {
            spawns++;
            shooter = owner;
            return packet("+", id);
        }

        @Override
        public Packet move(int id, Frame frame) throws ReflectiveOperationException {
            if (incompatible) throw new NoSuchMethodException("unavailable protocol");
            moves++;
            return packet(">", id);
        }

        @Override
        public Packet remove(int id) {
            removes++;
            return packet("-", id);
        }
    }

    @Nested
    class Audience {
        private ServerMock server;
        private World world, other;
        private Player owner, viewer;
        private Capture capture;
        private ArrowVisuals arrows;

        @BeforeEach
        void open() {
            server = MockBukkit.mock(new PackServerMock());
            world = server.addSimpleWorld("arena");
            other = server.addSimpleWorld("lobby");
            owner = server.addPlayer("Owner");
            viewer = server.addPlayer("Viewer");
            owner.teleport(world.getSpawnLocation());
            viewer.teleport(other.getSpawnLocation());
            capture = new Capture();
            Logger log = Logger.getAnonymousLogger();
            log.setLevel(Level.OFF);
            arrows = new ArrowVisuals(world, log, capture);
        }

        @AfterEach
        void close() {
            MockBukkit.unmock();
        }

        @Test
        void enteringViewersGetASpawnBeforeMovementAndLeavingViewersReceiveNoMoreUpdates() {
            arrows.show(10, owner, Vec.ZERO, EAST, false);
            assertEquals(owner.getEntityId(), capture.shooter);
            assertEquals(List.of("+1/Owner"), capture.messages);
            viewer.teleport(world.getSpawnLocation());
            arrows.show(10, owner, EAST, EAST, false);
            assertTrue(capture.messages.contains(">1/Owner"));
            assertTrue(capture.messages.contains("+1/Viewer"));
            viewer.teleport(other.getSpawnLocation());
            arrows.show(10, owner, EAST, EAST, true);
            arrows.hide(10);
            arrows.hide(10);
            arrows.clear();
            assertEquals(5, capture.messages.size());
            assertEquals("-1/Owner", capture.messages.getLast());
            assertEquals(1, capture.removes);
        }

        @Test
        void turningAndRoundCleanupCannotReuseAnOldClientEntityOrLeakOne() {
            viewer.teleport(world.getSpawnLocation());
            arrows.show(10, owner, Vec.ZERO, EAST, false);
            arrows.show(10, owner, EAST, EAST, false);
            assertEquals(1, capture.spawns);
            assertEquals(1, capture.moves);
            arrows.hide(10);
            arrows.show(10, owner, EAST, EAST.times(-1), true);
            arrows.show(11, owner, Vec.ZERO, EAST, false);
            arrows.clear();
            arrows.clear();
            assertEquals(3, capture.id);
            assertEquals(3, capture.removes);
            for (Player p : List.of(owner, viewer)) {
                for (int id = 1; id <= 3; id++) {
                    assertEquals(
                            1,
                            Collections.frequency(capture.messages, "+" + id + "/" + p.getName()));
                    assertEquals(
                            1,
                            Collections.frequency(capture.messages, "-" + id + "/" + p.getName()));
                }
            }
        }

        @Test
        void incompatibleMovementCleansUpAndCannotSpawnServerArrowsOrBreakTheRound() {
            arrows.show(1, owner, Vec.ZERO, EAST, false);
            arrows.show(2, owner, Vec.ZERO, EAST, false);
            capture.incompatible = true;
            assertDoesNotThrow(() -> arrows.show(1, owner, EAST, EAST, false));
            arrows.show(3, owner, Vec.ZERO, EAST, false);
            assertEquals(2, capture.spawns);
            assertEquals(2, capture.removes);
            assertTrue(
                    world.getEntities().stream()
                            .noneMatch(e -> e instanceof org.bukkit.entity.Projectile));
        }
    }
}
