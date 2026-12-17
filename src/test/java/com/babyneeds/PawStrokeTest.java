package com.babyneeds;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Runs the pawing stroke frame by frame through the cow's leg geometry, so the shape of the
 * animation is checked here rather than only by eye in the game.
 */
public class PawStrokeTest {

    private static final double RAISE = 2.5;
    private static final double DRAG = 0.55;
    private static final int FRAMES = 400;

    private static double angle(int frame) {
        return PawStroke.angle(frame / (double) FRAMES % 1.0, DRAG);
    }

    private static double raise(int frame) {
        return PawStroke.raise(frame / (double) FRAMES % 1.0, RAISE);
    }

    @Test
    public void strokeStartsAndEndsAtRestSoItLoops() {
        assertEquals(0.0, PawStroke.angle(0.0, DRAG), 1e-9);
        assertEquals(0.0, PawStroke.angle(0.999999, DRAG), 1e-4);
        assertEquals(0.0, PawStroke.raise(0.999999, RAISE), 1e-4);
    }

    @Test
    public void legNeverJumpsBetweenFrames() {
        // The seams between the drag and the return must not show as a pop.
        for (int i = 1; i <= FRAMES; i++) {
            assertTrue("angle jumps at frame " + i, Math.abs(angle(i) - angle(i - 1)) < 0.03);
            assertTrue("hoof jumps at frame " + i, Math.abs(raise(i) - raise(i - 1)) < 0.1);
        }
    }

    @Test
    public void hoofOnlyEverGoesBackwardsOnTheGround() {
        // The complaint this was written for: a hoof that moves forward along the ground reads as
        // kicking dirt ahead of her, not as pawing. On the ground it may only go back.
        for (int i = 1; i <= FRAMES; i++) {
            boolean grounded = raise(i) < 0.5 && raise(i - 1) < 0.5;
            if (grounded) assertTrue("hoof slides forward at frame " + i, angle(i) >= angle(i - 1) - 1e-9);
        }
    }

    @Test
    public void dragStartsUnderHerAndEndsWellBehind() {
        double furthest = 0.0;
        for (int i = 0; i < FRAMES; i++) {
            assertTrue("hoof goes ahead of her at frame " + i, angle(i) >= -1e-9);
            furthest = Math.max(furthest, angle(i));
        }
        assertEquals(DRAG, furthest, 0.01);
    }

    @Test
    public void hoofIsLiftedForTheWayForward() {
        double highest = 0.0;
        for (int i = 0; i < FRAMES; i++) highest = Math.max(highest, raise(i));
        assertTrue("hoof only rises " + highest, highest > 2.0);
    }

    @Test
    public void pivotShiftPutsTheHoofWhereTheStrokeSays() {
        // Moving the pivot by the shift must land the hoof at the stroke's height for any angle.
        for (int i = 0; i < FRAMES; i++) {
            double shift = PawStroke.pivotShift(angle(i), raise(i));
            // +y is down: shifting the pivot by s lowers the hoof by s.
            assertEquals(raise(i), PawStroke.hoofHeight(angle(i)) - shift, 1e-9);
        }
    }

    @Test
    public void hoofIsInTheDirtWhenTheServerKicksItUp() {
        double atScrape = PawStroke.angle(PawStroke.SCRAPE_PHASE, DRAG);
        assertTrue("leg is not going back yet: " + atScrape, atScrape > 0.1);
        assertEquals(0.0, PawStroke.raise(PawStroke.SCRAPE_PHASE, RAISE), 1e-9);
    }

    @Test
    public void serverScrapesOncePerStroke() {
        int scrapes = 0;
        for (long t = 0; t < PawStroke.PERIOD_TICKS * 3; t++) {
            if (PawStroke.scrapesOn(t)) scrapes++;
        }
        assertEquals(3, scrapes);
    }

    @Test
    public void phaseWrapsEveryPeriod() {
        assertEquals(0.0, PawStroke.phase(100 + PawStroke.PERIOD_TICKS, 0.0, 100), 1e-9);
        assertEquals(0.5, PawStroke.phase(100 + PawStroke.PERIOD_TICKS / 2, 0.0, 100), 1e-9);
    }
}
