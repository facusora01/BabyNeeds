package com.babyneeds;

import java.util.EnumSet;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;

/**
 * Keeps a settled animal settled. An animal that is sitting, lying or wallowing does not walk, and
 * this is the thing that makes that true no matter what put it in that pose - a goal of its own, an
 * operator command, or anything added later.
 *
 * It has to be a goal rather than a tick handler. Movement is decided inside the AI step, so
 * stopping navigation from an entity tick event happens before the AI runs and gets undone
 * immediately afterwards - which is exactly how a pig ended up strolling around in a sitting pose.
 * Holding the MOVE and JUMP flags at the top priority takes the decision away from every goal below
 * it instead of arguing with them after the fact.
 */
public class HoldPoseGoal extends Goal {

    private final Animal animal;
    /** The way it faces, fixed when it settles so a rolling animal does not slowly turn. */
    private float facing;

    public HoldPoseGoal(Animal animal) {
        this.animal = animal;
        setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (!AnimalState.pose(animal).isResting()) return false;
        // In water deep enough that vanilla would swim it up, the pose ends: holding the JUMP flag
        // here is what keeps the float goal from running, and a pig still rolling there drowns.
        if (mustSwim(animal)) {
            AnimalEvents.setPose(animal, PigPose.STANDING);
            return false;
        }
        return true;
    }

    /** The same depth at which vanilla's float goal makes a mob swim. */
    static boolean mustSwim(Animal animal) {
        return animal.isInWater() && animal.getFluidHeight(FluidTags.WATER) > animal.getFluidJumpThreshold();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        animal.getNavigation().stop();
        facing = animal.yBodyRot;
    }

    @Override
    public void tick() {
        animal.getNavigation().stop();
        // Downward motion is left alone so a settled animal still falls if the ground goes away.
        animal.setDeltaMovement(0.0, Math.min(0.0, animal.getDeltaMovement().y), 0.0);

        if (AnimalState.pose(animal) == PigPose.WALLOWING) {
            holdFacing();
        }
    }

    /**
     * A rolling animal is not steering: it rolls over on the spot, so letting the usual drift turn
     * it would spin it round while it is on its back.
     */
    private void holdFacing() {
        animal.setYRot(facing);
        animal.yBodyRot = facing;
        animal.yBodyRotO = facing;
    }
}
