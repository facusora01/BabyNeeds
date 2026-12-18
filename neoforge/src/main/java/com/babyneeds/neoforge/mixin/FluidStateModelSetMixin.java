package com.babyneeds.neoforge.mixin;

import com.babyneeds.neoforge.MurkyWaterRendering;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Since 26.1 water's tint is part of its baked fluid model. Vanilla registers that model itself and
 * NeoForge's registration event refuses to replace it, so the baked set is wrapped on its way out.
 */
@Mixin(FluidStateModelSet.class)
public abstract class FluidStateModelSetMixin {

    @Inject(method = "bake", at = @At("RETURN"), cancellable = true)
    private static void babyneeds$muddyWater(CallbackInfoReturnable<Map<Fluid, FluidModel>> cir) {
        Map<Fluid, FluidModel> models = new HashMap<>(cir.getReturnValue());
        models.computeIfPresent(Fluids.WATER, (fluid, model) -> MurkyWaterRendering.muddy(model));
        models.computeIfPresent(Fluids.FLOWING_WATER, (fluid, model) -> MurkyWaterRendering.muddy(model));
        cir.setReturnValue(models);
    }
}
