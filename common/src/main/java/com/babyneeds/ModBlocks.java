package com.babyneeds;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Supplier;

public class ModBlocks {

    public static final String GRAZED_DIRT_ID = "grazed_dirt";

    /**
     * Ground the herd has eaten the turf off. It is dirt in every way a player can tell - same
     * texture, same sound, same shovel, and it drops dirt - and differs in exactly one: it is not
     * {@code Blocks.DIRT}, and vanilla decides where to creep grass with a hard identity check
     * against that block rather than with a tag.
     *
     * That one difference is the whole pasture system. Grass otherwise floods back over grazed
     * ground within seconds, which resets the trampling record long before soil could ever be worn
     * out - and the previous fix, taking the turf off again after vanilla put it there, made the
     * field visibly flicker between grass and dirt. Ground that is simply never a valid target does
     * not flicker: it sits bare until its recovery window is up, and then it is turned back into
     * ordinary dirt and vanilla is welcome to it.
     *
     * Set by the loader when it registers the block under {@link #GRAZED_DIRT_ID}.
     */
    public static Supplier<Block> GRAZED_DIRT;

    /** Since 1.21.2 a block has to know its own id when it is built. */
    public static Block createGrazedDirt(ResourceKey<Block> id) {
        return new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).setId(id));
    }
}
