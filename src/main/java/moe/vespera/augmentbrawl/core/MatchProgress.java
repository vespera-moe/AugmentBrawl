package moe.vespera.augmentbrawl.core;

import java.util.*;

/** One fighter's totals and permanent growth, including progress towards the next ore. */
final class MatchProgress {
    int kills, assists, deaths;
    double received, restored;
    private double dealt;
    private final EnumMap<Augment, Double> bySkill = new EnumMap<>(Augment.class);

    private int oreHits, ore, trees;
    private double ringHealth;

    double dealt() {
        return dealt;
    }

    Map<Augment, Double> skillDamage() {
        return Map.copyOf(bySkill);
    }

    void creditDamage(Augment skill, double lost) {
        dealt += lost;
        if (skill != null) bySkill.merge(skill, lost, Double::sum);
    }

    int oreHits() {
        return oreHits;
    }

    int ore() {
        return ore;
    }

    boolean mine(int hits) {
        if (++oreHits < hits) return false;
        oreHits = 0;
        ore++;
        return true;
    }

    int trees() {
        return trees;
    }

    double ringHealth() {
        return ringHealth;
    }

    void growRing(double gain) {
        trees++;
        ringHealth += gain;
    }

    /** Draft previews need the same stat bonuses without carrying over combat statistics. */
    void copyGrowthFrom(MatchProgress other) {
        oreHits = other.oreHits;
        ore = other.ore;
        trees = other.trees;
        ringHealth = other.ringHealth;
    }
}
