package com.babyneeds.fabric.mixin;

import com.babyneeds.fabric.MurkyWaterRendering;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fabric API for 1.20.1 registers vanilla water's handler here, again on every resource load, over
 * whatever a mod had put in its place. The priority makes this run after it.
 */
@Mixin(value = LiquidBlockRenderer.class, priority = 1100)
public abstract class LiquidBlockRendererMixin {

    @Inject(method = "setupSprites", at = @At("RETURN"))
    private void babyneeds$tintWater(CallbackInfo ci) {
        MurkyWaterRendering.install();
    }
}
