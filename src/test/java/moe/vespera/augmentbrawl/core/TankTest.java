package moe.vespera.augmentbrawl.core;

import static moe.vespera.augmentbrawl.core.Augment.*;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.*;

class TankTest extends Fixture {
    private final List<Augment> signals = new ArrayList<>();
    private final List<Cue> cues = new ArrayList<>();

    @Override
    public void signal(Fighter f, Augment card, Vec at) {
        signals.add(card);
    }

    @Override
    public void cue(Cue cue, Vec at) {
        cues.add(cue);
    }

    @Test
    void firstKillSubsequentAssistAndKillGrowMaxOnlyAndSurviveRespawn() {
        give(a, G16);
        hit(a, b, 100);
        assertEquals(106, a.maxHealth());
        assertEquals(100, a.hp());
        assertTrue(a.feedback().ready(a, g).contains("최대 체력 +6 · 누적 +6"));
        b.spawn(b.pos(), g.now, false);
        hit(a, b, 21);
        hit(c, b, 99);
        assertEquals(108, a.maxHealth());
        assertEquals(100, a.hp());
        assertTrue(a.feedback().ready(a, g).contains("최대 체력 +2 · 누적 +8"));
        a.spawn(a.pos(), g.now, true);
        assertEquals(108, a.hp());
        b.spawn(b.pos(), g.now, false);
        hit(a, b, 100);
        assertEquals(111, a.maxHealth());
        assertEquals(108, a.hp());
        assertEquals(3, a.trees());
        assertEquals(1, Collections.frequency(cues, Cue.GROW));
        assertEquals(2, Collections.frequency(signals, G16));
        assertTrue(a.feedback().ready(a, g).contains("최대 체력 +3 · 누적 +11"));
        assertTrue(Readout.preview(a, G01).contains("최대 체력 111 → 145"));
    }

    @Test
    void latePickDoesNotAwardPastKillsAndUsesTunedRates() {
        hit(a, b, 100);
        give(a, G16);
        t.set(G16, "first", 8);
        t.set(G16, "assist", 2.5);
        t.set(G16, "kill", 4);
        for (int i = 0; i < 2; i++) {
            b.spawn(b.pos(), g.now, false);
            hit(a, b, 20);
            hit(c, b, 100);
        }
        assertEquals(110.5, a.maxHealth());
        b.spawn(b.pos(), g.now, false);
        hit(a, b, 100);
        assertEquals(114.5, a.maxHealth());
        assertEquals(3, a.trees());
    }

    @Test
    void oakRequiresDirectHealthLossReplacesPenaltyAndCannotRefresh() {
        give(a, G01);
        assertEquals(.96, a.speed(g.now), 1e-8);
        g.combat.shield(a, a, G13, 12, 40);
        assertTrue(g.flights.bow(b, 1));
        advance(1);
        assertEquals(134, a.hp());
        assertTrue(a.ready(G01, g.now));
        hit(b, a, 2);
        g.combat.effect(b, a, G31, 2, g.path(), true, a.pos());
        assertTrue(a.ready(G01, g.now));
        advance(5);
        assertTrue(g.flights.bow(b, 1));
        advance(1);
        assertEquals(1.12, a.speed(g.now), 1e-8);
        assertEquals(180, a.remaining(G01, g.now));
        advance(10);
        assertTrue(g.flights.bow(b, 1));
        advance(39);
        assertEquals(1.12, a.speed(g.now), 1e-8);
        advance(1);
        assertEquals(.96, a.speed(g.now), 1e-8);
        assertEquals(130, a.remaining(G01, g.now));
        advance(130);
        assertTrue(a.ready(G01, g.now));
        assertEquals(1, Collections.frequency(signals, G01));
    }

    @Test
    void oakCombinesWithOtherModifiersAndLosesOnlyTheBuffOnRespawn() {
        give(a, P01, G01, S04);
        double other = 1 - t.pct(P01, "penalty") + t.pct(S04, "speed");
        assertTrue(g.flights.bow(b, 1));
        advance(1);
        assertEquals(other + .12, a.speed(g.now), 1e-8);
        a.spawn(a.pos(), g.now, true);
        assertEquals(other - .04, a.speed(g.now), 1e-8);
        assertEquals(180, a.remaining(G01, g.now));
    }

    @Test
    void giantRequiresGroundAndFullChargeAndStartsAtTheRealHit() {
        give(a, P01, G01, S01);
        assertEquals(209, a.maxHealth());
        assertEquals(12, a.sword());
        pose(a, 0, .35, 0);
        assertTrue(swing(a, b));
        assertEquals(88, b.hp());
        assertTrue(a.ready(P01, g.now));
        advance(5);
        pose(a, 0, 0, 0);
        assertTrue(g.combat.swing(a, b, .98));
        assertTrue(a.ready(P01, g.now));
        assertFalse(swing(a, b));
        advance(5);
        double hp = b.hp();
        assertTrue(swing(a, b));
        assertEquals(hp - 12 - 10.45, b.hp(), 1e-8);
        assertEquals(50, a.remaining(P01, g.now));
        advance(44);
        assertTrue(swing(a, b));
        assertEquals(hp - 24 - 10.45, b.hp(), 1e-8);
        advance(6);
        assertTrue(swing(a, b));
        assertEquals(hp - 36 - 20.9, b.hp(), 1e-8);
        assertEquals(2, Collections.frequency(cues, Cue.GIANT_STRIKE));
    }

    @Test
    void giantAndFastSwordDoNotBankAirborneBlockedOrCoolingHits() {
        give(a, P01, P24);
        pose(a, 0, .35, 0);
        assertTrue(swing(a, b));
        advance(5);
        pose(a, 0, 0, 0);
        for (int i = 0; i < 2; i++) {
            assertTrue(g.combat.swing(a, b, 0));
            assertFalse(swing(a, b));
            advance(5);
        }
        assertTrue(a.giantPrimed(g.now));
        assertTrue(a.feedback().ready(a, g).contains("강타"));
        assertTrue(g.combat.swing(a, b, 0));
        assertEquals(100 - 4 * 5.4 - 7.85, b.hp(), 1e-8);
        assertEquals(50, a.remaining(P01, g.now));
        for (int i = 0; i < 3; i++) {
            advance(5);
            assertTrue(swing(a, b));
        }
        advance(35);
        assertEquals(0, a.life.giantHits);
        assertTrue(swing(a, b));
        assertEquals(1, Collections.frequency(cues, Cue.GIANT_STRIKE));
        assertEquals(1, Collections.frequency(signals, P01));
        assertEquals(1, a.life.giantHits);
        a.spawn(a.pos(), g.now, true);
        assertEquals(0, a.life.giantHits);
    }

    @Test
    void giantUsesLiveHealthWithoutCritOrHeightMultiplyingTheProc() {
        give(a, G16, S15, P01, S05);
        t.set(S05, "crit", 100);
        hit(a, b, 100);
        b.spawn(b.pos(), g.now, false);
        pose(b, 0, 1, 2);
        assertEquals(163, a.maxHealth());
        assertEquals(8.15, a.giantDamage(), 1e-8);
        assertTrue(swing(a, b));
        assertEquals(100 - 12 * 1.2 * 1.5 - 8.15, b.hp(), 1e-8);
        assertEquals(2, events.size());
    }
}
