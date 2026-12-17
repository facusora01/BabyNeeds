package com.babyneeds;

import org.junit.Test;

import static org.junit.Assert.*;

public class BroodCalculatorTest {

    @Test
    public void aCrowdedCoopNeverGoesBroody() {
        assertFalse(BroodCalculator.goesBroody(0.0, 1.0, 12, 12));
        assertTrue(BroodCalculator.goesBroody(0.0, 1.0, 11, 12));
    }

    @Test
    public void theChanceMeansWhatItSays() {
        assertTrue(BroodCalculator.goesBroody(0.14, 0.15, 1, 12));
        assertFalse(BroodCalculator.goesBroody(0.15, 0.15, 1, 12));
        assertFalse(BroodCalculator.goesBroody(0.0, 0.0, 1, 12));
    }

    @Test
    public void clutchCoversTheWholeRangeEvenly() {
        int[] seen = new int[5];
        for (int i = 0; i < 300; i++) {
            seen[BroodCalculator.clutchSize(i / 300.0, 1, 3)]++;
        }
        assertEquals(0, seen[0]);
        assertEquals(100, seen[1]);
        assertEquals(100, seen[2]);
        assertEquals(100, seen[3]);
        assertEquals(0, seen[4]);
        // A roll of exactly 1 must not overflow the range.
        assertEquals(3, BroodCalculator.clutchSize(1.0, 1, 3));
        assertEquals(2, BroodCalculator.clutchSize(0.5, 2, 2));
    }
}
