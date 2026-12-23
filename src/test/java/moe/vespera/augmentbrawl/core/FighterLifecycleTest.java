package moe.vespera.augmentbrawl.core;

import static moe.vespera.augmentbrawl.core.Augment.*;
import static moe.vespera.augmentbrawl.core.Option.*;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.*;

class FighterLifecycleTest extends Fixture {
    private void nextBattle(boolean overtime, boolean rematch) {
        int now = g.now;
        g.close();
        g =
                new Battle(
                        rules,
                        t,
                        users,
                        Set.of(a.id(), b.id()),
                        this,
                        new Random(7),
                        overtime,
                        rematch,
                        now);
        pose(a, 0, 0, 0);
        pose(b, 0, 0, 2);
    }

    @Test
    void progressionOutlivesDeathAndRoundButCooldownAndFirstCreditOnlyOutliveDeath() {
        rules.set(PROTECTION, 0);
        t.set(P21, "hits", 3);
        give(a, G16, P21, S30);
        assertTrue(swing(a, b));
        hit(a, b, 200);
        assertEquals(6, a.ringHealth());
        assertTrue(a.trigger(S30, g.now));
        var previousFeedback = a.feedback();
        int respawn = rules.seconds(RESPAWN);
        g.laterLife(a, respawn + 1, () -> fail("Expired life executed a delayed effect"));
        g.combat.environment(a, 200);
        assertEquals(respawn, a.respawnIn(g.now));
        advance(respawn + 1);

        assertTrue(a.alive());
        assertEquals(106, a.hp());
        assertNotSame(previousFeedback, a.feedback());
        assertEquals(t.cd(S30) - respawn - 1, a.remaining(S30, g.now));
        pose(a, 0, 0, 0);
        pose(b, 0, 0, 2);
        assertTrue(swing(a, b));
        hit(a, b, 200);
        assertEquals(9, a.ringHealth());
        assertEquals(0, a.growth());
        var totals = a.skillDamage();
        var cards = a.loadout.list();
        nextBattle(false, false);
        assertEquals(cards, a.loadout.list());
        assertEquals(2, a.kills());
        assertEquals(1, a.deaths());
        assertEquals(totals, a.skillDamage());
        assertEquals(200, a.dealt());
        assertEquals(100, a.received());
        assertEquals(109, a.hp());
        assertEquals(0, a.remaining(S30, g.now));
        assertTrue(swing(a, b));
        assertEquals(1, a.growth());
        hit(a, b, 200);
        assertEquals(15, a.ringHealth());
        assertEquals(117, a.maxHealth());
        assertEquals(109, a.hp());
        assertEquals(3, a.trees());
        assertTrue(Readout.preview(a, G01).contains("최대 체력 117 → 151"));
        assertEquals(117, a.maxHealth());
    }

    @Test
    void freshOvertimeResetsPhoenixButRematchOnlyRestoresOrdinaryCooldowns() {
        give(a, P14, S30);
        hit(b, a, 400);
        assertTrue(a.alive());
        assertTrue(a.trigger(S30, g.now));
        nextBattle(true, false);
        assertTrue(a.trigger(S30, g.now));
        assertEquals(Cooldown.State.READY, Cooldown.read(a, users, g.now).getFirst().state());
        hit(b, a, 400);
        assertTrue(a.alive());
        assertTrue(a.protectedFromHits(g.now));
        nextBattle(true, true);
        assertFalse(a.protectedFromHits(g.now));
        assertEquals(Cooldown.State.NEXT_ROUND, Cooldown.read(a, users, g.now).getFirst().state());
        assertTrue(a.trigger(S30, g.now));
        hit(b, a, 400);
        assertFalse(a.alive());
        assertEquals(0, a.respawnIn(g.now));
        assertEquals(0, a.deaths());
        assertEquals(0, b.kills());
    }

    @Test
    void newLifeHasNoPreviousShieldCreditOrRewindSamples() {
        give(a, P29);
        advance(65);
        hit(c, b, 15);
        g.combat.cc(c, b);
        g.combat.shield(a, a, S24, 12, 100);
        a.spawn(new Vec(8, 0, 1), g.now, true);
        b.spawn(b.pos(), g.now, false);
        assertEquals(0, a.shield());
        assertEquals(rules.seconds(REWIND_LOCK), a.remaining(P29, g.now));
        assertEquals(Cooldown.State.WAITING, Cooldown.read(a, users, g.now).getFirst().state());
        hit(a, b, 200);
        assertEquals(0, c.assists());
        assertEquals(1, a.kills());
        assertTrue(helpers.isEmpty());
        advance(rules.seconds(REWIND_LOCK));
        pose(a, 1, 0, 0);
        assertEquals(moe.vespera.augmentbrawl.core.Motion.Result.OK, g.movement().activate(a, 0));
        assertEquals(new Vec(8, 0, 1), a.pos());
    }
}
