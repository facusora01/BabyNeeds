package com.babyneeds.mixin;


import com.babyneeds.ModelPoses;
import net.minecraft.client.model.animal.chicken.ChickenModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A sitting hen folds her legs out of sight under her. */
@Mixin(ChickenModel.class)
public abstract class ChickenModelMixin {

    @Shadow @Final private ModelPart rightLeg;
    @Shadow @Final private ModelPart leftLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/ChickenRenderState;)V", at = @At("TAIL"))
    private void babyneeds$fold(ChickenRenderState state, CallbackInfo ci) {
        ModelPoses.chicken(state, rightLeg, leftLeg);
    }
}
