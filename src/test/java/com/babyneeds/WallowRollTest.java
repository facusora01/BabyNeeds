package com.babyneeds;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class WallowRollTest {

    private static final double HALF_WIDTH = 5.0;
    private static final double UP = 4.0;
    private static final double DOWN = 10.0;

    @Test
    public void restsOnWhicheverFaceIsDown() {
        assertEquals(DOWN, WallowRoll.axisHeight(0.0, HALF_WIDTH, UP, DOWN, 0.0), 1e-9);           // hooves
        assertEquals(HALF_WIDTH, WallowRoll.axisHeight(Math.PI / 2, HALF_WIDTH, UP, DOWN, 0.0), 1e-9); // flank
        assertEquals(HALF_WIDTH, WallowRoll.axisHeight(-Math.PI / 2, HALF_WIDTH, UP, DOWN, 0.0), 1e-9);
        assertEquals(UP, WallowRoll.axisHeight(Math.PI, HALF_WIDTH, UP, DOWN, 0.0), 1e-9);           // back
    }

    @Test
    public void ridesUpOntoTheCornerInBetween() {
        double corner = WallowRoll.axisHeight(Math.PI / 4, HALF_WIDTH, UP, DOWN, 0.0);
        assertEquals((HALF_WIDTH + DOWN) * Math.sqrt(0.5), corner, 1e-9);
    }

    @Test
    public void roundedCornersKeepTheFlatFacesAndSoftenTheEdges() {
        double corner = 3.0;
        assertEquals(DOWN, WallowRoll.axisHeight(0.0, HALF_WIDTH, UP, DOWN, corner), 1e-9);
        assertEquals(HALF_WIDTH, WallowRoll.axisHeight(Math.PI / 2, HALF_WIDTH, UP, DOWN, corner), 1e-9);
        assertEquals(UP, WallowRoll.axisHeight(Math.PI, HALF_WIDTH, UP, DOWN, corner), 1e-9);
        double sharp = WallowRoll.axisHeight(3 * Math.PI / 4, HALF_WIDTH, UP, DOWN, 0.0);
        double round = WallowRoll.axisHeight(3 * Math.PI / 4, HALF_WIDTH, UP, DOWN, corner);
        assertEquals(true, round < sharp);
    }
}
