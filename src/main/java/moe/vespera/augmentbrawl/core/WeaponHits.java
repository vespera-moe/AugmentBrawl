package moe.vespera.augmentbrawl.core;

import static moe.vespera.augmentbrawl.core.Arena.Cue.*;
import static moe.vespera.augmentbrawl.core.Augment.*;

import java.util.*;

/** Resolves direct weapon bonuses before Combat applies the same defenses as other hits. */
final class WeaponHits {
    record Damage(double amount, boolean critical) {}

    private final Battle g;
    private final Tuning t;

    WeaponHits(Battle g) {
        this.g = g;
        t = g.t;
    }

    Damage resolve(Fighter f, Fighter e, Combat.Hit h, double base, Volley shot, boolean full) {
        boolean first = shot == null || shot.counted.add(e.id());
        double factor = criticalFactor(f, e, shot, first);
        double amount = weaponBase(f, e, h, base, shot, first) * factor;
        if (first) amount = firstContact(f, e, h, amount);
        amount = shot == null ? sword(f, e, h, amount, full) : arrow(f, e, h, amount, shot);
        return new Damage(amount, factor > 1);
    }

    // Outbound and returning fragments share one roll per victim in a volley.
    private double criticalFactor(Fighter f, Fighter e, Volley shot, boolean first) {
        if (!first) return shot.crit.getOrDefault(e.id(), 1.0);
        boolean rolled = g.random.nextDouble() < f.crit();
        boolean fourth = f.has(G23) && ++f.life.every4 % 4 == 0;
        double factor =
                rolled || fourth
                        ? f.critFactor() + (rolled && fourth ? t.v(G23, "critBonus") : 0)
                        : 1;
        if (shot != null) shot.crit.put(e.id(), factor);
        return factor;
    }

    private double weaponBase(
            Fighter f, Fighter e, Combat.Hit h, double base, Volley shot, boolean first) {
        boolean sword = shot == null;
        if (sword && f.has(P05) && f.pos().distance(e.pos()) > t.v(P05, "distance")) {
            base *= 1 + t.pct(P05, "bonus");
            g.arena.cue(COMBO, e.pos().up(1.1));
        }
        // Compare feet, never the arrow origin at eye height. Keep the bonus on the direct
        // weapon component so on-hit damage and explosions do not gain a second multiplier.
        double feetY = sword ? h.origin().y() : shot.releaseY;
        if (f.has(S15) && e.pos().y() - feetY >= t.v(S15, "gap")) {
            base *= 1 + t.pct(S15, "bonus");
            if (first) g.arena.signal(f, S15, e.pos().up(e.bodyHeight() * .65));
        }
        return base;
    }

    private double firstContact(Fighter f, Fighter e, Combat.Hit h, double amount) {
        boolean sword = h.melee();
        var life = f.life;
        int now = g.now;
        if (f.has(S17)
                && life.comboType == (sword ? 2 : 1)
                && now - life.lastSwap <= t.ticks(S17, "window")) {
            amount += t.v(S17, "damage");
            g.arena.cue(COMBO, e.pos().up(1));
        }
        life.comboType = sword ? 1 : 2;
        life.lastSwap = now;
        if (f.has(S20)) {
            Deque<Integer> hits = life.third.computeIfAbsent(e.id(), k -> new ArrayDeque<>());
            hits.addLast(now);
            while (!hits.isEmpty() && now - hits.getFirst() > t.ticks(S20, "window"))
                hits.removeFirst();
            if (hits.size() >= t.count(S20, "hits")) {
                amount += t.v(S20, "damage");
                g.arena.cue(CHIME, e.pos().up(1));
                hits.clear();
            }
        }
        if (f.has(S18) && life.firstSnow) {
            life.firstSnow = false;
            g.combat.slow(f, e, S18);
        }
        if (f.has(P28) && life.echoExpire > now) {
            if (life.saved > 0) {
                g.arena.link(P28, f.pos().up(1), e.pos().up(1));
                g.arena.cue(RELEASE, e.pos().up(1));
            }
            amount += life.saved;
            life.saved = 0;
        }
        if (f.has(P21) && f.progress.mine(t.count(P21, "hits"))) {
            g.arena.cue(ORE, f.pos().up(.55));
        }
        if (f.has(P23) && ++life.twilightHits % 3 == 0 && f.trigger(P23, now))
            g.fields.zone(f, P23, e.pos(), h.path().child(f, P23));
        return amount;
    }

