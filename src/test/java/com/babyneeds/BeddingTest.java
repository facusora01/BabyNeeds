package com.babyneeds;

import org.junit.Test;

import static org.junit.Assert.*;

public class BeddingTest {

    @Test
    public void onlyRuminantsLieOnTheirChest() {
        assertTrue(Species.COW.beds());
        assertTrue(Species.SHEEP.beds());
        assertTrue(Species.GOAT.beds());
        // The pig sits and lies on its flank; the chicken has no pose at all.
        assertFalse(Species.PIG.beds());
        assertFalse(Species.CHICKEN.beds());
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
