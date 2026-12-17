package com.babyneeds;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.SheepModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.animal.Sheep;

/**
 * Vanilla's sheep renderer with models that fold their legs. The wool is its own model, drawn by
 * its own layer, and vanilla's layer keeps that model private, so the layer is replaced by a copy
 * of it that uses the folding wool.
 */
public class PosedSheepRenderer extends SheepRenderer {

    public PosedSheepRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new PosedSheepModel(context.bakeLayer(ModelLayers.SHEEP));
        this.layers.clear();
        this.addLayer(new FurLayer(this, new PosedSheepFurModel(context.bakeLayer(ModelLayers.SHEEP_FUR))));
    }

    /** Vanilla's SheepFurLayer, unchanged but for the model it draws. */
    private static class FurLayer extends RenderLayer<Sheep, SheepModel<Sheep>> {
        private static final ResourceLocation FUR = ResourceLocation.withDefaultNamespace("textures/entity/sheep/sheep_fur.png");
        private final PosedSheepFurModel model;

        FurLayer(RenderLayerParent<Sheep, SheepModel<Sheep>> parent, PosedSheepFurModel model) {
            super(parent);
            this.model = model;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Sheep sheep, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw,
                           float headPitch) {
            if (sheep.isSheared()) return;
            if (sheep.isInvisible()) {
                if (!Minecraft.getInstance().shouldEntityAppearGlowing(sheep)) return;
                getParentModel().copyPropertiesTo(model);
                model.prepareMobModel(sheep, limbSwing, limbSwingAmount, partialTick);
                model.setupAnim(sheep, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                VertexConsumer outline = buffers.getBuffer(RenderType.outline(FUR));
                model.renderToBuffer(pose, outline, light, LivingEntityRenderer.getOverlayCoords(sheep, 0.0f),
                        0xFF000000);
                return;
            }

            int color;
            if (sheep.hasCustomName() && "jeb_".equals(sheep.getName().getString())) {
                int step = sheep.tickCount / 25 + sheep.getId();
                int colors = DyeColor.values().length;
                float t = ((float) (sheep.tickCount % 25) + partialTick) / 25.0f;
                color = FastColor.ARGB32.lerp(t, Sheep.getColor(DyeColor.byId(step % colors)),
                        Sheep.getColor(DyeColor.byId((step + 1) % colors)));
            } else {
                color = Sheep.getColor(sheep.getColor());
            }
            coloredCutoutModelCopyLayerRender(getParentModel(), model, FUR, pose, buffers, light, sheep,
                    limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, partialTick, color);
        }
    }
}
