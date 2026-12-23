package moe.vespera.augmentbrawl.core;

import static moe.vespera.augmentbrawl.core.Augment.*;
import static moe.vespera.augmentbrawl.core.Option.*;

import java.util.*;

public final class Fighter {
    private final UUID id;
    private final String name;
    private final int team;
    final Tuning t;
    final Rules rules;
    public final Loadout loadout = new Loadout();
    final MatchProgress progress = new MatchProgress();
    RoundState round = new RoundState(false);
    Life life = new Life();
    boolean present = true;
    // The generation counter belongs to the fighter, so an old task cannot match a later life.
    int serial;
    private Vec pos = Vec.ZERO;
    private Vec direction = new Vec(0, 0, 1);
    Vec move = Vec.ZERO;
    boolean grounded = true, sneaking, sprinting, swordInHand = true;
    double eye = 1.62;

    public Fighter(UUID id, String name, int team, Rules rules, Tuning t) {
        this.id = id;
        this.name = name;
        this.team = team;
        this.rules = rules;
        this.t = t;
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    public int team() {
        return team;
    }

    public boolean has(Augment a) {
        return loadout.has(a);
    }

    public boolean ally(Fighter other) {
        return other != null && other.team == team;
    }

    public boolean present() {
        return present;
    }

    public boolean playing() {
        return round.playing && present;
    }

    public boolean alive() {
        return playing() && life.hp > 0;
    }

    public boolean protectedFromHits(int now) {
        return now < life.safe || now < life.phoenixSafe;
    }

    public boolean rooted(int now) {
        return life.root > now || sleeping(now);
    }

    public boolean sleeping(int now) {
        return life.asleepUntil > now;
    }

    public double bodyRadius() {
        return .3 * scale();
    }

    public double bodyHeight() {
        return (sneaking ? 1.5 : 1.8) * scale();
    }

    public double scale() {
        return has(P34) ? t.pct(P34, "scale") : 1;
    }

    public void holdingSword(boolean value) {
        swordInHand = value;
    }

    /** True once when the equipped sword has actually finished a charge. */
    public boolean chargeCompleted(float fraction) {
        boolean ready = swordInHand && !has(P24) && fraction >= .999;
        boolean completed = ready && life.charging;
        life.charging = swordInHand && !has(P24) && !ready;
        life.fullSword = ready;
        return completed;
    }

    public Readout feedback() {
        return life.feedback;
    }

    public boolean hasted(int now) {
        for (int until : life.haste.values()) if (until > now) return true;
        return false;
    }

    public boolean sneaking() {
        return sneaking;
    }

    public int kills() {
        return progress.kills;
    }

    public int assists() {
        return progress.assists;
    }

    public int deaths() {
        return progress.deaths;
    }

    public int score() {
        return kills() * rules.get(KILL) + assists() * rules.get(ASSIST);
    }

    public double dealt() {
        return progress.dealt();
    }

    public double received() {
        return progress.received;
    }

    public double healed() {
        return progress.restored;
    }

    public int growth() {
        return progress.ore();
    }

    public int trees() {
        return progress.trees();
    }

    public double ringHealth() {
        return progress.ringHealth();
    }

    public double giantDamage() {
        return has(P01) ? maxHealth() * t.pct(P01, "ratio") : 0;
    }

    boolean giantPrimed(int now) {
        return ready(P01, now)
                && swordInHand
                && grounded
                && (has(P24) ? life.giantHits >= t.count(P01, "hits") - 1 : life.fullSword);
    }

    public Map<Augment, Double> skillDamage() {
        return progress.skillDamage();
    }

    public double hp() {
        return life.hp;
    }

    public Vec pos() {
        return pos;
    }

    public Vec aim() {
        return direction;
    }

    public Vec eye() {
        return pos.up(eye);
    }

    public int snow() {
        return life.snow;
    }

    public int jumps() {
        return life.jumps;
    }

    public int respawnIn(int now) {
        return Math.max(0, round.respawnAt - now);
    }

    public int snowIn(int now) {
        return life.snowAt == 0 ? 0 : Math.max(0, life.snowAt - now);
    }

    public int snowCap() {
        return has(S26) ? t.count(S26, "capacity") : 2;
    }

    public int snowInterval() {
        return has(S26) ? t.ticks(S26, "interval") : 100;
    }

    public int maxJumps() {
        return (int) (add(S10, "jumps") + add(G08, "jumps") + add(P07, "jumps"));
    }

    public double shield() {
        double total = 0;
        for (var s : life.shields) total += s.amount;
        return total;
    }

    public double maxHealth() {
        return rules.get(HEALTH)
                + add(S01, "hp")
                + add(G01, "hp")
                + add(P01, "hp")
                + growth() * t.v(P21, "hp")
                + ringHealth();
    }

    public double sword() {
        return rules.get(SWORD) + add(S02, "attack") + growth() * t.v(P21, "attack");
    }

    public double arrow() {
        return rules.get(ARROW) + growth() * t.v(P21, "attack");
    }

    public double haste() {
        return (add(S03, "haste") + add(G02, "haste")) / 100.0;
    }

    public double reach() {
        return 3 + add(G05, "reach") + add(P05, "reach");
    }

    public double reachSpeedFactor() {
        return (1 - add(G05, "attackPenalty") / 100) * (1 - add(P05, "attackPenalty") / 100);
    }

    /** Full charges per second, or P24 hits per second against one opponent. */
    public double swordSpeed() {
        // P24 already converts positive haste to damage in Combat.swing.
        return has(P24) ? 20.0 / fastIntervalTicks() : 1.6 * (1 + haste()) * reachSpeedFactor();
    }

    double fastIntervalTicks() {
        return t.ticks(P24, "interval") / reachSpeedFactor();
    }

    public double crit() {
        return critWithout(null);
    }

    public double critWithout(Augment card) {
        double chance =
                (card == S05 ? 0 : add(S05, "crit"))
                        + (card == G03 ? 0 : add(G03, "crit"))
                        + (card == P03 ? 0 : add(P03, "crit"));
        return Math.min(1, chance / 100);
    }

    public double critFactor() {
        return 1.5 + add(G03, "critBonus") + add(P03, "critBonus");
    }

    public double vamp() {
        return (add(S09, "steal") + add(P06, "steal")) / 100.0;
    }

    public double speed(int now) {
        if (rooted(now)) return 0;
        double factor =
                1
                        + (add(P04, "speed")
                                        - add(P01, "penalty")
                                        - (life.haste.getOrDefault(G01, 0) > now
                                                ? 0
                                                : add(G01, "penalty"))
                                        + (grounded ? add(S04, "speed") : 0))
                                / 100.0;
        for (var entry : life.haste.entrySet())
            if (entry.getValue() > now) factor += t.pct(entry.getKey(), "speed");
        return Math.clamp(factor * (life.slowUntil > now ? 1 - life.slow : 1), .05, 4);
    }

    double add(Augment a, String key) {
        return has(a) ? t.v(a, key) : 0;
    }

    public int remaining(Augment a, int now) {
        int until = round.readyAt(a);
        if (a == P29) until = Math.max(until, life.born + rules.seconds(REWIND_LOCK));
        return Math.max(0, until - now);
    }

    public boolean pearlInFlight() {
        return life.throwing;
    }

    int regenerationDelay() {
        return has(S08) ? t.ticks(S08, "wait") : 100;
    }

    boolean ready(Augment a, int now) {
        return has(a) && remaining(a, now) == 0;
    }

    boolean trigger(Augment a, int now) {
        if (!ready(a, now)) return false;
        round.lockUntil(a, now + t.cd(a));
        return true;
    }

    void haste(Augment a, int until) {
        life.haste.put(a, until);
    }

    public void pose(
            Vec pos,
            Vec direction,
            Vec move,
            boolean ground,
            boolean sneaking,
            boolean sprinting,
            double eye) {
        this.pos = pos;
        this.direction = direction.unit();
        this.move = move;
        this.grounded = ground;
        this.sneaking = sneaking;
        this.sprinting = sprinting;
        this.eye = eye;
    }

    void position(Vec p) {
        pos = p;
    }

    void startRound(boolean participant) {
        round = new RoundState(participant);
        life = new Life();
    }

    void startRematch(boolean participant) {
        // A simultaneous knockout restarts overtime without granting a second Phoenix.
        boolean spent = round.phoenixSpent;
        startRound(participant);
        round.phoenixSpent = spent;
    }

    void spawn(Vec start, int now, boolean respawn) {
        serial++;
        round.respawnAt = 0;
        pose(start, Vec.ZERO.minus(start).horizontal().unit(), Vec.ZERO, true, false, false, 1.62);
        life = new Life(this, start, now, respawn);
        if (has(S01) && !respawn) feedback().highlight(now, t.v(S01, "hp"));
    }
}
