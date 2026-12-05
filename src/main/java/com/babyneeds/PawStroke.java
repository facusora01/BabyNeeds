package com.babyneeds;

/**
 * A cow pawing the ground before she charges: the front leg comes forward and up, rakes back along
 * the dirt, and settles under her again, over and over until she goes.
 *
 * Both sides read this off the game time the pose began, the same way {@link WallowRoll} does, so the
 * scrape the client draws and the dirt the server kicks up land on the same tick without anything
 * being sent per stroke.
 *
 * <h2>The geometry</h2>
 *
 * A cow's leg is a 4x12x4 box hung from a pivot twelve units above the ground, with +y down and +z
 * backwards. Turning it by a positive angle swings the hoof backwards; a negative one brings it
 * forward and, because a straight leg is a radius, up. That is the whole trick: a single-box leg
 * cannot bend at the knee, so lifting it means swinging it forward far enough that the hoof clears
 * the ground. {@link #hoofHeight} measures exactly that, and the test runs the stroke through it.
 */
public final class PawStroke {

    /** Ticks per stroke. The server times the dirt off this, so it is not a config value. */
    public static final int PERIOD_TICKS = 16;
    /** Where in the stroke the hoof comes back down into the dirt, ten ticks in. */
    public static final double SCRAPE_PHASE = 0.625;

    private static final double LIFT_END = 0.4;
    private static final double SCRAPE_END = 0.7;

    /** Pivot to hoof, and half the hoof's depth front to back, in model units. */
    static final double LEG_LENGTH = 12.0;
    static final double HOOF_HALF_DEPTH = 2.0;

    private PawStroke() {
    }

    /** How far into the current stroke, 0..1, for a pose that began at {@code poseStart}. */
    public static double phase(long gameTime, double partialTick, long poseStart) {
        double ticks = gameTime + partialTick - poseStart;
        double cycles = ticks / PERIOD_TICKS;
        return cycles - Math.floor(cycles);
    }

    /**
     * The leg's angle at that point of the stroke, in radians: up and forward to {@code -lift},
     * raked back to {@code +scrape}, home to zero. Continuous at every seam, so it loops cleanly.
     */
    public static double angle(double phase, double lift, double scrape) {
        if (phase < LIFT_END) {
            return -lift * smooth(phase / LIFT_END);
        }
        if (phase < SCRAPE_END) {
            return -lift + (lift + scrape) * smooth((phase - LIFT_END) / (SCRAPE_END - LIFT_END));
        }
        return scrape * (1.0 - smooth((phase - SCRAPE_END) / (1.0 - SCRAPE_END)));
    }

    /** True on the tick the hoof rakes the dirt, counted from when the pose began. */
    public static boolean scrapesOn(long ticksIntoPose) {
        return ticksIntoPose % PERIOD_TICKS == Math.round(SCRAPE_PHASE * PERIOD_TICKS);
    }

    /**
     * Height of the lowest corner of the hoof above the ground, in model units, for a leg turned by
     * {@code angle}. Negative means that corner is in the dirt.
     */
    static double hoofHeight(double angle) {
        double sin = Math.sin(angle);
        double cos = Math.cos(angle);
        // Both bottom corners, front (z = -half) and back (z = +half), turned about the pivot.
        double front = LEG_LENGTH * cos + HOOF_HALF_DEPTH * sin;
        double back = LEG_LENGTH * cos - HOOF_HALF_DEPTH * sin;
        return LEG_LENGTH - Math.max(front, back);
    }

    private static double smooth(double t) {
        return t * t * (3.0 - 2.0 * t);
    }
}
