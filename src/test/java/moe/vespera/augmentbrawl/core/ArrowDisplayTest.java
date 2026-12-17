package moe.vespera.augmentbrawl.core;

import static moe.vespera.augmentbrawl.core.Augment.*;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.*;

class ArrowDisplayTest extends Fixture {
    private int fullDrawTrails;

    @Override
    public void fullDrawTrail(Fighter shooter, Vec from, Vec to) {
        fullDrawTrails++;
    }

    @Test
    void partialDrawHasNoFullDrawSparkles() {
        assertTrue(g.flights.bow(a, .8));
        advance(2);
        assertEquals(0, fullDrawTrails);
    }

    private record Frame(
            long key, Fighter owner, Model type, Vec pos, Vec velocity, boolean held) {}

    private final List<Frame> frames = new ArrayList<>();

    @Override
    public void arrow(long key, Fighter shooter, Model type, Vec pos, Vec velocity, boolean held) {
        frames.add(new Frame(key, shooter, type, pos, velocity, held));
        model(key, type, pos, velocity.unit());
    }

    @Test
    void aCloseShotIsVisibleFromReleaseEvenWhenItHitsWithinTheFirstTick() {
        assertTrue(g.flights.bow(a, 1));
        assertEquals(1, actors.size());
        assertTrue(actors.containsValue(Model.ARROW));
        assertEquals(a.eye(), frames.getFirst().pos());
        assertEquals(a.aim().times(2.8), frames.getFirst().velocity());
        advance(1);
        assertEquals(1, fullDrawTrails);
        assertTrue(actors.isEmpty());
        assertEquals(88, b.hp(), 1e-8);
        assertEquals(1, events.size());
    }

    @Test
    void fanUsesActualDivergingVelocitiesAndDragsDownWhilePiercingAnEnemy() {
        give(a, P25, G27);
        assertTrue(g.flights.bow(a, 1));
        assertEquals(3, frames.size());
        assertEquals(3, frames.stream().map(Frame::key).distinct().count());
        assertEquals(3, frames.stream().map(Frame::velocity).distinct().count());
        advance(1);
        for (int i = 0; i < 3; i++) {
            Frame start = frames.get(i);
            Frame next = frames.get(i + 3);
            assertSame(a, start.owner());
            assertEquals(2.8 * 1.3, start.velocity().length(), 1e-8);
            assertEquals(start.key(), next.key());
            assertEquals(0, start.pos().add(start.velocity()).distance(next.pos()), 1e-8);
            assertEquals(start.velocity().times(.99).up(-.05), next.velocity());
            assertFalse(next.held());
        }
        assertTrue(b.hp() < 100);
        g.close();
        assertTrue(actors.isEmpty());
    }

    @Test
    void returnFacesTheMovingShooterWhileHeldThenUsesTheActualHomingSpeed() {
        give(a, P11);
        pose(b, 0, 0, 7);
        assertTrue(g.flights.bow(a, 1));
        advance(3);
        Frame impact = frames.getLast();
        assertTrue(impact.held());
        assertTrue(impact.velocity().z() < 0);
        pose(a, 1, 0, 0);
        advance(t.ticks(P11, "delay") - 1);
        Frame waiting = frames.getLast();
        assertEquals(impact.pos(), waiting.pos());
        assertTrue(waiting.held());
        assertTrue(waiting.velocity().x() > 0);
        assertEquals(t.ticks(P11, "delay"), frames.stream().filter(Frame::held).count());
        advance(1);
        Frame departing = frames.getLast();
        assertFalse(departing.held());
        assertEquals(2.4, departing.velocity().length(), 1e-8);
        advance(1);
        assertEquals(
                0,
                departing.pos().add(departing.velocity()).distance(frames.getLast().pos()),
                1e-8);
        advance(6);
        assertTrue(actors.isEmpty());
        assertEquals(2, events.size());
    }

    @Test
    void reflectionStartsANewArrowEvenWhenTheDefenderNormallyFiresRockets() {
        give(b, G26, P32);
        g.flights.armSwing(b);
        assertTrue(g.flights.bow(a, 1));
        advance(1);
        assertEquals(2, frames.size());
        Frame reflected = frames.getLast();
        assertSame(b, reflected.owner());
        assertEquals(Model.ARROW, reflected.type());
        assertNotEquals(frames.getFirst().key(), reflected.key());
        assertTrue(reflected.velocity().z() < 0);
        assertEquals(Set.of(reflected.key()), actors.keySet());
        advance(1);
        assertTrue(actors.isEmpty());
        assertEquals(1, events.size());
        assertEquals(G26, events.getFirst().skill());
    }

    @Test
    void rainUsesItsActualVerticalSpeedButRocketShowersKeepTheirOwnModels() {
        give(a, G31);
        assertTrue(g.flights.bow(a, 1));
        advance(32);
        var drops = frames.stream().filter(f -> f.type() == Model.RAIN_ARROW).toList();
        assertEquals(t.count(G31, "arrows"), drops.stream().map(Frame::key).distinct().count());
        for (Frame drop : drops) {
            assertSame(a, drop.owner());
            assertEquals(new Vec(0, -.875, 0), drop.velocity());
        }
        assertTrue(actors.isEmpty());
        advance(t.cd(G31));
        give(a, P32, P11, P25);
        frames.clear();
        assertTrue(g.flights.bow(a, 1));
        advance(5);
        assertTrue(actors.containsValue(Model.RAIN_ROCKET));
        advance(40);
        assertTrue(frames.isEmpty());
        assertTrue(actors.isEmpty());
    }
}
