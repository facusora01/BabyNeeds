package com.babyneeds;

import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.animal.Cow;

/**
 * A cow that can paw the ground: head low, right front hoof dragged back through the dirt and
 * carried forward again in the air, while the other three stay planted.
 *
 * Done inside the model for the same reason as {@link PosedPigModel}: {@code setupAnim} runs after
 * the render event and would overwrite anything posed from outside. The head's and the legs'
 * {@code xRot} are rewritten by vanilla every frame, and the pawing leg's pivot by
 * {@link LegFold#apply}, so nothing leaks from one cow to the next.
 *
 * Generic over {@link Cow} so the mooshroom, which is a cow, gets it too.
 */
public class PosedCowModel<T extends Cow> extends CowModel<T> {

    public PosedCowModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        LegFold.apply(entity, head, rightFrontLeg, leftFrontLeg, rightHindLeg, leftHindLeg);

        ClientStageCache.Entry entry = ClientStageCache.peek(entity.getId());
        if (entry == null) return;
        float paw = entry.pawProgress();
        if (paw <= 0.0f) return;

        // ageInTicks carries the partial tick; the game clock is what the server times the dirt by.
        float partialTick = ageInTicks - entity.tickCount;
        double phase = PawStroke.phase(entity.level().getGameTime(), partialTick, entry.pawStart());
        double angle = PawStroke.angle(phase, Config.PAW_DRAG.get());
        double shift = PawStroke.pivotShift(angle, PawStroke.raise(phase, Config.PAW_RAISE.get()));

        rightFrontLeg.xRot = rightFrontLeg.xRot * (1.0f - paw) + (float) angle * paw;
        rightFrontLeg.y += (float) shift * paw;
        // The other three take her weight: whatever walk was left in them settles out.
        leftFrontLeg.xRot *= 1.0f - paw;
        rightHindLeg.xRot *= 1.0f - paw;
        leftHindLeg.xRot *= 1.0f - paw;
        head.xRot += Config.PAW_HEAD_DROP.get().floatValue() * paw;
    }
}
