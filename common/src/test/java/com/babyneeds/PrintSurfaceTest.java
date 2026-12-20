package com.babyneeds;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PrintSurfaceTest {

    private static final double HALF = 0.09;
    /** A bed from x 0 on, on a floor at height 0. */
    private static final PrintSurface.Ground BED = (x, z) -> x >= 0 ? 0.5625 : 0.0;
    /** A ledge that ends at x 0, with nothing within sight below. */
    private static final PrintSurface.Ground LEDGE = (x, z) -> x < 0 ? 0.0 : Double.NaN;

    @Test
    public void hoovesStayDirtyForAMinuteAndNoLonger() {
        long out = 5000;
        assertTrue(PrintSurface.trailing(out, out));
        assertTrue(PrintSurface.trailing(out + 20 * 60, out));
        assertFalse(PrintSurface.trailing(out + 20 * 60 + 1, out));
    }

    @Test
    public void liesOnTheGroundEvenWhenThePigIsHalfwayUpAStep() {
        assertEquals(0.0, PrintSurface.height(BED, -0.5, 0.3, 0, 0, HALF), 1.0e-6);
        assertEquals(0.5625, PrintSurface.height(BED, 0.5, 0.3, 0, 0, HALF), 1.0e-6);
    }

    @Test
    public void neverHangsOverAnEdge() {
        assertTrue(Double.isNaN(PrintSurface.height(BED, 0.05, 0.5625, 0, 0, HALF)));
        assertTrue(Double.isNaN(PrintSurface.height(LEDGE, -0.05, 0, 0, 0, HALF)));
        assertTrue(Double.isNaN(PrintSurface.height(LEDGE, 0.5, 0, 0, 0, HALF)));
    }

    @Test
    public void aTurnedPrintReachesFurtherThanAStraightOne() {
        assertEquals(0.5625, PrintSurface.height(BED, 0.1, 0.5625, 0, 0, HALF), 1.0e-6);
        assertTrue(Double.isNaN(PrintSurface.height(BED, 0.1, 0.5625, 0, (float) (Math.PI / 4), HALF)));
    }

    @Test
    public void doesNotDropToGroundFurtherThanAStep() {
        assertTrue(Double.isNaN(PrintSurface.height((x, z) -> 0.0, 0, 1.0, 0, 0, HALF)));
    }
}
