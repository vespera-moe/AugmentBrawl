package moe.vespera.augmentbrawl.core;

import static moe.vespera.augmentbrawl.core.Augment.*;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.*;

class HitResolutionTest extends Fixture {
    private final List<String> order = new ArrayList<>();
    private final List<Double> shields = new ArrayList<>();
    private final List<Double> damage = new ArrayList<>();

    @Override
    public void hit(
            Fighter from,
            Fighter victim,
            Combat.Hit h,
            double absorbed,
            double lost,
            boolean crit) {
        super.hit(from, victim, h, absorbed, lost, crit);
        order.add("hit");
        shields.add(absorbed);
        damage.add(lost);
        assertEquals(
                victim.received(), damage.stream().mapToDouble(Double::doubleValue).sum(), 1e-8);
    }

    @Override
    public void cue(Cue cue, Vec pos) {
        if (cue == Cue.HIT || cue == Cue.CRITICAL || cue == Cue.PHOENIX) order.add(cue.name());
    }

    @Override
    public void velocity(Fighter target, Vec delta, Motion motion) {
        super.velocity(target, delta, motion);
        order.add("push");
    }

    @Override
    public void down(Fighter target, Fighter attacker, List<Fighter> assists, boolean overtime) {
        super.down(target, attacker, assists, overtime);
        order.add("down");
    }

    @Test
    void shieldOnlyHitStillHasContactButNoHealingOrDamageCredit() {
        give(a, S09);
        a.life.hp = 50;
        g.combat.shield(b, b, S24, 16, 100);
        assertTrue(swing(a, b));
        assertEquals(List.of("hit", "HIT", "push"), order);
        assertEquals(List.of(12.0), shields);
        assertEquals(List.of(0.0), damage);
        assertEquals(4, b.shield());
        assertEquals(0, a.dealt());
        assertEquals(0, a.healed());
        assertFalse(swing(a, b));
        assertEquals(1, events.size());

        advance(5);
        assertTrue(swing(a, b));
        assertEquals(List.of(12.0, 4.0), shields);
        assertEquals(List.of(0.0, 8.0), damage);
        assertEquals(8, a.dealt());
        assertEquals(50.48, a.hp(), 1e-8);
    }

    @Test
    void lethalHitIsReportedBeforeSurvivalOrDeathAndOverkillDoesNotCount() {
        give(b, P14);
        hit(a, b, 500);
        assertEquals(List.of("hit", "HIT", "PHOENIX"), order);
        assertEquals(0, a.kills());
        double remaining = b.hp();
        hit(a, b, 500);
        assertEquals(1, events.size());
        advance(t.ticks(P14, "time"));
        hit(a, b, 500);
        assertEquals(List.of("hit", "HIT", "PHOENIX", "hit", "HIT", "down"), order);
        assertEquals(List.of(100.0, remaining), damage);
        assertEquals(100 + remaining, a.dealt());
        assertEquals(a.dealt(), a.skillDamage().get(P08));
        assertEquals(1, a.kills());
        assertEquals(1, b.deaths());
        assertEquals(0, moves);
    }

    @Test
    void environmentDoesNotStartAnAttackOrGrantReactiveShields() {
        give(b, S24, P17);
        g.combat.environment(b, 8);
        assertEquals(List.of("hit", "HIT"), order);
        assertEquals(92, b.hp());
        assertEquals(0, b.shield());
        assertTrue(b.ready(S24, g.now));
        assertEquals(0, moves);
        assertEquals(Combat.Type.BORDER, events.getFirst().type());
    }
}
