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
        assertTrue(Species.HORSE.beds());
        assertTrue(Species.LLAMA.beds());
        // The pig sits and lies on its flank instead; the rabbit has no rest pose.
        assertFalse(Species.PIG.beds());
        assertFalse(Species.RABBIT.beds());
    }

    @Test
    public void aDoeRunsInsteadOfFighting() {
        assertFalse(Species.RABBIT.defends());
        assertTrue(Species.HORSE.defends());
        assertTrue(Species.LLAMA.defends());
        assertTrue(Species.COW.defends());
        assertTrue(Species.WOLF.defends());
        assertFalse(Species.CAT.defends());
    }

    @Test
    public void onlyAnimalsTheGameCanFeedStarve() {
        // A barn or a pasture can keep these fed, so neglect kills them.
        assertTrue(Species.COW.starves());
        assertTrue(Species.HORSE.starves());
        // A desert, a hunt or a cave pool cannot be counted on, so hunger only stunts them.
        assertFalse(Species.CAMEL.starves());
        assertFalse(Species.WOLF.starves());
        assertFalse(Species.AXOLOTL.starves());
        assertFalse(Species.TURTLE.starves());
    }

    @Test
    public void eachKindFeedsItsOwnWay() {
        // No grass in a desert: the camel browses as well.
        assertEquals(Species.Diet.BROWSER, Species.CAMEL.diet());
        assertEquals(Species.Diet.HUNTER, Species.WOLF.diet());
        assertEquals(Species.Diet.SEAGRASS, Species.TURTLE.diet());
        assertEquals(Species.Diet.ROOTER, Species.PIG.diet());
        // Hatched, not born: on their own from day one.
        assertFalse(Species.AXOLOTL.lactates());
        assertTrue(Species.AXOLOTL.babyEatsSolids());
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
