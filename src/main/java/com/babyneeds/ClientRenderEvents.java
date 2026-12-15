package com.babyneeds;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityTypes;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Draws the body poses and lowers the head. The size of each growth stage is not here: it is the
 * scale attribute ({@link AnimalState#applyStageScale}), which vanilla applies itself.
 *
 * The poses are built out of transforms rather than model changes, because vanilla has no sitting or
 * lying pose for a farm animal. Two rules keep that from looking like a glitch: everything is eased
 * over about a second rather than switched, and <em>eating never rotates the body</em> - lowering the
 * head is done by driving the animal's own head pitch, which is the difference between an animal
 * grazing and an animal falling over. This is presentation only.
 */
@Mod.EventBusSubscriber(modid = BabyNeeds.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientRenderEvents {

    /** How far a rolling pig settles into the mud, in blocks: enough to read as in it, no more. */
    private static final double MUD_SETTLE = 1.0 / 16.0;

    /** Nose to the ground. Vanilla clamps a mob's own look to 40 degrees, which is not enough. */
    private static final float HEAD_DOWN_ANGLE = 62.0f;

    /** A lying cow tips onto its flank about an axis this high off the ground, in blocks. */
    private static final double BEDDED_ROLL_HEIGHT = 6.0 / 16.0;

    @SubscribeEvent
    static void onRenderPre(RenderLivingEvent.Pre<?, ?, ?> event) {
        LivingEntityRenderState state = event.getState();
        if (!(PosedState.entityOf(state) instanceof LivingEntity entity)) return;
        ClientStageCache.Entry entry = ClientStageCache.get(entity.getId());
        if (entry == null) return;

        applyHeadPitch(entity, state, entry);

        PoseStack pose = event.getPoseStack();
        pose.pushPose();

        // ageInTicks is the tick count plus the partial tick.
        applyBodyPose(pose, entity, state, entry, state.ageInTicks - entity.tickCount);
    }

    @SubscribeEvent
    static void onRenderPost(RenderLivingEvent.Post<?, ?, ?> event) {
        if (!(PosedState.entityOf(event.getState()) instanceof LivingEntity entity)) return;
        if (ClientStageCache.peek(entity.getId()) == null) return;
        event.getPoseStack().popPose();
    }

    /**
     * Lowers the head, and only the head. The renderer reads the entity's pitch a few lines after
     * this event fires and hands it to the model as the head rotation, so writing it here bends the
     * neck through vanilla's own rig - no model surgery, no body rotation, and it eases in and out
     * because the value it is driven by does.
     *
     * Sheep are left alone: they have a real eating animation in vanilla, and the goal fires it.
     */
    private static void applyHeadPitch(LivingEntity entity, LivingEntityRenderState state,
                                       ClientStageCache.Entry entry) {
        if (entity instanceof Sheep) return;

        float headDown = entry.headDownProgress();
        if (headDown <= 0.0f && entry.pose() != PigPose.HEAD_DOWN) return;

        // Into the snapshot the model reads, already eased: headDown carries the easing.
        state.xRot = HEAD_DOWN_ANGLE * headDown;
    }

    /**
     * Down on its chest: the whole animal sinks so its folded legs rest on the ground, and a cow,
     * a sheep or a goat tips onto one flank. Done to the
     * whole render rather than in the model so the sheep's wool and the mooshroom's mushrooms, which
     * are drawn by their own layers, go down with the body. The cow, the sheep and the goat fold
     * their legs in their models ({@link LegFold}), and so do the horse, the llama and the hen
     * ({@link LegFold#tuck}).
     */
    private static void applyBedded(PoseStack pose, LivingEntity entity, LivingEntityRenderState state,
                                    ClientStageCache.Entry entry) {
        float bed = entry.bedProgress();
        if (bed <= 0.0f) return;
        Species species = AnimalState.speciesOf(entity);
        if (species == null) return;
        // The stage shrinks the animal through the scale attribute, which vanilla applies after this
        // event: the depth is measured on the body as drawn, so it takes that scale here.
        float stageScale = entity.getScale();
        double size = (entity.isBaby() ? 0.5 : 1.0) * stageScale;
        pose.translate(0.0, -species.beddedDepth(entity.isBaby()) * stageScale * bed, 0.0);
        if (species != Species.COW && species != Species.SHEEP && species != Species.GOAT) return;

        // Tipped onto the flank LegFold threw the hind legs away from, about an axis running the
        // length of the body a little off the ground. Same forward-axis roll as a lying pig.
        float roll = LyingSide.roll(LegFold.BODY_ROLL * bed, entry.poseStart());
        double radians = Math.toRadians(state.bodyRot);
        Quaternionf rotation = new Quaternionf().rotateAxis((float) Math.toRadians(roll),
                -(float) Math.sin(radians), 0.0f, (float) Math.cos(radians));
        double axisHeight = BEDDED_ROLL_HEIGHT * size;
        pose.translate(0.0, axisHeight, 0.0);
        pose.mulPose(new Matrix4f().rotation(rotation));
        pose.translate(0.0, -axisHeight, 0.0);
    }

    /**
     * Rolls and tips the body according to how far into its pose the animal is.
     *
     * The roll has to happen about the axis the animal is facing along, not about a fixed world
     * axis: this event fires before vanilla applies the body rotation, so a plain Z-axis roll tips
     * every pig the same way in world space and any pig not facing due north or south ends up lying
     * diagonally.
     */
    private static void applyBodyPose(PoseStack pose, LivingEntity entity, LivingEntityRenderState state,
                                      ClientStageCache.Entry entry, float partialTick) {
        // Sitting is not here: it is posed part by part inside SittingPigModel, because tipping a
        // whole model back is what buried the hind legs and pointed the head at the sky. Only the
        // poses that really are a whole-body roll - lying and wallowing - are transforms.
        applyBedded(pose, entity, state, entry);

        float side = entry.sideProgress();
        if (side <= 0.0f) return;

        double radians = Math.toRadians(state.bodyRot);
        float forwardX = -(float) Math.sin(radians);
        float forwardZ = (float) Math.cos(radians);

        if (side <= 0.0f) return;

        boolean rolling = entry.pose() == PigPose.WALLOWING;
        float roll;
        float axisHeight;

        if (rolling) {
            // Worked out from the game time the roll began rather than from a local stopwatch, so
            // every client shows the same pig on the same side at the same moment.
            double phase = WallowRoll.phase(entity.level().getGameTime(), partialTick,
                    entry.poseStart(), Config.WALLOW_ROLL_SPEED.get());
            double angle = WallowRoll.angle(phase) * side;
            roll = (float) Math.toDegrees(angle);

            // It turns on the spot about the middle of its body, and the axis rides up and down so
            // the face that is down - flank, back, other flank - always rests on the mud. The body
            // box comes from the pig models: the baby model (26.1+) is a different shape.
            float scale = state.scale;
            float halfWidth = (state.isBaby ? 3.5f : 5.0f) / 16.0f;
            float up = (state.isBaby ? 3.0f : 4.0f) / 16.0f;
            float down = (state.isBaby ? 5.0f : 10.0f) / 16.0f;
            float corner = 0.75f * Math.min(halfWidth, up);
            double lift = WallowRoll.axisHeight(angle, halfWidth, up, down, corner) - down;
            // Mud is drawn as a full block but stood on at 14/16, so a pig in it already sits below
            // the surface you see. Rolled against that surface instead, then settled a touch into it.
            // In world blocks, not scaled with the pig, and eased in with the pose so it does not pop.
            double surface = -MUD_SETTLE;
            BlockPos feet = entity.blockPosition();
            if (MuddyWater.isMud(entity.level().getBlockState(feet))) {
                surface += feet.getY() + 1.0 - entity.getY();
            }
            axisHeight = down * scale;
            // Like a rolling pin, the body travels towards the side it turns onto, by its radius
            // per radian, so it rolls over the mud instead of spinning in place. Only the picture
            // moves: it is the same function as the turn, so the two can never drift apart, which
            // is what made a pig moved on the server look dragged across the ground.
            double radius = (halfWidth + (up + down) / 2.0) / 2.0;
            double travel = WallowRoll.travel(angle, radius) * scale;
            pose.translate(-forwardZ * travel, lift * scale + surface * side,
                    forwardX * travel);
        } else {
            // Lying down is not rolling: a sow settling onto her flank really does pivot about the
            // ground she is lying on, and the lift is what keeps her flank from sinking through it.
            // Signed per animal, off the same tick the model reads, so the body goes down on the
            // flank whose legs are being posed. Every pig lying the same way looked mechanical.
            roll = LyingSide.roll(Config.LIE_ANGLE.get().floatValue() * side, entry.poseStart());
            axisHeight = 0.0f;
            pose.translate(0.0, Config.LIE_LIFT.get().floatValue() * side * side, 0.0);
        }

        Quaternionf rotation = new Quaternionf()
                .rotateAxis((float) Math.toRadians(roll), forwardX, 0.0f, forwardZ);

        if (axisHeight == 0.0f) {
            pose.mulPose(new Matrix4f().rotation(rotation));
            return;
        }
        pose.translate(0.0, axisHeight, 0.0);
        pose.mulPose(new Matrix4f().rotation(rotation));
        pose.translate(0.0, -axisHeight, 0.0);
    }

    /**
     * Bolts the mud coating onto the pig renderer rather than replacing it. Since 1.21.10 this event
     * is fired on the game bus, not the mod bus.
     */
    @SubscribeEvent
    static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        PigRenderer renderer = event.getEntityRenderer(EntityTypes.PIG);
        if (renderer == null) return;
        renderer.addLayer(new MudLayer<>(renderer));
    }
}
