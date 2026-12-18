package com.babyneeds;

/**
 * A cow pawing the ground before she charges, the way a bull does: the hoof is set down under her,
 * dragged back through the dirt, then lifted and carried forward through the air to be set down
 * again, over and over until she goes. The work is the backward drag; the way forward is in the air.
 *
 * Both sides read this off the game time the pose began, the same way {@link WallowRoll} does, so the
 * scrape the client draws and the dirt the server kicks up land on the same tick without anything
 * being sent per stroke.
 *
 * <h2>The geometry</h2>
 *
 * A cow's leg is a 4x12x4 box hung from a pivot twelve units above the ground, with +y down and +z
 * backwards. Turning it by a positive angle swings the hoof backwards. A single-box leg cannot bend
 * at the knee, so it cannot lift its hoof by folding: the hoof's height above the ground is set by
 * moving the pivot instead. {@link #hoofHeight} says where the hoof would be with the pivot left
 * alone, and the model moves the pivot by the difference to {@link #raise}.
 */
public final class PawStroke {

    /** Ticks per stroke. The server times the dirt off this, so it is not a config value. */
    public static final int PERIOD_TICKS = 16;
    /** Where in the stroke the hoof is halfway through its drag back, five ticks in. */
    public static final double SCRAPE_PHASE = 0.3;

    /** The drag back runs from the start of the stroke to here; the rest is the return in the air. */
    private static final double DRAG_END = 0.55;
    /** The part of the return, at each end, spent going straight up or down without moving forward. */
    private static final double SWING_HOLD = 0.15;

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
     * The leg's angle at that point of the stroke, in radians: dragged from straight under her back
     * to {@code +scrape}, then carried forward to straight again. Continuous at every seam, so it
     * loops cleanly.
     */
    public static double angle(double phase, double scrape) {
        if (phase < DRAG_END) {
            return scrape * smooth(phase / DRAG_END);
        }
        // Held back while the hoof comes up and again while it goes down, so it only travels
        // forward in the air: a hoof sliding forward along the ground reads as kicking.
        double t = (phase - DRAG_END) / (1.0 - DRAG_END);
        double swing = Math.min(1.0, Math.max(0.0, (t - SWING_HOLD) / (1.0 - 2.0 * SWING_HOLD)));
        return scrape * (1.0 - smooth(swing));
    }

    /**
     * How high the hoof is off the ground at that point of the stroke, in model units: on the
     * ground for the whole drag, up to {@code lift} halfway through the return and down again.
     */
    public static double raise(double phase, double lift) {
        if (phase < DRAG_END) return 0.0;
        return lift * Math.sin(Math.PI * (phase - DRAG_END) / (1.0 - DRAG_END));
    }

    /**
     * How far to move the leg's pivot, in model units with +y down, so the hoof of a leg turned to
     * {@code angle} sits {@code raise} above the ground instead of wherever the turn left it.
     */
    public static double pivotShift(double angle, double raise) {
        return hoofHeight(angle) - raise;
    }

    /** True on the tick the hoof rakes the dirt, counted from when the pose began. */
    public static boolean scrapesOn(long ticksIntoPose) {
        return ticksIntoPose % PERIOD_TICKS == Math.round(SCRAPE_PHASE * PERIOD_TICKS);
    }

    /**
     * Height of the lowest corner of the hoof above the ground, in model units, for a leg turned by
     * {@code angle} about a pivot left where it is. Negative means that corner is in the dirt.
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
