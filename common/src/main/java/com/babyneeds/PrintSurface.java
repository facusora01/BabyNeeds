package com.babyneeds;

/**
 * Where a hoofprint can lie, kept free of Minecraft types so it can be tested. The pig's own height is no
 * guide: halfway up a step, or with a hoof past the edge of a block, it is in the air.
 */
public final class PrintSurface {

    /** How far above or below the pig a print may land: one step, as much as a pig walks up or down. */
    public static final double REACH = 0.6;

    private PrintSurface() {
    }

    /** Top height of the solid ground at a point, or NaN where there is none. */
    public interface Ground {
        double top(double x, double z);
    }

    /**
     * The height at which a square print lies flat, or NaN if it would hang over an edge, span two
     * heights, or be out of reach of a pig standing at {@code y}.
     */
    public static double height(Ground ground, double x, double y, double z, float yaw, double half) {
        double c = Math.cos(yaw) * half;
        double s = Math.sin(yaw) * half;
        double[][] corners = {{-c + s, -s - c}, {-c - s, -s + c}, {c - s, s + c}, {c + s, s - c}};
        double height = ground.top(x, z);
        if (Double.isNaN(height) || Math.abs(height - y) > REACH) return Double.NaN;
        for (double[] corner : corners) {
            double top = ground.top(x + corner[0], z + corner[1]);
            if (!(Math.abs(top - height) < 1.0e-3)) return Double.NaN; // NaN fails this too
        }
        return height;
    }
}
