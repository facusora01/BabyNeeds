package com.babyneeds;

import net.minecraft.client.model.SheepModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.animal.Sheep;

/** A sheep that folds its legs when it lies down. See {@link LegFold}. */
public class PosedSheepModel extends SheepModel<Sheep> {

    public PosedSheepModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(Sheep entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        LegFold.apply(rightFrontLeg, leftFrontLeg, rightHindLeg, leftHindLeg, LegFold.progress(entity));
    }
}
