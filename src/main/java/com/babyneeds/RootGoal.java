package com.babyneeds;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A pig feeding itself the way a pig actually does: nose down, turning the soil over for roots and
 * grubs. This is what makes pigs playable in a wallow pen, where by definition no grass grows - they
 * were never meant to live off pasture like a cow.
 *
 * It is not free food. A patch gives less every time it is worked over and is eventually exhausted
 * until it has had time to recover, so a pig pen supports fewer animals than a pasture of the same
 * size unless the farmer brings crops. Mud is the exception: it is rich, and a wallow feeds better
 * than dry ground, which is the second reason to build one.
 *
 * Rooting also destroys pasture outright - grass turned over by a pig comes up as bare dirt. That is
 * true to life and it means a pig pen should not be your good field.
 */
public class RootGoal extends BlockConsumingGoal {

    public RootGoal(Animal animal, Species species) {
        super(animal, species);
    }

    @Override
    protected boolean isTarget(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK)
                || state.is(ModBlocks.GRAZED_DIRT.get())
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.ROOTED_DIRT)
                || state.is(Blocks.PODZOL)
                || MuddyWater.isMud(state);
    }

    /**
     * A patch that has already been worked over until there is nothing left in it is still dirt, so
     * it still looks like a target - and a pig that keeps choosing it stands there rooting bare
     * ground for nothing while fresh soil sits a few blocks away. Exhausted ground is therefore not
     * a target at all until it has recovered.
     */
    @Override
    protected boolean isTargetAt(BlockPos pos, BlockState state) {
        if (!isTarget(state)) return false;
        if (!(animal.level() instanceof ServerLevel server)) return true;

        int timesRooted = PastureData.get(server).rootsAt(pos, server.getGameTime(),
                Config.ROOT_RECOVERY_TICKS.get());
        return timesRooted < Config.MAX_ROOTS_PER_BLOCK.get();
    }

    @Override
    protected int chewDuration() {
        return Config.ROOT_TICKS.get();
    }

    @Override
    protected void consume(BlockPos pos, BlockState state) {
        if (!(animal.level() instanceof ServerLevel server)) return;

        boolean rich = MuddyWater.isMud(state);
        int timesRooted = PastureData.get(server).root(pos, server.getGameTime(),
                Config.ROOT_RECOVERY_TICKS.get());
        double food = RootingCalculator.yield(
                Config.ROOT_FOOD_VALUE.get(),
                Config.MUD_ROOT_MULTIPLIER.get(),
                rich,
                timesRooted,
                Config.MAX_ROOTS_PER_BLOCK.get());

        // Rooted-over pasture comes up as bare dirt - a pig ploughs a field it feeds on.
        stripTurf(pos);
        breakUpCompaction(server, pos, state);
        server.levelEvent(2001, pos, net.minecraft.world.level.block.Block.getId(state));

        if (food > 0.0) {
            feed(food);
        }
    }

    /**
     * A snout through compacted ground loosens it, the same job a hoe does. It comes up as freshly
     * grazed dirt on a new recovery clock rather than as plain dirt, so grass returns after the
     * usual window instead of at once: a pig ploughs the field, it does not resow it.
     */
    private void breakUpCompaction(ServerLevel server, BlockPos pos, BlockState state) {
        if (!state.is(Blocks.COARSE_DIRT)) return;
        server.setBlock(pos, ModBlocks.GRAZED_DIRT.get().defaultBlockState(),
                net.minecraft.world.level.block.Block.UPDATE_ALL);
        PastureData.get(server).markBare(pos, server.getGameTime());
    }
}
