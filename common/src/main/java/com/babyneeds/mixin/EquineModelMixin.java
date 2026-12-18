package com.babyneeds.mixin;


import com.babyneeds.ModelPoses;
import net.minecraft.client.model.animal.equine.AbstractEquineModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Horses, donkeys and mules, and the horse armour drawn with the same model: legs fold lying down. */
@Mixin(AbstractEquineModel.class)
public abstract class EquineModelMixin {

    @Shadow @Final private ModelPart rightFrontLeg;
    @Shadow @Final private ModelPart leftFrontLeg;
    @Shadow @Final private ModelPart rightHindLeg;
    @Shadow @Final private ModelPart leftHindLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/EquineRenderState;)V", at = @At("TAIL"))
    private void babyneeds$fold(EquineRenderState state, CallbackInfo ci) {
        ModelPoses.equine(state, rightFrontLeg, leftFrontLeg, rightHindLeg, leftHindLeg);
    }
}
