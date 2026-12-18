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
        // Third batch: the vixen, the panda and the she-bear stand their ground; a frog has no
        // young to defend.
        assertTrue(Species.FOX.defends());
        assertTrue(Species.PANDA.defends());
        assertTrue(Species.POLAR_BEAR.defends());
        assertFalse(Species.FROG.defends());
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
        assertEquals(Species.Diet.HUNTER, Species.FOX.diet());
        assertEquals(Species.Diet.HUNTER, Species.POLAR_BEAR.diet());
        assertEquals(Species.Diet.HUNTER, Species.FROG.diet());
        assertEquals(Species.Diet.BAMBOO, Species.PANDA.diet());
        // Cubs nurse; a frog is only ever met grown.
        assertTrue(Species.PANDA.lactates());
        assertTrue(Species.POLAR_BEAR.lactates());
        assertFalse(Species.FROG.lactates());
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
