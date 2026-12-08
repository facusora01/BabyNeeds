package com.babyneeds;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * How a cow, a sheep or a goat lies down: on its chest but tipped onto one flank, the front legs
 * folded under it and the hind legs thrown out to the side it is not lying on. A straight-up fold,
 * with all four legs tucked square under the body, looked like a cat loafing, which is not how a
 * ruminant rests.
 *
 * The pose was laid out by hand in the leg editor in {@code tools/poses}, with the left flank on
 * top. An animal that goes down on the other flank gets the same pose mirrored. The flank is drawn
 * by {@link LyingSide} off the tick the pose began, so the model posing the legs here and the
 * renderer tipping the body ({@link ClientRenderEvents}) agree without sending anything.
 */
final class LegFold {

    private static final float DEG = Mth.DEG_TO_RAD;

    /**
     * Per leg, in the order right front, left front, right hind, left hind: xRot, yRot, zRot in
     * degrees, then how far the pivot moves in x, y and z in model units. Left flank on top.
     */
    private static final float[][] LEFT_ON_TOP = {
            {-75.0f, -84.0f, -1.0f, -1.5f, -0.5f, 1.0f},
            {20.0f, 1.0f, -73.0f, -4.5f, 0.0f, 0.0f},
            {-84.0f, -73.0f, 7.0f, -1.0f, -1.0f, -0.5f},
            {-77.0f, -48.0f, 3.0f, -2.0f, -0.5f, 0.5f},
    };

    /** The head nods down a little and tilts back against the body's tip, to stay level. */
    private static final float HEAD_PITCH = -7.0f;
    private static final float HEAD_ROLL = 10.0f;

    /** How far the body tips onto its flank, in degrees. Applied by the renderer. */
    static final float BODY_ROLL = 11.0f;

    private LegFold() {
    }

    /**
     * Blends the legs and head from whatever the walk left them at into the pose. The models are
     * shared by every animal of the kind, and vanilla never writes a leg's yRot, zRot or pivot or
     * the head's zRot, so they are written every frame, lying or not, or one lying cow would leave
     * the next standing one with its legs out.
     */
    static void apply(Entity entity, ModelPart head, ModelPart rightFront, ModelPart leftFront,
                      ModelPart rightHind, ModelPart leftHind) {
        ClientStageCache.Entry entry = ClientStageCache.peek(entity.getId());
        float bed = entry == null ? 0.0f : entry.bedProgress();
        boolean leftOnTop = entry == null || LyingSide.leftOnTop(entry.poseStart());
        float side = leftOnTop ? 1.0f : -1.0f;

        head.zRot = HEAD_ROLL * DEG * side * bed;
        head.xRot += HEAD_PITCH * DEG * bed;

        // Mirrored, each leg takes the pose of its twin on the other side.
        ModelPart[] legs = leftOnTop
                ? new ModelPart[]{rightFront, leftFront, rightHind, leftHind}
                : new ModelPart[]{leftFront, rightFront, leftHind, rightHind};
        for (int i = 0; i < legs.length; i++) {
            ModelPart leg = legs[i];
            float[] p = LEFT_ON_TOP[i];
            PartPose rest = leg.getInitialPose();
            leg.xRot = Mth.lerp(bed, leg.xRot, p[0] * DEG);
            leg.yRot = p[1] * DEG * side * bed;
            leg.zRot = p[2] * DEG * side * bed;
            leg.x = rest.x() + p[3] * side * bed;
            leg.y = rest.y() + p[4] * bed;
            leg.z = rest.z() + p[5] * bed;
        }
    }
}
