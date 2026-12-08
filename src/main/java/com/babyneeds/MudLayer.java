package com.babyneeds;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;

/**
 * The mud a pig picks up from rolling in a wallow. Rather than shipping a second skin, this draws
 * the animal's own model again in a translucent brown wash whose opacity is how filthy it is, so a
 * pig fresh out of the mud is dark and caked and one that has been dry for a while is barely marked.
 *
 * It fades as the pig dries off and washes away in clean water, so the coating is a live readout of
 * what the animal has been doing rather than a permanent skin swap.
 */
public class MudLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {

    private static final ResourceLocation PIG_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/entity/pig/temperate_pig.png");
    /** Wet silt: dark, desaturated brown. */
    private static final int RED = 87;
    private static final int GREEN = 66;
    private static final int BLUE = 38;
    /** Never fully opaque - some of the animal underneath should always show through. */
    private static final float MAX_ALPHA = 0.85f;

    public MudLayer(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int packedLight, S state,
                       float yRot, float xRot) {
        Entity entity = PosedState.entityOf(state);
        if (state.isInvisible || entity == null) return;

        ClientStageCache.Entry entry = ClientStageCache.peek(entity.getId());
        if (entry == null) return;

        float muddiness = entry.muddiness();
        if (muddiness <= 0.02f) return;

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(PIG_TEXTURE));
        int alpha = Math.round(muddiness * MAX_ALPHA * 255.0f);
        getParentModel().renderToBuffer(pose, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                ARGB.color(alpha, RED, GREEN, BLUE));
    }
}
