package com.babyneeds;

/**
 * What an animal is doing with its body. The server decides the pose; the client eases into it over
 * time rather than snapping, which is the whole reason this is an enum with a sync packet instead of
 * the boolean it started as - a sow that teleports onto her side reads as a bug, not as an animal
 * lying down.
 */
public enum PigPose {
    /** On its feet, walking, eating, being a pig. */
    STANDING(0),
    /** Sat down on its haunches. Idle behaviour: nothing asked it to, it just felt like it. */
    SITTING(1),
    /** Flat on its side. A sow does this to nurse, because piglets cannot reach a standing sow. */
    LYING(2),
    /** On its side in the mud and rocking, which is what actually coats a pig in mud. */
    WALLOWING(3),
    /**
     * Head lowered to the ground - grazing, rooting, or the dip before a headbutt. The body stays
     * upright: only the neck moves, which is the difference between an animal eating and an animal
     * falling over.
     */
    HEAD_DOWN(4),
    /**
     * A cow squaring up to charge: planted, head low, raking the ground with a front hoof. Timed by
     * the same head-down timer, so one left behind by an interrupted charge still clears itself.
     */
    PAWING(5),
    /**
     * Lying on its chest with its legs folded under it - how a cow, a sheep or a goat rests. Not on
     * its side: a ruminant lies sternal so it can go on chewing the cud.
     */
    BEDDED(6);

    private final int index;

    PigPose(int index) {
        this.index = index;
    }

    public int index() {
        return index;
    }

    /** Poses where the animal is flat on its flank - the ones a piglet can nurse from. */
    public boolean isOnSide() {
        return this == LYING || this == WALLOWING;
    }

    /** Poses that stop the animal walking off. Head down is not one: it is eating, not resting. */
    public boolean isResting() {
        return this == SITTING || this == BEDDED || isOnSide();
    }

    public static PigPose byIndex(int index) {
        PigPose[] values = values();
        if (index < 0 || index >= values.length) return STANDING;
        return values[index];
    }
}
