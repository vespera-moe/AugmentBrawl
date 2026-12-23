package moe.vespera.augmentbrawl.core;

import static moe.vespera.augmentbrawl.core.Arena.Cue.*;
import static moe.vespera.augmentbrawl.core.Augment.*;
import static moe.vespera.augmentbrawl.core.Option.*;

import java.util.*;

/** One damage gateway for native input, delayed damage, projectiles and area effects. */
public final class Combat {
    public enum Type {
        SWORD,
        ARROW,
        ECHO,
        EFFECT,
        PROJECTILE,
        BORDER
    }

    public enum SwordStrike {
        WEAK,
        STRONG,
        SPRINT
    }

    /** Sharing is local to the first direct hit and explosion of one physical rocket. */
    static final class Rocket {
        final Fighter victim;
        double raw;
        boolean hurt, rang;

        Rocket(Fighter f) {
            victim = f;
        }
    }

    public record Hit(
            Type type,
            Augment skill,
            Path path,
            Vec origin,
            SwordStrike swordStrike,
            Rocket rocket,
            Vec firedFrom) {
        public Hit(Type type, Augment skill, Path path, Vec origin, SwordStrike strike) {
            this(type, skill, path, origin, strike, null, null);
        }

        Hit(Type type, Augment skill, Path path, Vec origin) {
            this(type, skill, path, origin, null);
        }

        public boolean projectile() {
            return type == Type.ARROW || type == Type.PROJECTILE;
        }

        public boolean melee() {
            return type == Type.SWORD || type == Type.ECHO;
        }
    }

    private final Battle g;
    private final Tuning t;
    private final WeaponHits weapons;
    private final Defenses defense;
    private final OnHit effects;

    Combat(Battle g) {
        this.g = g;
        t = g.t;
        weapons = new WeaponHits(g);
        defense = new Defenses(g, this);
        effects = new OnHit(g, this);
    }

    boolean valid(Fighter from, Fighter to) {
        return from != null
                && from.playing()
                && to.alive()
                && !from.ally(to)
                && !to.protectedFromHits(g.now);
    }

    private static final UUID GLOBAL = new UUID(0, 0);

    private boolean acceptDirect(Fighter from, Fighter to, boolean sword) {
        if (!valid(from, to) || !from.alive()) return false;
        int mode = g.rules.get(IMMUNITY);
        int duration = mode == 2 ? 0 : g.rules.get(HIT_TICKS);
        UUID id = mode == 1 ? GLOBAL : from.id();
        if (to.life.immune.getOrDefault(id, 0) > g.now) return false;
        if (sword && from.has(P24)) {
            var old = to.life.fast.get(from.id());
            if (old != null && old.readyAt() > g.now) return false;
            // Credit the rounding fraction only on the first legal tick. Waiting never banks hits.
            double start = old != null && old.readyAt() == g.now ? old.deadline() : g.now;
            to.life.fast.put(
                    from.id(), new Life.SwordLock(g.now, start + from.fastIntervalTicks()));
        }
        if (duration > 0) to.life.immune.put(id, g.now + duration);
        return true;
    }

    public boolean breakCover(Fighter f, Vec block, double charge) {
        if (!f.alive()
                || !f.swordInHand
                || f.sleeping(g.now)
                || !Double.isFinite(charge)
                || charge < .999
                || !f.ready(S02, g.now)
                || block.distance(f.eye()) > 5.5
                || !block.inside(g.half())) return false;
        Vec first = g.arena.obstruction(f.eye(), block).orElse(null);
        if (first == null
                || Math.floor(first.x()) != Math.floor(block.x())
                || Math.floor(first.y()) != Math.floor(block.y())
                || Math.floor(first.z()) != Math.floor(block.z())
                || !g.arena.breach(block)) return false;
        f.trigger(S02, g.now);
        f.life.smashUntil = g.now + 2;
        f.life.safe = 0;
        return true;
    }

    /** Block and entity interactions precede the arm animation, even if damage was denied. */
    public void swordContact(Fighter from) {
        from.life.contactTick = g.now;
    }

