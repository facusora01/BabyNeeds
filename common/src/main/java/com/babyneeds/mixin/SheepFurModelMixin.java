package com.babyneeds.mixin;


import com.babyneeds.ModelPoses;
import net.minecraft.client.model.animal.sheep.SheepFurModel;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Folds the legs once vanilla has finished. See {@link com.babyneeds.LegFold}. */
@Mixin(SheepFurModel.class)
public abstract class SheepFurModelMixin extends QuadrupedModel<SheepRenderState> {

    private SheepFurModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/SheepRenderState;)V", at = @At("TAIL"))
    private void babyneeds$fold(SheepRenderState state, CallbackInfo ci) {
        ModelPoses.fold(state, head, rightFrontLeg, leftFrontLeg, rightHindLeg, leftHindLeg);
    }
}
