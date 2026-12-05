package com.babyneeds;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A camel browsing the desert, where there is no grass to graze: the twigs of a dead bush and the
 * top of a cactus.
 *
 * Neither may be used up for good, because neither comes back the way grass does. A dead bush never
 * regrows, so it is only stripped of what it has - each bush tires and recovers like a patch a hen
 * pecks at. A cactus does regrow, from its base, so a camel bites off the top block of a column two
 * or more tall and leaves the base to grow it back; a lone block is only nibbled. Camels take no
 * harm from the spines (see {@link AnimalEvents}), as real ones do not.
 */
public class BrowseGoal extends BlockConsumingGoal {

    public BrowseGoal(Animal animal, Species species) {
        super(animal, species);
    }

    @Override
    protected boolean isTarget(BlockState state) {
        return state.is(Blocks.DEAD_BUSH) || state.is(Blocks.CACTUS);
    }

    @Override
    protected boolean isTargetAt(BlockPos pos, BlockState state) {
        if (!isTarget(state)) return false;
        // The top of a cactus column, which is the only part a camel reaches for.
        if (state.is(Blocks.CACTUS) && animal.level().getBlockState(pos.above()).is(Blocks.CACTUS)) return false;
        if (!(animal.level() instanceof ServerLevel server)) return true;
        return PastureData.get(server).rootsAt(pos, server.getGameTime(),
                Config.ROOT_RECOVERY_TICKS.get()) < Config.MAX_ROOTS_PER_BLOCK.get();
    }

    /** A camel is tall and its neck is long: it eats the top of a cactus from beside it. */
    @Override
    protected double reachSq() {
        // A long neck: the top of a three-block cactus from beside it, standing off its spines.
        return 9.0;
    }

    @Override
    protected int scanAbove() {
        return 2;
    }

    @Override
    protected int chewDuration() {
        return Config.PECK_TICKS.get() * 2;
    }

    @Override
    protected void consume(BlockPos pos, BlockState state) {
        if (!(animal.level() instanceof ServerLevel server)) return;
        double base = Config.BROWSE_FOOD_VALUE.get();

        if (state.is(Blocks.CACTUS) && server.getBlockState(pos.below()).is(Blocks.CACTUS)) {
            // The whole top block: a full meal, and the cactus grows it back.
            server.destroyBlock(pos, false);
            feed(base * 2.0);
            return;
        }

        int timesWorked = PastureData.get(server).root(pos, server.getGameTime(),
                Config.ROOT_RECOVERY_TICKS.get());
        double food = RootingCalculator.yield(base, 1.0, false, timesWorked, Config.MAX_ROOTS_PER_BLOCK.get());
        server.levelEvent(2001, pos, Block.getId(state));
        if (food > 0.0) {
            feed(food);
        }
    }
}