    /** Charge is the fraction of vanilla sword cooldown elapsed, sampled before the swing. */
    public boolean swing(Fighter from, Fighter to, double charge) {
        if (!from.alive() || from.sleeping(g.now)) return false;
        swordContact(from);
        if (from.ally(to)) return false;
        from.life.safe = 0;
        double distance = from.pos().distance(to.pos());
        if (!Double.isFinite(charge) || (charge <= 0 && !from.has(P24))) return false;
        if (distance > from.reach() + .95 || !acceptDirect(from, to, true)) return false;
        charge = Math.clamp(charge, 0, 1);
        double damage =
                from.sword()
                        * (from.has(P24)
                                ? t.pct(P24, "ratio") * (1 + from.haste() / 2)
                                : charge * charge);
        boolean full = charge >= .999;
        SwordStrike strike =
                charge <= .9
                        ? SwordStrike.WEAK
                        : from.sprinting ? SwordStrike.SPRINT : SwordStrike.STRONG;
        Path root = g.path();
        g.react(
                () ->
                        direct(
                                from,
                                to,
                                new Hit(Type.SWORD, null, root, from.pos(), strike),
                                damage,
                                null,
                                full));
        return true;
    }

    boolean arrow(
            Volley shot,
            Fighter to,
            double part,
            boolean returning,
            Vec impactFrom,
            Rocket rocket) {
        Fighter from = shot.owner;
        if (!valid(from, to)) return false;
        if (!shot.counted.contains(to.id()) && !acceptDirect(from, to, false)) return false;
        double weight = shot.allowance(to.id(), part, returning);
        if (weight <= 1e-8) return true;
        double damage = shot.base * weight;
        if (shot.rockets) damage *= t.pct(P32, "direct");
        if (from.has(S12) && shot.crouched && shot.origin.distance(to.eye()) >= t.v(S12, "range")) {
            damage *= 1 + t.pct(S12, "bonus");
            if (!shot.counted.contains(to.id())) g.arena.shotCue(from, PIERCE, to.pos().up(1));
        }
        double value = damage;
        Augment source =
                returning ? P11 : shot.rockets ? P32 : shot.path.contains(from, P31) ? P31 : null;
        g.react(
                () ->
                        direct(
                                from,
                                to,
                                new Hit(
                                        Type.ARROW,
                                        source,
                                        shot.path,
                                        impactFrom,
                                        null,
                                        rocket,
                                        returning ? null : shot.origin),
                                value,
                                shot,
                                false));
        return true;
    }

    private void direct(Fighter f, Fighter e, Hit h, double base, Volley shot, boolean full) {
        var damage = weapons.resolve(f, e, h, base, shot, full);
        impact(f, e, h, damage.amount(), damage.critical());
    }

    public void effect(
            Fighter source,
            Fighter target,
            Augment skill,
            double raw,
            Path path,
            boolean projectile,
            Vec origin) {
        if (raw <= 0 || !valid(source, target)) return;
        Hit h = new Hit(projectile ? Type.PROJECTILE : Type.EFFECT, skill, path, origin);
        g.react(() -> impact(source, target, h, raw, false));
    }

    void straight(Fighter f, Fighter e, Augment id, double amount, Path path, Vec at, Vec origin) {
        Hit h = new Hit(Type.PROJECTILE, id, path, at, null, null, origin);
        g.react(() -> impact(f, e, h, amount, false));
    }

    void echo(Fighter f, Fighter e, double amount, Path path, Vec at) {
        impact(f, e, new Hit(Type.ECHO, P09, path, at), amount, false);
    }

    void splash(Fighter f, Fighter e, double amount, Path path, Vec at, Rocket rocket) {
        if (amount <= 0 || !valid(f, e)) return;
        Hit h =
                new Hit(
                        Type.PROJECTILE,
                        P32,
                        path,
                        at,
                        null,
                        rocket != null && rocket.victim == e ? rocket : null,
                        null);
        g.react(() -> impact(f, e, h, amount, false));
    }

