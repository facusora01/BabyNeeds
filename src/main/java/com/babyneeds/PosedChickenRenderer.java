package com.babyneeds;

import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.animal.Chicken;

/** Vanilla's chicken, but a hen sitting down folds her legs under her. */
public class PosedChickenRenderer extends ChickenRenderer {

    public PosedChickenRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new Model(context.bakeLayer(ModelLayers.CHICKEN));
    }

    /**
     * A sitting hen's legs are folded flat beneath her, toes forward, out of sight: the shank turns
     * forward and lies a pixel and a half below the belly, so it is under the ground the bedding
     * sinks her to and shows only from below.
     */
    static class Model extends ChickenModel<Chicken> {
        private final ModelPart rightLeg;
        private final ModelPart leftLeg;

        Model(ModelPart root) {
            super(root);
            this.rightLeg = root.getChild("right_leg");
            this.leftLeg = root.getChild("left_leg");
        }

        @Override
        public void setupAnim(Chicken entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                              float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float bed = LegFold.bed(entity);
            for (ModelPart leg : new ModelPart[]{rightLeg, leftLeg}) {
                float y = leg.getInitialPose().y;
                float z = leg.getInitialPose().z;
                LegFold.tuck(leg, bed, -90.0f, y, z, 20.5f, z, 1.0f);
            }
        }
    }
}
