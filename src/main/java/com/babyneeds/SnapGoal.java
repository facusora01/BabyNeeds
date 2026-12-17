package com.babyneeds;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A frog catching bugs off the ground: it faces a patch of grass, mud or moss and flicks its
 * tongue at it, vanilla's own tongue animation and sound. The bugs are not drawn, and the block
 * makes no sound and sheds nothing: the frog takes bugs, not grass. Everything else is the hen's pecking: most flicks miss, and a patch worked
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

    /** No crunch of grass and no bits of block: only the tongue, which has its own sound. */
    @Override
    protected void scratch(ServerLevel server, BlockPos pos, BlockState state) {
    }

    @Override
    public void stop() {
        if (animal.getPose() == Pose.USING_TONGUE) animal.setPose(Pose.STANDING);
        super.stop();
    }
}
