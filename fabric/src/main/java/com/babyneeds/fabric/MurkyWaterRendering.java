package com.babyneeds.fabric;

import com.babyneeds.Config;
import com.babyneeds.MudDensityCalculator;
import com.babyneeds.MuddyWater;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

/**
 * Makes ordinary water look muddy near a wallow, as on Forge: the water stays vanilla water and only
 * its tint changes. Fabric lets a mod replace a fluid's render handler outright, so the vanilla one
 * is wrapped and asked for everything but the colour.
 */
// ponytail: tint only. The brown fog under a wallow needs a fog hook Fabric API does not have.
public final class MurkyWaterRendering {

    /** Silty brown, dark enough to read as a wallow but still recognisably water. */
    private static final int MUD_TINT = 0x6B5230;

    private MurkyWaterRendering() {
    }

    /** Called after every resource load, see LiquidBlockRendererMixin. */
    public static void install() {
        if (!Config.MUDDY_WATER.get()) return;
        FluidRenderHandler base = FluidRenderHandlerRegistry.INSTANCE.get(Fluids.WATER);
        if (base == null) return;
        FluidRenderHandler murky = new FluidRenderHandler() {
            @Override
            public TextureAtlasSprite[] getFluidSprites(@Nullable BlockAndTintGetter view, @Nullable BlockPos pos,
                                                        FluidState state) {
                return base.getFluidSprites(view, pos, state);
            }

            @Override
            public int getFluidColor(@Nullable BlockAndTintGetter view, @Nullable BlockPos pos, FluidState state) {
                if (view == null || pos == null) return base.getFluidColor(view, pos, state);
                double density = MuddyWater.mudDensity(view, pos);
                if (density <= 0.0) return base.getFluidColor(view, pos, state);
                int clean = BiomeColors.getAverageWaterColor(view, pos);
                double strength = MudDensityCalculator.strength(density, MuddyWater.MURK_SATURATION);
                return MudDensityCalculator.blend(clean, MUD_TINT, strength);
            }

            @Override
            public void reloadTextures(TextureAtlas textureAtlas) {
                base.reloadTextures(textureAtlas);
            }
        };
        FluidRenderHandlerRegistry.INSTANCE.register(Fluids.WATER, murky);
        FluidRenderHandlerRegistry.INSTANCE.register(Fluids.FLOWING_WATER, murky);
    }
}
