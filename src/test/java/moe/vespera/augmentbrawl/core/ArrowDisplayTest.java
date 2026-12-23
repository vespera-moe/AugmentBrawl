package moe.vespera.augmentbrawl.core;

import static moe.vespera.augmentbrawl.core.Augment.*;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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

    @ParameterizedTest
    @CsvSource({"10, 10, 1.6, 5", "15, 15, 2.4, 8.25", "20, 20, 3.2, 12", "30, 20, 3.2, 12"})
    void aimedBodyShotsUseDrawTimeForSpeedAndBowForceForDamage(
            int ticks, int distance, double speed, double damage) {
        // Paper supplies the bow's force curve, not the fraction of the draw completed.
        float draw = ticks / 20f;
        float force = Math.min(1f, (draw * draw + 2 * draw) / 3f);
        pose(b, 0, 0, distance / 2.0);
        Vec start = new Vec(0, 0, -distance / 2.0);
        Vec aim = b.pos().up(.9).minus(start.up(1.62));
        pose(a, start, aim, Vec.ZERO, true, false, false);
        assertTrue(g.flights.bow(a, force));
        assertEquals(speed, frames.getFirst().velocity().length(), 1e-6);
        advance(10);
        assertEquals(1, events.size());
        assertEquals(100 - damage, b.hp(), 1e-6);
        assertEquals(ticks >= 20, fullDrawTrails > 0);
    }

    @Test
    void aFullDrawCanLeadAStrafingOpponentAtTwentyBlocks() {
        // At 5 blocks/s the target has moved 1.75 blocks by the seventh tick.
        pose(a, new Vec(0, 0, -10), new Vec(1.75, -.72, 20), Vec.ZERO, true, false, false);
        pose(b, 0, 0, 10);
        assertTrue(g.flights.bow(a, 1));
        for (int tick = 1; tick <= 7; tick++) {
            assertEquals(100, b.hp(), 1e-6);
            pose(b, tick * .25, 0, 10);
            advance(1);
        }
        assertEquals(88, b.hp(), 1e-6);
        assertEquals(1, events.size());
    }

    @Test
    void fasterPartialDrawDoesNotUnlockChargedAugments() {
        give(a, P11, G34);
        assertTrue(g.flights.bow(a, .6875));
        advance(20);
        assertEquals(1, events.size());
        assertEquals(0, a.remaining(G34, g.now));
        assertFalse(b.sleeping(g.now));
        assertEquals(0, fullDrawTrails);
    }

    @Test
    void aLongShotStillNeedsAnElevatedAim() {
        pose(a, 0, 0, -12.5);
        pose(b, 0, 0, 12.5);
        pose(a, a.pos(), new Vec(0, -.72, 25), Vec.ZERO, true, false, false);
        assertTrue(g.flights.bow(a, 1));
        advance(12);
        assertTrue(events.isEmpty());
        assertEquals(0, g.flights.size());
        pose(a, 0, 0, -12.5);
        assertTrue(g.flights.bow(a, 1));
        advance(10);
        assertEquals(88, b.hp(), 1e-6);
    }

    @Test
    void machineGunKeepsItsSpeedWithAndWithoutWindFletching() {
        give(a, P31);
        assertTrue(g.flights.holdBow(a, 7));
        assertEquals(2.8, frames.getLast().velocity().length(), 1e-8);
        advance(7);
        give(a, G27);
        assertTrue(g.flights.holdBow(a, 14));
        assertEquals(2.8 * 1.3, frames.getLast().velocity().length(), 1e-8);
        advance(1);
        assertEquals(100 - 2 * 12 * .45, b.hp(), 1e-6);
    }

    @Test
    void invalidDrawsDoNotLaunchProjectiles() {
        for (double force : new double[] {0, -.1, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertFalse(g.flights.bow(a, force));
        }
        assertEquals(0, g.flights.size());
        assertTrue(frames.isEmpty());
    }

    @Test
    void aCloseShotIsVisibleFromReleaseEvenWhenItHitsWithinTheFirstTick() {
        assertTrue(g.flights.bow(a, 1));
        assertEquals(1, actors.size());
        assertTrue(actors.containsValue(Model.ARROW));
        assertEquals(a.eye(), frames.getFirst().pos());
        assertEquals(a.aim().times(3.2), frames.getFirst().velocity());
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
            assertEquals(3.2 * 1.3, start.velocity().length(), 1e-8);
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
