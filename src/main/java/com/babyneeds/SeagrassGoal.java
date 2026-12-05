package com.babyneeds;

import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A turtle grazing the seagrass. It works like a hen's pecking - most bites come up short and each
 * patch tires and recovers - and for the same reason it never removes the plant: seagrass does not
 * grow back on its own, so a turtle that ate it would leave the shallows bare for good.
 */
public class SeagrassGoal extends PeckGoal {

    public SeagrassGoal(Animal animal, Species species) {
        super(animal, species);
    }

    @Override
    protected boolean isTarget(BlockState state) {
        return state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS);
    }
}
