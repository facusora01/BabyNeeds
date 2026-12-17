package com.babyneeds.mixin;


import com.babyneeds.ModelPoses;
import net.minecraft.client.model.animal.llama.LlamaModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LlamaRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Llamas and their carpet, drawn with the same model: the legs fold under the body lying down. */
@Mixin(LlamaModel.class)
public abstract class LlamaModelMixin {

    @Shadow @Final private ModelPart rightFrontLeg;
    @Shadow @Final private ModelPart leftFrontLeg;
    @Shadow @Final private ModelPart rightHindLeg;
    @Shadow @Final private ModelPart leftHindLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/LlamaRenderState;)V", at = @At("TAIL"))
    private void babyneeds$fold(LlamaRenderState state, CallbackInfo ci) {
        ModelPoses.llama(state, rightFrontLeg, leftFrontLeg, rightHindLeg, leftHindLeg);
    }
}
