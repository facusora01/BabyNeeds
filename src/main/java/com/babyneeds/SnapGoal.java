package com.babyneeds;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A frog catching bugs off the ground: it faces a patch of grass, mud or moss and flicks its
 * tongue at it, vanilla's own tongue animation. The bugs are not drawn; the bits flying off the
 * block are the catch. Everything else is the hen's pecking: most flicks miss, and a patch worked
 * over has nothing left until it recovers, so a frog has to keep moving. Without it, a frog far from
 * the small slimes it hunts would have nothing at all to eat.
 */
public class SnapGoal extends PeckGoal {

    public SnapGoal(Animal animal, Species species) {
        super(animal, species);
    }

    /** The hen's ground, plus the wet places bugs gather: mud, moss and lily pads. */
    @Override
    protected boolean isTarget(BlockState state) {
        return super.isTarget(state)
                || state.is(Blocks.MUD)
                || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.LILY_PAD);
    }

    /** Within a tongue's length, not a beak's. */
    @Override
    protected double reachSq() {
        return 4.0;
    }

    @Override
    protected void startEatingAnimation() {
        animal.setPose(Pose.USING_TONGUE);
        animal.playSound(SoundEvents.FROG_TONGUE, 2.0f, 1.0f);
    }

    @Override
    protected void consume(BlockPos pos, BlockState state) {
        animal.setPose(Pose.STANDING);
        super.consume(pos, state);
    }

    @Override
    public void stop() {
        if (animal.getPose() == Pose.USING_TONGUE) animal.setPose(Pose.STANDING);
        super.stop();
    }
}
