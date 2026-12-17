package moe.vespera.augmentbrawl;

import moe.vespera.augmentbrawl.core.Vec;

import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Client-only vanilla arrows. Flights owns every collision and the lifetime of each key. */
final class ArrowVisuals {
    // Arrow rotations use the opposite signs to Bukkit's player look rotations.
    record Frame(Vec position, Vec motion, float yaw, float pitch) {
        static Frame at(Vec pos, Vec velocity, boolean held) {
            double horizontal = Math.hypot(velocity.x(), velocity.z());
            float yaw = (float) Math.toDegrees(Math.atan2(velocity.x(), velocity.z()));
            float pitch = (float) Math.toDegrees(Math.atan2(velocity.y(), horizontal));
            return new Frame(pos.up(Terrain.BASE), held ? Vec.ZERO : velocity, yaw, pitch);
        }
    }

    interface Packet {
        void send(Player player) throws ReflectiveOperationException;
    }

    interface Transport {
        int nextId() throws ReflectiveOperationException;

        Packet spawn(int id, UUID uuid, int owner, Frame frame) throws ReflectiveOperationException;

        Packet move(int id, Frame frame) throws ReflectiveOperationException;

        Packet remove(int id) throws ReflectiveOperationException;
    }

    private static final class Shot {
        final int id;
        final UUID uuid = UUID.randomUUID();
        final Set<Player> viewers = Collections.newSetFromMap(new IdentityHashMap<>());

        Shot(int id) {
            this.id = id;
        }
    }

    private final Map<Long, Shot> live = new HashMap<>();
    private final World world;
    private final Logger logger;
    private Transport packets;
    private boolean failed;

    ArrowVisuals(World world, Logger logger, Transport transport) {
        this.world = world;
        this.logger = logger;
        this.packets = transport;
    }

    void show(long key, Player owner, Vec pos, Vec velocity, boolean held) {
        if (failed) return;
        try {
            if (packets == null) packets = new ArrowPackets();
            Shot shot = live.get(key);
            if (shot == null) {
                shot = new Shot(packets.nextId());
                live.put(key, shot);
            }
            Frame frame = Frame.at(pos, velocity, held);
            Packet spawn = null, move = null;
            shot.viewers.removeIf(p -> !p.isOnline() || p.getWorld() != world);
            for (Player viewer : world.getPlayers()) {
                if (shot.viewers.add(viewer)) {
                    if (spawn == null)
                        spawn =
                                packets.spawn(
                                        shot.id,
                                        shot.uuid,
                                        owner == null ? 0 : owner.getEntityId(),
                                        frame);
                    spawn.send(viewer);
                } else {
                    if (move == null) move = packets.move(shot.id, frame);
                    move.send(viewer);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            // A protocol change must never terminate a round or enable native damage.
            fail(ex);
            clear();
        }
    }

    void hide(long key) {
        Shot shot = live.remove(key);
        if (shot == null) return;
        Packet remove = null;
        for (Player viewer : shot.viewers) {
            if (!viewer.isOnline() || viewer.getWorld() != world) continue;
            try {
                if (remove == null) remove = packets.remove(shot.id);
                remove.send(viewer);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
                fail(ex);
            }
        }
    }

    void clear() {
        for (long key : List.copyOf(live.keySet())) hide(key);
    }

    private void fail(Throwable ex) {
        if (!failed) logger.log(Level.WARNING, "3D 화살 표시 오류 · 이번 경기는 궤적과 피해 판정만 유지합니다.", ex);
        failed = true;
    }
}
