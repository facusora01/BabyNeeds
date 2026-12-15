package com.babyneeds;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.LlamaModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LlamaRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.item.DyeColor;

/**
 * Vanilla's llama, but one lying down kneels the way a camelid does, all four legs folded flat
 * under the body. The carpet is drawn by its own model, so it gets the same pose. Not used for the
 * trader llama, which never lies down.
 */
public class PosedLlamaRenderer extends LlamaRenderer {

    public PosedLlamaRenderer(EntityRendererProvider.Context context) {
        super(context, ModelLayers.LLAMA);
        this.model = new Model(context.bakeLayer(ModelLayers.LLAMA));
        this.layers.clear();
        this.addLayer(new DecorLayer(this, new Model(context.bakeLayer(ModelLayers.LLAMA_DECOR))));
    }

    /**
     * Front legs folded back under the chest, hind legs forward under the belly, each half its
     * length, laid end to end so they do not overlap.
     */
    static class Model extends LlamaModel<Llama> {
        private final ModelPart[] front;
        private final ModelPart[] hind;

        Model(ModelPart root) {
            super(root);
            this.front = new ModelPart[]{root.getChild("right_front_leg"), root.getChild("left_front_leg")};
            this.hind = new ModelPart[]{root.getChild("right_hind_leg"), root.getChild("left_hind_leg")};
        }

        @Override
        public void setupAnim(Llama entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                              float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float bed = LegFold.bed(entity);
            // Pivots that leave a pixel and a half of the folded legs below the belly, enough to
            // see through glass and no more. Vanilla draws a young llama's legs shrunk more in
            // height than its body, so its pivot sits lower.
            float y = entity.isBaby() ? 18.5f : 11.5f;
            for (ModelPart leg : front) {
                LegFold.tuck(leg, bed, 90.0f, leg.getInitialPose().y, leg.getInitialPose().z, y, -6.0f, 0.5f);
            }
            for (ModelPart leg : hind) {
                LegFold.tuck(leg, bed, -90.0f, leg.getInitialPose().y, leg.getInitialPose().z, y, 8.0f, 0.5f);
            }
        }
    }

    /** Vanilla's LlamaDecorLayer, unchanged but for the model it draws. */
    private static class DecorLayer extends RenderLayer<Llama, LlamaModel<Llama>> {
        private static final ResourceLocation[] DECOR = new ResourceLocation[DyeColor.values().length];
        static {
            for (DyeColor color : DyeColor.values()) {
                DECOR[color.getId()] = new ResourceLocation("textures/entity/llama/decor/" + color.getName() + ".png");
            }
        }
        private final Model model;

        DecorLayer(RenderLayerParent<Llama, LlamaModel<Llama>> parent, Model model) {
            super(parent);
            this.model = model;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Llama llama, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw,
                           float headPitch) {
            DyeColor swag = llama.getSwag();
            if (swag == null) return;
            getParentModel().copyPropertiesTo(model);
            model.setupAnim(llama, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(DECOR[swag.getId()]));
            model.renderToBuffer(pose, buffer, light, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);
        }
    }
}