    void environment(Fighter target, double amount) {
        Hit h = new Hit(Type.BORDER, null, g.path(), target.pos());
        g.react(() -> impact(null, target, h, amount, false));
    }

    private void impact(Fighter f, Fighter e, Hit h, double amount, boolean crit) {
        int now = g.now;
        if (!e.alive() || e.protectedFromHits(now) || amount <= 0 || f != null && !valid(f, e))
            return;
        double oldHp = e.hp();
        if (f != null) {
            enterFight(f);
            enterFight(e);
            amount *= 1 + f.add(P02, "bonus") / 100;
            amount *= 1 + e.add(P02, "taken") / 100;
        }
        boolean hadBarrier = !e.life.shields.isEmpty();
        double post = f == null ? amount : defense.reduce(f, e, h, amount);
        if (post <= 0) return;
        g.skills.wake(e);
        double absorbed = defense.absorb(e, h.path, post);
        double lost = e.life.loseHealth(post - absorbed, now);
        creditDamage(f, e, h, lost, crit);
        showImpact(f, e, h, absorbed, lost, crit);

        // Observers see the hit before survival or death. Resolve both before reactions.
        if (e.hp() <= 1e-7) fatalHit(f, e);
        if (f == null) return;
        if (f.alive()) afterAttack(f, e, h, oldHp, lost);
        if (e.alive()) {
            defense.after(e, absorbed + lost, hadBarrier, h.path);
            effects.defend(f, e, h, lost, oldHp);
        }
    }

    private void creditDamage(Fighter f, Fighter e, Hit h, double lost, boolean crit) {
        e.progress.received += lost;
        if (f == null) return;
        f.progress.creditDamage(h.skill, lost);
        if (lost <= 0) return;
        f.feedback().add(g.now, crit ? "치명타" : "피해", lost);
        Deque<Life.Sample> hits = e.life.damage.computeIfAbsent(f.id(), k -> new ArrayDeque<>());
        hits.addLast(new Life.Sample(g.now, lost));
        trim(hits, 100);
    }

    private void showImpact(
            Fighter f, Fighter e, Hit h, double absorbed, double lost, boolean crit) {
        g.arena.hit(f, e, h, absorbed, lost, crit);
        var cue = crit ? CRITICAL : HIT;
        Vec contact = e.pos().up(1.15);
        if (h.projectile() && f != null && !h.path().contains(f, P16))
            g.arena.shotCue(f, cue, contact);
        else g.arena.cue(cue, contact);
    }

    private void fatalHit(Fighter f, Fighter e) {
        if (e.has(P14) && !e.round.phoenixSpent) {
            e.round.phoenixSpent = true;
            e.life.hp = Math.max(.01, e.maxHealth() * t.pct(P14, "hp"));
            e.life.phoenixSafe = g.now + t.ticks(P14, "time");
            g.arena.cue(PHOENIX, e.pos().up(.9));
            g.arena.message(e.name() + " · 불사조로 생존!");
        } else g.death(e, f);
    }

    private void afterAttack(Fighter f, Fighter e, Hit h, double oldHp, double lost) {
        if (h.melee() && f.has(S13) && e.life.consumeSwordMark(f.id(), g.now)) {
            g.arena.cue(ICY, e.pos().up(.8));
            healFrom(f, f, t.v(S13, "heal"), h.path.child(f, S13), S13, e.pos().up(.85));
        }
        if (h.melee() && f.has(P18)) healFrom(f, f, t.v(P18, "heal"), h.path, P18, e.pos().up(.88));
        if (h.type == Type.SWORD && e.alive()) {
            Vec direction =
                    push(
                            f,
                            e,
                            f.pos(),
                            (f.sprinting ? 1.75 : 1.1) * (1 + f.add(G07, "bonus") / 100));
            g.skills.trackWall(f, e, direction, h.path());
            g.skills.struck(f, e, h.path());
        } else if (h.type == Type.ECHO && e.alive())
            push(f, e, h.origin(), 1.1 * (1 + f.add(G07, "bonus") / 100));
        if (h.type == Type.ARROW && e.alive()) push(f, e, h.origin, .72);
        if (lost > 0 && f.vamp() > 0) {
            double before = f.hp();
            healFrom(f, f, lost * f.vamp(), h.path, f.has(P06) ? P06 : S09, e.pos().up(1));
            f.feedback().add(g.now, "흡혈", f.hp() - before);
        }
        effects.attack(f, e, h, oldHp, lost);
    }

