package com.babyneeds;

/**
 * Nutrition bookkeeping for an animal that eats solids. Nutrition drains constantly, refills by
 * grazing or being hand-fed, and gates everything downstream: a mother below the lactation
 * threshold makes no milk, and an animal at zero eventually starves. This is what makes a packed
 * pen lethal - the pen runs out of grass long before the animals run out of appetite.
 */
public final class HungerCalculator {

    public static final double MAX_NUTRITION = 100.0;
    private static final double TICKS_PER_MINUTE = 1200.0;

    private HungerCalculator() {
    }

    public static double decayPerTick(double decayPerMinute, double speciesRate) {
        return Math.max(0.0, decayPerMinute) * Math.max(0.0, speciesRate) / TICKS_PER_MINUTE;
    }

    public static double drain(double nutrition, double amount) {
        return Math.max(0.0, nutrition - Math.max(0.0, amount));
    }

    public static double feed(double nutrition, double food) {
        return Math.min(MAX_NUTRITION, nutrition + Math.max(0.0, food));
    }

    /** Below this the animal actively looks for grass instead of wandering. */
    public static boolean wantsToGraze(double nutrition, double grazeThreshold) {
        return nutrition < grazeThreshold;
    }

    /**
     * Starvation damage only starts after a grace period at zero, and then ticks on an interval,
     * so a bad afternoon is survivable but a permanently overstocked pen is not.
     */
    /**
     * How much of a starvation hit actually lands. Until the animal has gone without for
     * {@code deathTicks}, hunger wears it down to its last half-heart and no further: one forgotten
     * day leaves a thin, weak animal, not a dead one. Only real, sustained neglect kills.
     */
    public static float starvationDamage(float health, float damage, int starvingTicks, int deathTicks) {
        if (starvingTicks >= deathTicks) return damage;
        return Math.max(0.0f, Math.min(damage, health - 1.0f));
    }

    public static boolean shouldTakeStarvationDamage(double nutrition, int starvingTicks,
                                                     int graceTicks, int intervalTicks) {
        if (nutrition > 0.0) return false;
        if (starvingTicks < graceTicks) return false;
        int safeInterval = Math.max(1, intervalTicks);
        return (starvingTicks - graceTicks) % safeInterval == 0;
    }
}
