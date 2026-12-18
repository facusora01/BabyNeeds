package com.babyneeds.fabric;

import com.babyneeds.Config;
import com.babyneeds.MudDensityCalculator;
import com.babyneeds.MuddyWater;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Makes ordinary water look muddy near a wallow, as on Forge: the water stays vanilla water and only
 * its tint changes. Since 26.1 the tint is part of water's baked fluid model, so a mixin on the model
 * set swaps the model for one whose tint is answered from how much mud is around.
 */
// ponytail: tint only. The brown fog under a wallow needs a fog hook Fabric API does not have.
public final class MurkyWaterRendering {

    /** Silty brown, dark enough to read as a wallow but still recognisably water. */
    private static final int MUD_TINT = 0x6B5230;

    private MurkyWaterRendering() {
    }

    /** Water's model with the muddy tint, or the model untouched when muddy water is off. */
    public static FluidModel muddy(FluidModel clean) {
        if (!Config.MUDDY_WATER.get() || clean.tintSource() instanceof MuddyTint) return clean;
        return new FluidModel(clean.layer(), clean.stillMaterial(), clean.flowingMaterial(),
                clean.overlayMaterial(), new MuddyTint(clean.tintSource()));
    }

    /**
     * Vanilla's water tint, shifted towards mud. Blended against the biome's own water colour rather
     * than a generic blue, so the shift into brown starts from exactly the colour of the water beside
     * it and the pool shades from its banks inwards.
     */
    private record MuddyTint(BlockTintSource base) implements BlockTintSource {
        @Override
        public int color(BlockState state) {
            return base.color(state);
        }

        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter getter, BlockPos pos) {
            double density = MuddyWater.mudDensity(getter, pos);
            if (density <= 0.0) return base.colorInWorld(state, getter, pos);

            int clean = BiomeColors.getAverageWaterColor(getter, pos);
            double strength = MudDensityCalculator.strength(density, MuddyWater.MURK_SATURATION);
            return MudDensityCalculator.blend(clean, MUD_TINT, strength);
        }
    }
}