    private void enterFight(Fighter p) {
        if (!p.alive()) return;
        var life = p.life;
        if (!life.engaged && p.has(P17) && p.shield() <= 0 && p.round.bellShieldReadyAt <= g.now) {
            p.round.bellShieldReadyAt = g.now + t.cd(P17);
            shield(p, p, P17, t.v(P17, "shield"), t.ticks(P17, "time"));
        }
        life.engaged = true;
        life.regenStarted = false;
        life.hibernateUsed = false;
        life.lastFight = g.now;
    }

    void trim(Deque<Life.Sample> hits, int ticks) {
        while (!hits.isEmpty() && g.now - hits.getFirst().tick() > ticks) hits.removeFirst();
    }

    void shield(Fighter source, Fighter target, Augment id, double amount, int duration) {
        defense.shield(source, target, id, amount, duration);
    }

    void heal(Fighter source, Fighter target, double amount, Path path, boolean natural) {
        effects.heal(source, target, amount, path, natural);
    }

    // Only draw a transfer if HP was restored. Keep the actual origin for remote wells and pets.
    void healFrom(
            Fighter source, Fighter target, double amount, Path path, Augment skill, Vec origin) {
        if (effects.heal(source, target, amount, path, false) > 0)
            g.arena.link(skill, origin, target.pos().up(.98));
    }

    void slow(Fighter source, Fighter victim, Augment id) {
        slow(source, victim, t.pct(id, "slow"), t.ticks(id, "time"));
    }

    void slow(Fighter source, Fighter victim, double reduction, int duration) {
        if (!valid(source, victim)) return;
        var life = victim.life;
        if (victim.has(P04)) {
            duration = Math.max(1, duration / 2);
            life.windBreak = true;
        }
        if (life.slowUntil <= g.now || reduction >= life.slow) {
            if (life.slowUntil <= g.now || reduction > life.slow)
                g.arena.cue(SLOW, victim.pos().up(.2));
            life.slow = reduction;
            life.slowUntil = g.now + duration;
        }
        cc(source, victim);
    }

    void cc(Fighter source, Fighter victim) {
        victim.life.control.put(source.id(), g.now);
    }

    Vec push(Fighter source, Fighter target, Vec away, double blocks) {
        if (!valid(source, target)) return Vec.ZERO;
        target.life.wall = null;
        Vec direction = target.pos().minus(away).horizontal().unit();
        if (direction.length() < .01) direction = source.aim().horizontal().unit();
        double multiplier = 1 - target.add(S06, "resist") / 100;
        if (target.grounded
                && target.life.planted >= t.ticks(S06, "charge")
                && target.trigger(S06, g.now)) {
            multiplier = 1 - t.pct(S06, "brace");
            target.life.planted = 0;
            g.arena.signal(target, S06, target.pos());
            target.feedback().notice(g.now, "발 디딤", 14);
        }
        g.arena.velocity(
                target,
                direction.times(Math.min(1.7, .30 * blocks)).up(.23).times(multiplier),
                Arena.Motion.ADD);
        return multiplier > 0 && blocks > 0 ? direction : Vec.ZERO;
    }

    void tick(Fighter f) {
        if (f.life.windBreak && f.life.slowUntil <= g.now) {
            f.life.windBreak = false;
            g.arena.signal(f, P04, f.pos());
            f.feedback().notice(g.now, "둔화 해제", 12);
        }
        defense.tick(f);
        effects.tick(f);
    }
}
