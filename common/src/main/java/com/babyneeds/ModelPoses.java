package com.babyneeds;

import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * The poses that need the model itself: the cow pawing, the pig sitting and lying, and the legs a
 * cow, a sheep or a goat folds when it lies down. Called by the model mixins at the end of
 * {@code setupAnim}, once vanilla has animated the parts, so nothing here is overwritten.
 *
 * Since 1.21.2 every model resets its parts to their initial pose at the start of
 * {@code setupAnim}, so a pose never leaks into the next animal and nothing has to be put back.
 */
public final class ModelPoses {

    private ModelPoses() {
    }

    /** Cows (the mooshroom too) and pigs. Every other quadruped is left alone. */
    public static void quadruped(Object model, LivingEntityRenderState state, ModelPart head, ModelPart body,
                                 ModelPart rightFront, ModelPart leftFront,
                                 ModelPart rightHind, ModelPart leftHind) {
        if (!(model instanceof CowModel) && !(model instanceof PigModel)) return;
        Entity entity = PosedState.entityOf(state);
        if (entity == null) return;

        if (model instanceof CowModel) {
            LegFold.apply(entity, head, rightFront, leftFront, rightHind, leftHind);
            paw(entity, state, head, rightFront, leftFront, rightHind, leftHind);
        } else {
            pig(entity, head, body, rightFront, leftFront, rightHind, leftHind);
        }
    }

    /** Sheep, their wool and goats: the legs fold as they lie down. */
    public static void fold(LivingEntityRenderState state, ModelPart head, ModelPart rightFront,
                            ModelPart leftFront, ModelPart rightHind, ModelPart leftHind) {
        Entity entity = PosedState.entityOf(state);
        if (entity == null) return;
        LegFold.apply(entity, head, rightFront, leftFront, rightHind, leftHind);
    }

    /**
     * A horse, donkey or mule lying down: forelegs folded back under the chest, hind legs forward
     * under the belly, each half its length. A foal's legs are a stretched box twice as long, so they
     * fold to a quarter. The armour layer draws with the same model class, so it folds too.
     */
    public static void equine(LivingEntityRenderState state, ModelPart rightFront, ModelPart leftFront,
                              ModelPart rightHind, ModelPart leftHind) {
        Entity entity = PosedState.entityOf(state);
        if (entity == null) return;
        float bed = LegFold.bed(entity);
        if (bed <= 0.0f) return;
        // A foal has its own model now, legs drawn at their true length: they fold like an adult's.
        LegFold.tuck(rightFront, bed, 90.0f, 1.1f, 0.0f, 0.5f);
        LegFold.tuck(leftFront, bed, 90.0f, 1.1f, 0.0f, 0.5f);
        LegFold.tuck(rightHind, bed, -90.0f, 0.0f, 0.0f, 0.5f);
        LegFold.tuck(leftHind, bed, -90.0f, 0.0f, 0.0f, 0.5f);
    }

    /**
     * A llama kneels the way a camelid does: forelegs back, hind legs forward, all flat under the
     * body and out of sight from the side. A young llama has its own model, its legs half a unit
     * shorter for their pivot, so they sit a little lower to clear its belly. The carpet layer folds
     * with it.
     */
    public static void llama(LivingEntityRenderState state, ModelPart rightFront, ModelPart leftFront,
                             ModelPart rightHind, ModelPart leftHind) {
        Entity entity = PosedState.entityOf(state);
        if (entity == null) return;
        float bed = LegFold.bed(entity);
        if (bed <= 0.0f) return;
        float dy = state.isBaby ? 2.0f : 1.5f;
        LegFold.tuck(rightFront, bed, 90.0f, dy, -1.0f, 0.5f);
        LegFold.tuck(leftFront, bed, 90.0f, dy, -1.0f, 0.5f);
        LegFold.tuck(rightHind, bed, -90.0f, dy, 2.0f, 0.5f);
        LegFold.tuck(leftHind, bed, -90.0f, dy, 2.0f, 0.5f);
    }

    /**
     * A sitting hen's legs fold flat beneath her, toes forward, a tenth of a pixel below the belly
     * and half a pixel back from her breast: hidden from the front and the sides, seen only from
     * below. Any lower, or flush with the breast, and the toes showed under her from the front.
     */
    public static void chicken(LivingEntityRenderState state, ModelPart rightLeg, ModelPart leftLeg) {
        Entity entity = PosedState.entityOf(state);
        if (entity == null) return;
        float bed = LegFold.bed(entity);
        if (bed <= 0.0f) return;
        LegFold.tuck(rightLeg, bed, -90.0f, 0.1f, 0.5f, 1.0f);
        LegFold.tuck(leftLeg, bed, -90.0f, 0.1f, 0.5f, 1.0f);
    }

    /**
     * Head low, right front hoof dragged back through the dirt and carried forward again in the
     * air, while the other three stay planted.
     */
    private static void paw(Entity entity, LivingEntityRenderState state, ModelPart head,
                            ModelPart rightFront, ModelPart leftFront,
                            ModelPart rightHind, ModelPart leftHind) {
        ClientStageCache.Entry entry = ClientStageCache.peek(entity.getId());
        if (entry == null) return;
        float paw = entry.pawProgress();
        if (paw <= 0.0f) return;

        // ageInTicks carries the partial tick; the game clock is what the server times the dirt by.
        float partialTick = state.ageInTicks - entity.tickCount;
        double phase = PawStroke.phase(entity.level().getGameTime(), partialTick, entry.pawStart());
        double angle = PawStroke.angle(phase, Config.PAW_DRAG.get());
        double shift = PawStroke.pivotShift(angle, PawStroke.raise(phase, Config.PAW_RAISE.get()));

        rightFront.xRot = rightFront.xRot * (1.0f - paw) + (float) angle * paw;
        // The pivot is put back by the model's own resetPose at the start of every setupAnim.
        rightFront.y += (float) shift * paw;
        // The other three take her weight: whatever walk was left in them settles out.
        leftFront.xRot *= 1.0f - paw;
        rightHind.xRot *= 1.0f - paw;
        leftHind.xRot *= 1.0f - paw;
        head.xRot += Config.PAW_HEAD_DROP.get().floatValue() * paw;
    }

