package moe.vespera.augmentbrawl.core;

import java.util.*;

/** Replaced at the round boundary. A respawn keeps all of these deadlines. */
final class RoundState {
    final boolean playing;
    int respawnAt;
    boolean contributed, phoenixSpent;
    int bellShieldReadyAt;
    private final EnumMap<Augment, Integer> deadlines = new EnumMap<>(Augment.class);
    private final EnumMap<Augment, Map<UUID, Integer>> perTarget = new EnumMap<>(Augment.class);

    RoundState(boolean playing) {
        this.playing = playing;
    }

    int readyAt(Augment card) {
        return deadlines.getOrDefault(card, 0);
    }

    void lockUntil(Augment card, int tick) {
        deadlines.put(card, tick);
    }

    int readyAt(Augment card, UUID target) {
        var targets = perTarget.get(card);
        return targets == null ? 0 : targets.getOrDefault(target, 0);
    }

    void lockUntil(Augment card, UUID target, int tick) {
        perTarget.computeIfAbsent(card, ignored -> new HashMap<>()).put(target, tick);
    }
}
