package com.babyneeds;

import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.animal.Cow;

/**
 * A cow that can paw the ground: head low, right front hoof swung forward, raked back through the
 * dirt and set down again, while the other three stay planted.
 *
 * Done inside the model for the same reason as {@link PosedPigModel}: {@code setupAnim} runs after
 * the render event and would overwrite anything posed from outside. Only the head's and the legs'
 * {@code xRot} are touched, and vanilla rewrites both every frame, so nothing leaks from one cow to
 * the next and there is no standing pose to put back.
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
        LegFold.apply(rightFrontLeg, leftFrontLeg, rightHindLeg, leftHindLeg, LegFold.progress(entity));

        ClientStageCache.Entry entry = ClientStageCache.peek(entity.getId());
        if (entry == null) return;
        float paw = entry.pawProgress();
        if (paw <= 0.0f) return;

        // ageInTicks carries the partial tick; the game clock is what the server times the dirt by.
        float partialTick = ageInTicks - entity.tickCount;
        double phase = PawStroke.phase(entity.level().getGameTime(), partialTick, entry.pawStart());
        float angle = (float) PawStroke.angle(phase,
                Config.PAW_LIFT.get(), Config.PAW_SCRAPE.get());

        rightFrontLeg.xRot = rightFrontLeg.xRot * (1.0f - paw) + angle * paw;
        // The other three take her weight: whatever walk was left in them settles out.
        leftFrontLeg.xRot *= 1.0f - paw;
        rightHindLeg.xRot *= 1.0f - paw;
        leftHindLeg.xRot *= 1.0f - paw;
        head.xRot += Config.PAW_HEAD_DROP.get().floatValue() * paw;
    }
}
