package com.babyneeds;

import java.util.EnumSet;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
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
            if (AnimalState.isInMud(animal)) {
                wallow();
            }
        }
    }

    /**
     * Rolling in mud: it coats the animal, and it throws mud around while it happens. Here rather
     * than in the goal that chose to roll, so a roll started any way at all - its own idea, an
     * operator command - gets the pig muddy. Rolling on anything but mud coats nothing.
     */
    private void wallow() {
        AnimalState.setMuddiness(animal,
                Math.min(1.0, AnimalState.muddiness(animal) + Config.WALLOW_MUD_PER_TICK.get()));

        if (!(animal.level() instanceof ServerLevel server)) return;
        if (animal.tickCount % 6 == 0) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()),
                    animal.getX(), animal.getY(0.3), animal.getZ(), 6, 0.35, 0.1, 0.35, 0.02);
        }
        if (animal.tickCount % 25 == 0) {
            animal.playSound(SoundEvents.MUD_STEP, 0.7f, 0.8f + animal.getRandom().nextFloat() * 0.3f);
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
