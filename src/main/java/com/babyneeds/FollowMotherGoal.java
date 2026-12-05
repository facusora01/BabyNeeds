package com.babyneeds;

import java.util.EnumSet;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;

/**
 * A dependent baby keeps up with its own mother. Vanilla's follow-parent goal trails the nearest
 * adult it can see within a few blocks, so a mother that ran off (to defend it, say) left the calf
 * standing where it was, and the two lost each other. This one follows her specifically, from as far
 * away as a baby will look for her to nurse, and hurries when she is far off.
 */
public class FollowMotherGoal extends Goal {

    /** Closer than this she is in reach and it does not need to follow her. */
    private static final double START_DISTANCE = 6.0;
    private static final double STOP_DISTANCE = 3.0;
    /** Further off than this it hurries. */
    private static final double FAR_DISTANCE = 12.0;

    private final Animal baby;
    private Animal mother;
    private int repathTicks;

    public FollowMotherGoal(Animal baby) {
        this.baby = baby;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!AnimalState.isInitialized(baby)) return false;
        GrowthStage stage = AnimalState.stage(baby);
        if (stage != GrowthStage.BABY && stage != GrowthStage.WEANLING) return false;

        Animal found = AnimalState.findMother(baby);
        if (found == null || baby.distanceToSqr(found) < START_DISTANCE * START_DISTANCE) return false;
        mother = found;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return mother != null && mother.isAlive()
                && baby.distanceToSqr(mother) > STOP_DISTANCE * STOP_DISTANCE
                && AnimalState.findMother(baby) == mother;
    }

    @Override
    public void start() {
        repathTicks = 0;
    }

    @Override
    public void stop() {
        mother = null;
        baby.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (--repathTicks > 0) return;
        repathTicks = 10;
        double speed = baby.distanceToSqr(mother) > FAR_DISTANCE * FAR_DISTANCE ? 1.6 : 1.2;
        // An axolotl's base speed is 1.0 where a cow's is 0.2: the same multiplier sent the baby
        // darting through the water. This brings it down to vanilla's own swimming pace.
        if (AnimalState.speciesOf(baby) == Species.AXOLOTL) speed *= 0.4;
        baby.getNavigation().moveTo(mother, speed);
    }
}
