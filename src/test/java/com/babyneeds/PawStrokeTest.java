package com.babyneeds;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Runs the pawing stroke frame by frame through the cow's leg geometry, so the shape of the
 * animation is checked here rather than only by eye in the game.
 */
public class PawStrokeTest {

    private static final double LIFT = 0.7;
    private static final double SCRAPE = 0.2;
    private static final int FRAMES = 400;

    @Test
    public void strokeStartsAndEndsAtRestSoItLoops() {
        assertEquals(0.0, PawStroke.angle(0.0, LIFT, SCRAPE), 1e-9);
        assertEquals(0.0, PawStroke.angle(0.999999, LIFT, SCRAPE), 1e-4);
    }

    @Test
    public void legNeverJumpsBetweenFrames() {
        // The seams between lift, scrape and return must not show as a pop.
        double previous = PawStroke.angle(0.0, LIFT, SCRAPE);
        for (int i = 1; i <= FRAMES; i++) {
            double angle = PawStroke.angle(i / (double) FRAMES % 1.0, LIFT, SCRAPE);
            assertTrue("jump at frame " + i, Math.abs(angle - previous) < 0.03);
            previous = angle;
        }
    }

    @Test
    public void hoofClearsTheGroundAndBarelyDigsIn() {
        double highest = Double.NEGATIVE_INFINITY;
        double lowest = Double.POSITIVE_INFINITY;
        for (int i = 0; i < FRAMES; i++) {
            double height = PawStroke.hoofHeight(PawStroke.angle(i / (double) FRAMES, LIFT, SCRAPE));
            highest = Math.max(highest, height);
            lowest = Math.min(lowest, height);
        }
        // Lifted far enough to read as a lift at the distance a player watches from...
        assertTrue("hoof only rises " + highest, highest > 1.0);
        // ...and the rake goes into the dirt a little, as raking does, but does not bury the hoof.
        assertTrue("hoof sinks " + -lowest, lowest > -0.25);
    }

    @Test
    public void hoofIsInTheDirtWhenTheServerKicksItUp() {
        double atScrape = PawStroke.angle(PawStroke.SCRAPE_PHASE, LIFT, SCRAPE);
        assertTrue("leg is not back yet: " + atScrape, atScrape > 0.0);
        assertTrue(PawStroke.hoofHeight(atScrape) < 0.1);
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
