package com.babyneeds;

/**
 * The numbers behind a broody hen, kept free of Minecraft types so they can be tested.
 */
public final class BroodCalculator {

    private BroodCalculator() {
    }

    /**
     * Whether the egg she is about to lay becomes a clutch she sits on instead. A crowded coop keeps
     * laying: a hen does not go broody with more chickens around than the cap, which is what stops a
     * yard of hens from breeding itself into lag.
     */
    public static boolean goesBroody(double roll, double chance, int chickensNearby, int maxNearby) {
        if (chickensNearby >= maxNearby) return false;
        return roll < chance;
    }

    /** How many chicks hatch, evenly between {@code min} and {@code max} inclusive. */
    public static int clutchSize(double roll, int min, int max) {
        if (max <= min) return min;
        int size = min + (int) Math.floor(roll * (max - min + 1));
        return Math.min(size, max);
    }
}
