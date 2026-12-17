package com.babyneeds;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A panda breaking a bamboo stalk. It bites through a segment it can reach and eats it; the stalk
 * above loses its footing and falls as bamboo, which it picks up off the ground later
 * ({@link ScavengeGoal}). The bottom segment is never taken, so the plant grows back from it.
 */
public class BambooGoal extends BlockConsumingGoal {

    public BambooGoal(Animal animal, Species species) {
        super(animal, species);
    }

    @Override
    protected boolean isTarget(BlockState state) {
        return state.is(Blocks.BAMBOO);
    }

    @Override
    protected boolean isTargetAt(BlockPos pos, BlockState state) {
        return isTarget(state) && animal.level().getBlockState(pos.below()).is(Blocks.BAMBOO);
    }

    /** A sitting panda reaches up its stalk: the segment above its head as well. */
    @Override
    protected int scanAbove() {
        return 2;
    }

    @Override
    protected double reachSq() {
        return 9.0;
    }

    @Override
    protected int chewDuration() {
        return Config.PECK_TICKS.get() * 2;
    }

    @Override
    protected void consume(BlockPos pos, BlockState state) {
        if (!(animal.level() instanceof ServerLevel server)) return;
        server.destroyBlock(pos, false);
        feed(Config.BROWSE_FOOD_VALUE.get() * 2.0);
    }
}
