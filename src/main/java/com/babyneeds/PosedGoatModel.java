package com.babyneeds;

import net.minecraft.client.model.GoatModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.animal.goat.Goat;

/**
 * A goat that folds its legs when it lies down. A goat's legs hang from inside its body, so folded
 * they disappear into it, and the goat only sinks by the four units that showed below its coat.
 */
public class PosedGoatModel extends GoatModel<Goat> {

    public PosedGoatModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(Goat entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        LegFold.apply(rightFrontLeg, leftFrontLeg, rightHindLeg, leftHindLeg, LegFold.progress(entity));
    }
}
