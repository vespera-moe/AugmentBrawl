package moe.vespera.augmentbrawl.core;

import java.util.*;

/** Replaced on each spawn. Its history, marks and damage credit belong to a single life. */
final class Life {
    Life() {}

    Life(Fighter f, Vec start, int now, boolean respawn) {
        hp = f.maxHealth();
        snow = f.snowCap();
        jumps = f.maxJumps();
        born = lastFight = lastHealthLoss = now;
        safe = respawn ? now + f.rules.seconds(Option.PROTECTION) : 0;
        prev = start;
        high = start.y();
        record(now, start, hp);
    }

    // Survival and regeneration
    double hp, helmet, saved, healing;
    int born, safe, phoenixSafe, lastFight, lastHealthLoss;
    int helmetUntil, shellUntil, narrowUntil, wolfUntil, echoExpire;
    boolean regenStarted, engaged, hibernateUsed;
    final List<Shield> shields = new ArrayList<>();
    final Readout feedback = new Readout();

    // Movement, crowd control and time rewind
    Vec prev, wellAnchor;
    double high, sprintRun, slow, approach;
    int root, slowUntil, jumps, planted, stepUntil, rushUntil, asleepUntil, awakeUntil, drowsyUntil;
    int crouchStart = -1, holdStill = -1, sprintEnd = -200, lastHoney = -200;
    boolean wasGround = true, wasSprint, wasCrouch, windBreak, sprintNotified;
    Techniques.WallCheck wall;
    final EnumMap<Augment, Integer> haste = new EnumMap<>(Augment.class);
    private final Frame[] history = new Frame[61];

    // Weapon counters, resources and short windows
    int snow, snowAt, every4, shieldHits, giantHits, arrowHits, twilightHits, comboType;
    int aimUntil, echoUntil, parryUntil, parryNext, smashUntil, drawFrom, drawUntil, breachNext;
    int contactTick = -200, lastSwap = -200;
    boolean firstSnow, throwing, charging, fullSword, giantShown;
    double damageStorm, damageWell, damageGolem;
    Path fairy;
    long fairyKey;
    int fairyUntil;

    // Received hits, outgoing marks and contribution windows. Nothing carries into a new life.
    final Map<UUID, Techniques.Cuts> cuts = new HashMap<>();
    final Map<UUID, SwordLock> fast = new HashMap<>();
    final Map<UUID, Integer> immune = new HashMap<>(), repeat = new HashMap<>();
    final Map<UUID, Integer> swordMarks = new HashMap<>(), arrowMarks = new HashMap<>();
    final Map<UUID, Integer> control = new HashMap<>(),
            aid = new HashMap<>(),
            lightning = new HashMap<>();
    final Map<UUID, Deque<Sample>> damage = new HashMap<>(), storm = new HashMap<>();
    final Map<UUID, Deque<Integer>> third = new HashMap<>();

    double loseHealth(double unshielded, int now) {
        double lost = Math.min(hp, Math.max(0, unshielded));
        hp = Math.max(0, hp - lost);
        if (lost > 0) {
            lastHealthLoss = now;
            haste.remove(Augment.G10);
        }
        return lost;
    }

    boolean consumeSwordMark(UUID attacker, int now) {
        return consume(swordMarks, attacker, now);
    }

    boolean consumeArrowMark(UUID attacker, int now) {
        return consume(arrowMarks, attacker, now);
    }

    private static boolean consume(Map<UUID, Integer> marks, UUID attacker, int now) {
        Integer until = marks.remove(attacker);
        return until != null && until >= now;
    }

    void record(int now, Vec p, double hp) {
        history[now % history.length] = new Frame(p, hp, now);
    }

    Frame past(int now) {
        int target = Math.max(born, now - 60);
        Frame frame = history[target % history.length];
        return frame != null && frame.tick() == target ? frame : null;
    }

    /** Keep fractional ticks for consecutive P24 hits so 10% and 20% remain distinct at 20 TPS. */
    record SwordLock(int hitAt, double deadline) {
        static int ceilTick(double tick) {
            // Floating point noise near exact tick boundaries must not add an extra tick.
            return (int) Math.ceil(tick - 1e-8);
        }

        int readyAt() {
            return ceilTick(deadline);
        }
    }

    record Sample(int tick, double amount) {}

    record Frame(Vec pos, double hp, int tick) {}

    static final class Shield {
        final Fighter owner;
        final Augment skill;
        double amount;
        int expires;

        Shield(Fighter owner, Augment skill, double amount, int expires) {
            this.owner = owner;
            this.skill = skill;
            this.amount = amount;
            this.expires = expires;
        }
    }
}
