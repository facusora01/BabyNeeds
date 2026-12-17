package com.babyneeds.mixin;


import com.babyneeds.ModelPoses;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Poses the cow and the pig after vanilla has animated them. Last in {@code setupAnim}, because
 * anything set before it is overwritten. The sheep and the goat have their own {@code setupAnim}
 * and their own mixins.
 */
@Mixin(QuadrupedModel.class)
public class QuadrupedModelMixin {

    @Shadow @Final protected ModelPart head;
    @Shadow @Final protected ModelPart body;
    @Shadow @Final protected ModelPart rightHindLeg;
    @Shadow @Final protected ModelPart leftHindLeg;
    @Shadow @Final protected ModelPart rightFrontLeg;
    @Shadow @Final protected ModelPart leftFrontLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)V",
            at = @At("TAIL"))
    private void babyneeds$pose(LivingEntityRenderState state, CallbackInfo ci) {
        ModelPoses.quadruped(this, state, head, body, rightFrontLeg, leftFrontLeg, rightHindLeg, leftHindLeg);
    }
}
