package moe.vespera.augmentbrawl.core;

import static moe.vespera.augmentbrawl.core.Augment.*;

import java.util.*;

/** Conditional sword and movement techniques. All transient ownership includes a life serial. */
final class Techniques {
    record WallCheck(Fighter source, int life, Vec origin, Vec direction, int until, Path path) {}

    record Cuts(int life, List<Integer> expires, int next, int bleedUntil) {
        int stacks(int now) {
            int count = 0;
            for (int end : expires) if (end >= now) count++;
            return count;
        }
    }

    private final Battle g;
    private final Tuning t;

    Techniques(Battle g) {
        this.g = g;
        t = g.t;
    }

    void tick(Fighter f) {
        var life = f.life;
        if (life.wall != null) checkWall(f);
        if (!f.alive()) return;
        if (life.asleepUntil > g.now && g.now % 6 == 0) g.arena.signal(f, G34, f.eye().up(.38));
        if (f.giantPrimed(g.now) && !life.giantShown) {
            life.giantShown = true;
            Vec right = f.aim().horizontal().unit().rotate(Math.PI / 2);
            g.arena.signal(f, P01, f.pos().up(f.eye * .61).add(right.times(.45 * f.scale())));
        }
        if (f.has(G33) || f.has(P33)) approach(f);
        if (life.rushUntil > g.now && g.now % 4 == 0)
            g.arena.pulse(P33, f.pos(), t.v(P33, "radius"));
        if (f.has(P29) && f.ready(P29, g.now) && g.now % 6 == 0) {
            var frame = life.past(g.now);
            if (frame != null && frame.pos().distanceSq(f.pos()) > 1)
                g.arena.signal(f, P29, frame.pos());
        }
    }

    private void approach(Fighter f) {
        var life = f.life;
        if (!f.sprinting || f.rooted(g.now) || !f.grounded) {
            life.approach = 0;
            return;
        }
        Vec movement = f.pos().minus(life.prev).horizontal();
        double distance = movement.length();
        if (distance < .01 || distance > 1.8) {
            life.approach = 0;
            return;
        }
        boolean advancing = false;
        for (Fighter enemy : g.players) {
            if (!g.combat.valid(f, enemy)) continue;
            Vec delta = enemy.pos().minus(f.pos());
            if (movement.unit().dot(delta.horizontal().unit()) < .65) continue;
            var cuts = enemy.life.cuts.get(f.id());
            if (f.has(G33) && cuts != null && cuts.life == f.serial && cuts.bleedUntil > g.now)
                f.haste(G33, g.now + 2);
            if (f.swordInHand
                    && f.ready(P33, g.now)
                    && delta.length() <= t.v(P33, "range")
                    && f.aim().dot(delta.unit()) > .48
                    && g.arena.obstruction(f.eye(), enemy.eye()).isEmpty()) advancing = true;
        }
        life.approach = advancing ? life.approach + distance : 0;
        if (advancing && life.approach >= t.v(P33, "sprint") && f.trigger(P33, g.now)) {
            life.approach = 0;
            life.rushUntil = g.now + t.ticks(P33, "time");
            g.arena.ring(P33, f.pos(), t.v(P33, "radius"));
        }
    }

    void sword(Fighter f, Fighter e, Path path, double amount) {
        var life = f.life;
        if (f.has(P09) && life.echoUntil > g.now && f.trigger(P09, g.now)) {
            life.echoUntil = 0;
            Vec at = e.pos().up(e.eye * .6);
            Vec direction = e.pos().minus(f.pos()).horizontal().unit();
            if (direction.length() < .01) direction = f.aim().horizontal().unit();
            Vec end = at.add(direction.times(t.v(P09, "range")));
            g.arena.signal(f, P09, at);
            g.laterLife(
                    f,
                    t.ticks(P09, "delay"),
                    () -> {
                        var strike = g.flights.line(f, at, end, .12);
                        g.arena.link(P09, at, strike.stop());
                        if (strike.target() != null)
                            g.combat.echo(
                                    f,
                                    strike.target(),
                                    amount * t.pct(P09, "ratio"),
                                    path.child(f, P09),
                                    at);
                    });
        }
        if (f.ready(P35, g.now) && f.sprinting) {
            life.drawFrom = g.now + 3;
            life.drawUntil = g.now + t.ticks(P35, "window");
        }
        if (f.has(P18) && life.healing >= t.v(P18, "threshold") && f.trigger(P18, g.now)) {
            life.healing -= t.v(P18, "threshold");
            Vec at = f.pos();
            Path branch = path.child(f, P18);
            g.arena.ring(P18, at, t.v(P18, "radius"));
            g.in(
                    at,
                    t.v(P18, "radius"),
                    other -> g.combat.effect(f, other, P18, t.v(P18, "damage"), branch, false, at));
        }
    }

    void struck(Fighter f, Fighter e, Path path) {
        if (!e.alive() || !f.alive()) return;
        if (!f.has(G33)) return;
        var previous = e.life.cuts.get(f.id());
        boolean current = previous != null && previous.life == f.serial;
        if (current && (previous.next > g.now || previous.bleedUntil > g.now)) return;
        List<Integer> marks = new ArrayList<>();
        if (current) for (int end : previous.expires) if (end >= g.now) marks.add(end);
        marks.add(g.now + t.ticks(G33, "window"));
        int interval = t.ticks(G33, "interval");
        g.arena.slashes(e.pos().up(e.bodyHeight() * .55), marks.size());
        if (marks.size() < t.count(G33, "hits")) {
            e.life.cuts.put(f.id(), new Cuts(f.serial, List.copyOf(marks), g.now + interval, 0));
            return;
        }
        int duration = t.ticks(G33, "time");
        e.life.cuts.put(f.id(), new Cuts(f.serial, List.of(), g.now + interval, g.now + duration));
        int victimLife = e.serial;
        Path branch = path.child(f, G33);
        for (int i = 1; i <= Math.max(1, duration / 20); i++)
            g.laterLife(
                    f,
                    Math.min(duration, i * 20),
                    () -> {
                        if (!g.live(e, victimLife) || !g.combat.valid(f, e)) return;
                        g.arena.signal(f, G33, e.pos().up(e.bodyHeight() * .45));
                        g.combat.effect(f, e, G33, t.v(G33, "damage"), branch, false, f.pos());
                    });
    }

