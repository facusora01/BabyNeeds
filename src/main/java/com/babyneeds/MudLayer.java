package com.babyneeds;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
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

    /** Wet silt: dark, desaturated brown. */
    private static final int RED = 87;
    private static final int GREEN = 66;
    private static final int BLUE = 38;
    /** Never fully opaque - some of the animal underneath should always show through. */
    private static final float MAX_ALPHA = 0.85f;

    /**
     * The renderer this layer sits on. The wash is drawn with the animal's own texture, asked of the
     * renderer each frame: pigs have one per variant and, since 26.1, another for babies, laid out
     * differently, so any fixed texture is wrong for some of them.
     */
    private final LivingEntityRenderer<?, S, M> renderer;

    public MudLayer(LivingEntityRenderer<?, S, M> renderer) {
        super(renderer);
        this.renderer = renderer;
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int packedLight, S state,
                       float yRot, float xRot) {
        Entity entity = PosedState.entityOf(state);
        if (state.isInvisible || entity == null) return;

        ClientStageCache.Entry entry = ClientStageCache.peek(entity.getId());
        if (entry == null) return;

        float muddiness = entry.muddiness();
        if (muddiness <= 0.02f) return;

        int alpha = Math.round(muddiness * MAX_ALPHA * 255.0f);
        // Since 1.21.10 the short submitModel takes the outline colour, not a tint: the wash needs
        // the long form. order(1) draws it after the body, as vanilla's slime outer layer does.
        collector.order(1).submitModel(getParentModel(), state, pose,
                RenderTypes.entityTranslucent(renderer.getTextureLocation(state)),
                packedLight, OverlayTexture.NO_OVERLAY, ARGB.color(alpha, RED, GREEN, BLUE), null, 0, null);
    }
}
