package com.babyneeds;

import net.minecraft.util.Mth;

/**
 * A pig rolling in a wallow: it turns over on the spot, about the middle of its own body, so each
 * face of it - one flank, the back, the other flank - comes down onto the mud in turn. It does not
 * travel; a roll that carried it sideways read as being dragged across the ground.
 *
 * Both sides compute this from the game time the pose began, so the client's picture and the
 * server's goal agree without an angle being sent over the wire every tick.
 */
public final class WallowRoll {

    private WallowRoll() {
    }

    /** How far into the roll, in radians of the swing that carries it from one side to the other. */
    public static double phase(long gameTime, double partialTick, long poseStart, double speed) {
        double seconds = (gameTime + partialTick - poseStart) / 20.0;
        return seconds * speed;
    }

    /**
     * The roll itself, in radians: a swing of half a turn each way, so it goes over one flank onto
     * its back, comes back through upright and does the same over the other flank. Every side of
     * it gets into the mud. Fixed rather than configurable: a config file written by an older
     * version kept a smaller angle, and the pig never reached its back.
     */
    public static double angle(double phase) {
        return Math.PI * Mth.sin((float) phase);
    }

    /**
     * How far the body has rolled sideways for that much turning: a body rolling on the ground
     * without slipping covers its radius for every radian, like a rolling pin. The sign follows
     * the angle, so it travels towards the side it is turning onto.
     */
    public static double travel(double angleRadians, double radius) {
        return angleRadians * radius;
    }

    /**
     * How high the roll axis has to sit above the ground for the pig to rest on whichever part of
     * it is lowest at this angle. The cross-section is a box from the back down to the hooves,
     * {@code halfWidth} to each side of the axis, {@code up} of it above the axis and {@code down}
     * below it, with its corners rounded by {@code corner}. Upright that is {@code down} - standing
     * on its hooves - on a flank it is half the width, and on its back it is {@code up}. A sharp box
     * jolts up onto each edge and drops off it, which reads as tumbling over side by side; the
     * rounded corners turn that into a smooth roll.
     */
    public static double axisHeight(double angleRadians, double halfWidth, double up, double down,
                                    double corner) {
        double cos = Math.cos(angleRadians);
        double vertical = cos > 0.0 ? down : up;
        return (halfWidth - corner) * Math.abs(Math.sin(angleRadians))
                + (vertical - corner) * Math.abs(cos) + corner;
    }
}
