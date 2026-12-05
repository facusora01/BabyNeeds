package com.babyneeds;

import net.minecraft.client.model.SheepFurModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.animal.Sheep;

/** The wool on a sheep's legs, folded with them. See {@link LegFold}. */
public class PosedSheepFurModel extends SheepFurModel<Sheep> {

    public PosedSheepFurModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(Sheep entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        LegFold.apply(rightFrontLeg, leftFrontLeg, rightHindLeg, leftHindLeg, LegFold.progress(entity));
    }
}