    boolean drowsy(Fighter f, Fighter e) {
        if (!g.combat.valid(f, e)
                || e.life.drowsyUntil > g.now
                || e.life.awakeUntil > g.now
                || e.sleeping(g.now)
                || !f.trigger(G34, g.now)) return false;
        int delay = Math.max(1, t.ticks(G34, "delay"));
        int life = f.serial;
        e.life.drowsyUntil = g.now + delay;
        g.arena.signal(e, G34, e.eye().up(.3));
        g.laterLife(
                e,
                delay,
                () -> {
                    if (!g.live(f, life) || !g.combat.valid(f, e)) return;
                    e.life.asleepUntil = g.now + t.ticks(G34, "time");
                    e.life.awakeUntil = e.life.asleepUntil + t.ticks(G34, "duration");
                    e.life.parryUntil = 0;
                    g.combat.cc(f, e);
                    g.arena.signal(e, G34, e.eye().up(.3));
                });
        return true;
    }

    void wake(Fighter target) {
        if (target.sleeping(g.now)) {
            target.life.asleepUntil = 0;
            target.life.awakeUntil = g.now + t.ticks(G34, "duration");
            g.arena.cue(Arena.Cue.BREAK, target.pos().up(.5));
        }
    }

    void trackWall(Fighter f, Fighter e, Vec direction, Path path) {
        if (!f.has(P10) || f.round.readyAt(P10, e.id()) > g.now || direction.length() < .01) return;
        e.life.wall =
                new WallCheck(
                        f, f.serial, e.pos(), direction, g.now + t.ticks(P10, "window"), path);
        checkWall(e);
    }

    private void checkWall(Fighter e) {
        var c = e.life.wall;
        Fighter f = c.source;
        Vec delta = e.pos().minus(c.origin).horizontal();
        if (c.until < g.now
                || !g.live(f, c.life)
                || !g.combat.valid(f, e)
                || delta.dot(c.direction) < -.1
                || delta.length() > 6
                || (delta.length() > .01 && e.pos().distance(e.life.prev) > 2.5)) {
            e.life.wall = null;
            return;
        }
        // Only the face in the direction of the impulse counts. Ground, stairs and border aren't
        // walls.
        double radius = e.bodyRadius();
        for (Vec normal :
                List.of(
                        new Vec(Math.signum(c.direction.x()), 0, 0),
                        new Vec(0, 0, Math.signum(c.direction.z())))) {
            if (normal.dot(c.direction) < .28) continue;
            Vec edge = e.pos().add(normal.times(radius + .055));
            for (double lateral : new double[] {0, radius * .9, -radius * .9}) {
                Vec contact = edge.add(normal.z() * lateral, 0, normal.x() * lateral);
                if (!g.arena.solid(contact.up(.16)) || !g.arena.solid(contact.up(1.06))) continue;
                e.life.wall = null;
                f.round.lockUntil(P10, e.id(), g.now + t.cd(P10));
                e.life.root = Math.max(e.life.root, g.now + t.ticks(P10, "time"));
                g.combat.cc(f, e);
                g.arena.signal(f, P10, contact.up(1));
                g.combat.effect(
                        f, e, P10, t.v(P10, "damage"), c.path.child(f, P10), false, c.origin);
                return;
            }
        }
    }

    boolean swing(Fighter f) {
        var life = f.life;
        if (!f.alive() || f.sleeping(g.now) || life.smashUntil > g.now) return false;
        if (g.fields.swat(f)) return true;
        // Input arrives between simulation ticks. The next 'window' projectile steps are eligible,
        // including the final step on the stored deadline.
        if (f.ready(G26, g.now) && life.parryNext <= g.now) {
            life.parryUntil = g.now + t.ticks(G26, "window");
            life.parryNext = g.now + t.ticks(G26, "interval");
            g.arena.signal(f, G26, f.pos());
        }
        if (life.contactTick != g.now
                && life.drawUntil > g.now
                && life.drawFrom <= g.now
                && f.move.dot(f.aim().horizontal().unit()) > .5
                && !f.rooted(g.now)
                && f.ready(P35, g.now)) {
            Vec start = f.pos();
            Vec facing = f.aim().horizontal().unit();
            Vec stop = start;
            int steps = (int) Math.ceil(t.v(P35, "distance") * 16);
            for (int j = 1; j <= steps; j++) {
                Vec p = start.add(facing.times(Math.min(j / 16.0, t.v(P35, "distance"))));
                if (!Arena.constrain(stop, p, g.half()).equals(p) || !g.arena.clear(p, f.scale()))
                    break;
                stop = p;
            }
            if (stop.distance(start) < .1) return false;
            f.trigger(P35, g.now);
            life.drawUntil = 0;
            life.safe = 0;
            var strike = g.flights.line(f, start.up(.75), stop.up(.75), .24);
            g.warp(f, stop);
            g.arena.link(P35, start.up(.75), stop.up(.75));
            if (strike.target() != null)
                g.combat.effect(
                        f,
                        strike.target(),
                        P35,
                        f.sword() * t.pct(P35, "ratio"),
                        g.path().child(f, P35),
                        false,
                        start);
            return true;
        }
        return false;
    }
}