    private static void pig(Entity entity, ModelPart head, ModelPart body, ModelPart rightFront,
                            ModelPart leftFront, ModelPart rightHind, ModelPart leftHind) {
        ClientStageCache.Entry entry = ClientStageCache.peek(entity.getId());
        if (entry == null) return;

        // Lying and sitting are different shapes, not two amounts of the same one, so whichever the
        // animal is doing wins outright rather than the two being mixed.
        float side = entry.sideProgress();
        if (side > 0.0f) {
            pigLying(side, LyingSide.leftOnTop(entry.poseStart()), rightFront, leftFront, rightHind, leftHind);
            return;
        }
        float sit = entry.sitProgress();
        if (sit > 0.0f) {
            pigSitting(sit, head, body, rightFront, leftFront, rightHind, leftHind);
        }
    }

    private static void pigLying(float side, boolean leftOnTop, ModelPart rightFront, ModelPart leftFront,
                                 ModelPart rightHind, ModelPart leftHind) {
        // Front and hind are posed apart on purpose. An animal down on its flank reaches the front
        // pair out ahead of the chest and trails the hind pair behind the rump.
        float frontFold = Config.LIE_FRONT_FOLD.get().floatValue() * side;
        float hindFold = Config.LIE_HIND_FOLD.get().floatValue() * side;
        float splay = Config.LIE_LEG_SPLAY.get().floatValue() * side;
        float frontZRot = rightFront.getInitialPose().zRot();
        float hindZRot = rightHind.getInitialPose().zRot();

        rightFront.xRot = frontFold;
        leftFront.xRot = frontFold;
        rightHind.xRot = hindFold;
        leftHind.xRot = hindFold;

        // Mirrored, so they open away from each other rather than leaning together.
        rightFront.zRot = frontZRot + splay;
        leftFront.zRot = frontZRot - splay;
        rightHind.zRot = hindZRot + splay;
        leftHind.zRot = hindZRot - splay;

        // The legs on top hang across the body, the left pair one way and the right the mirror.
        float droop = Config.LIE_TOP_LEG_DROOP.get().floatValue() * side;
        if (leftOnTop) {
            leftFront.zRot += droop;
            leftHind.zRot += droop;
        } else {
            rightFront.zRot -= droop;
            rightHind.zRot -= droop;
        }
    }

    private static void pigSitting(float sit, ModelPart head, ModelPart body, ModelPart rightFront,
                                   ModelPart leftFront, ModelPart rightHind, ModelPart leftHind) {
        PartPose bodyRest = body.getInitialPose();
        PartPose headRest = head.getInitialPose();
        PartPose frontRest = rightFront.getInitialPose();
        PartPose hindRest = rightHind.getInitialPose();

        float tilt = Config.SIT_TILT.get().floatValue() * sit;
        float sin = Mth.sin(tilt);
        float cos = Mth.cos(tilt);

        // The trunk tips back about a point on the chest, not about its own pivot: the anchor,
        // relative to that pivot (forwards is negative z, downwards positive y), stays where it was.
        float anchorZ = -Config.SIT_ANCHOR_FORWARD.get().floatValue();
        float anchorY = Config.SIT_ANCHOR_BELOW.get().floatValue();
        float carriedY = anchorY * cos - anchorZ * sin;
        float carriedZ = anchorY * sin + anchorZ * cos;

        body.xRot = bodyRest.xRot() + tilt;
        body.y = bodyRest.y() + (anchorY - carriedY);
        body.z = bodyRest.z() + (anchorZ - carriedZ);

        // The head is a sibling of the body, so it keeps looking wherever the pig is looking; the
        // pitch is added to that rather than replacing it.
        head.y = headRest.y() + Config.SIT_HEAD_DROP.get().floatValue() * sit;
        head.z = headRest.z() + Config.SIT_HEAD_SHIFT.get().floatValue() * sit;
        head.xRot += Config.SIT_HEAD_PITCH.get().floatValue() * sit;

        // Hind legs fold forward and lie along the ground; the pivot drops so the trotters stay on
        // the floor instead of hanging in the air.
        float fold = Config.SIT_HIND_FOLD.get().floatValue() * sit;
        rightHind.xRot = fold;
        leftHind.xRot = fold;
        rightHind.y = hindRest.y() + Config.SIT_HIND_DROP.get().floatValue() * sit;
        leftHind.y = rightHind.y;
        rightHind.z = hindRest.z() + Config.SIT_HIND_SHIFT.get().floatValue() * sit;
        leftHind.z = rightHind.z;

        // The front pair defaults to what vanilla put there, but a pig sitting right back on its
        // rump leans them.
        float frontFold = Config.SIT_FRONT_FOLD.get().floatValue() * sit;
        if (frontFold != 0.0f) {
            rightFront.xRot = frontFold;
            leftFront.xRot = frontFold;
        }
        rightFront.y = frontRest.y() + Config.SIT_FRONT_DROP.get().floatValue() * sit;
        leftFront.y = rightFront.y;
        rightFront.z = frontRest.z() + Config.SIT_FRONT_SHIFT.get().floatValue() * sit;
        leftFront.z = rightFront.z;
    }
}