    private double sword(Fighter f, Fighter e, Combat.Hit h, double amount, boolean full) {
        var life = f.life;
        int now = g.now;
        if (f.has(G11) && life.aimUntil > now && f.trigger(G11, now)) {
            amount += t.v(G11, "damage");
            life.aimUntil = 0;
            g.combat.slow(f, e, G11);
        }
        if (f.has(G13)
                && (f.has(P24) ? ++life.shieldHits >= t.count(G13, "hits") : full)
                && f.trigger(G13, now)) {
            life.shieldHits = 0;
            g.arena.ring(G13, f.pos(), t.v(G13, "radius"));
            g.in(
                    f.pos(),
                    t.v(G13, "radius"),
                    other -> {
                        if (f.ally(other))
                            g.combat.shield(
                                    f, other, G13, t.v(G13, "shield"), t.ticks(G13, "time"));
                    });
        }
        g.skills.sword(f, e, h.path(), amount);
        // Keep Giant's Heart out of the copy made for P09 and the critical-hit multiplier.
        if (f.grounded
                && f.ready(P01, now)
                && (f.has(P24) ? ++life.giantHits >= t.count(P01, "hits") : full)) {
            f.trigger(P01, now);
            life.giantHits = 0;
            life.giantShown = false;
            amount += f.giantDamage();
            g.arena.cue(GIANT_STRIKE, e.pos().up(.18));
        }
        if (full && f.has(S02)) g.arena.signal(f, S02, e.pos().up(e.bodyHeight() * .45));
        return amount;
    }

    private double arrow(Fighter f, Fighter e, Combat.Hit h, double amount, Volley shot) {
        var life = f.life;
        int now = g.now;
        if (shot.airborne && !shot.raised && f.trigger(G12, now)) {
            shot.raised = true;
            g.arena.cue(JUMP, f.pos());
            amount += t.v(G12, "damage");
            g.arena.velocity(
                    f, new Vec(0, .42 * Math.sqrt(t.v(G12, "lift")), 0), Arena.Motion.VERTICAL);
        }
        if (f.has(G15) && e.life.consumeArrowMark(f.id(), now)) {
            amount += t.v(G15, "damage");
            g.arena.cue(ICY, e.pos().up(1));
            life.snow = Math.min(f.snowCap(), life.snow + t.count(G15, "refund"));
            if (life.snow >= f.snowCap()) life.snowAt = 0;
        }
        if (f.has(S27)) g.arena.mark(f, e, t.ticks(S27, "time"));
        if (!shot.ricochetChecked && f.has(G24)) {
            shot.ricochetChecked = true;
            if (++life.arrowHits % 2 == 0) {
                Fighter other = g.nearestEnemy(f, e.pos(), t.v(G24, "radius"), Set.of(e.id()));
                if (other == null) {
                    amount += t.v(G24, "damage");
                    g.arena.cue(COMBO, e.pos().up(1));
                } else {
                    double bounce = amount * t.pct(G24, "ratio");
                    Vec start = e.pos();
                    g.combat.straight(f, other, G24, bounce, h.path().child(f, G24), start, null);
                }
            }
        }
        if (shot.sleep && !shot.slept && h.skill() != P11 && f.ready(G34, now))
            shot.slept = g.skills.drowsy(f, e);
        return amount;
    }
}
