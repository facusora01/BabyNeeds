package com.babyneeds.fabric.mixin;

import com.babyneeds.ClientRenderEvents;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Forge's RenderLivingEvent.Pre and Post, around the whole body render. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "render(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"))
    private void babyneeds$pre(LivingEntityRenderState state, PoseStack pose, MultiBufferSource buffers,
                               int light, CallbackInfo ci) {
        ClientRenderEvents.onRenderPre(state, pose);
    }

    @Inject(method = "render(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("RETURN"))
    private void babyneeds$post(LivingEntityRenderState state, PoseStack pose, MultiBufferSource buffers,
                                int light, CallbackInfo ci) {
        ClientRenderEvents.onRenderPost(state, pose);
    }
}
