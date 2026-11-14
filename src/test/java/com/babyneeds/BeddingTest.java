package com.babyneeds;

import org.junit.Test;

import static org.junit.Assert.*;

public class BeddingTest {

    @Test
    public void everyoneButThePigRestsOnItsChest() {
        assertTrue(Species.COW.beds());
        assertTrue(Species.SHEEP.beds());
        assertTrue(Species.GOAT.beds());
        // A hen sinks onto a clutch or into a dust bath.
        assertTrue(Species.CHICKEN.beds());
        // The pig sits and lies on its flank instead.
        assertFalse(Species.PIG.beds());
    }

    @Test
    public void sinkingNeverBuriesTheBody() {
        // The sink is the leg showing under the belly; past a block the body itself goes under.
        for (Species species : Species.values()) {
            assertTrue(species.beddedDepth() >= 0.0 && species.beddedDepth() < 1.0);
        }
    }

    @Test
    public void lyingDownIsARestThatHoldsItStill() {
        assertTrue(PigPose.BEDDED.isResting());
        assertFalse(PigPose.BEDDED.isOnSide());
        assertEquals(PigPose.BEDDED, PigPose.byIndex(PigPose.BEDDED.index()));
    }
}
