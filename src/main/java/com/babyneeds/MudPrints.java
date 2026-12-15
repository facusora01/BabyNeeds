package com.babyneeds;

import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Muddy hoofprints a pig leaves on the ground for a few seconds after it climbs out of the mud or
 * out of the water. Purely client-side: each client watches the pigs near it and lays the prints
 * itself, so this costs no packets and no server time, and a print is a single flat quad that
 * fades out and is gone.
 */
@Mod.EventBusSubscriber(modid = BabyNeeds.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class MudPrints {

    /** How long after leaving the mud a pig keeps leaving prints: five seconds. */
    private static final int TRAIL_TICKS = 100;
    /** Below this coating the hooves are too clean to mark the ground. */
    private static final float MIN_MUDDINESS = 0.2f;
    /** Distance a pig walks between two prints, in blocks. */
    private static final double STRIDE = 0.4;
    /** Only pigs this close to the camera leave prints anyone could see. */
    private static final double RANGE = 32.0;

    private static final Map<Pig, Trail> TRAILS = new WeakHashMap<>();

    private MudPrints() {
    }

    private static final class Trail {
        long lastInMud = Long.MIN_VALUE;
        double lastX;
        double lastZ;
        boolean left;
    }

    @SubscribeEvent
    static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null || mc.isPaused()) {
            if (level == null) TRAILS.clear();
            return;
        }
        long now = level.getGameTime();
        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof Pig pig) || pig.distanceToSqr(mc.player) > RANGE * RANGE) continue;
            ClientStageCache.Entry entry = ClientStageCache.peek(pig.getId());
            if (entry == null || entry.muddiness() < MIN_MUDDINESS) {
                TRAILS.remove(pig);
                continue;
            }
            Trail trail = TRAILS.computeIfAbsent(pig, p -> new Trail());
            if (pig.isInWater() || AnimalState.isInMud(pig)) {
                trail.lastInMud = now;
                trail.lastX = pig.getX();
                trail.lastZ = pig.getZ();
                continue;
            }
            if (now - trail.lastInMud > TRAIL_TICKS || !pig.onGround()) continue;

            double dx = pig.getX() - trail.lastX;
            double dz = pig.getZ() - trail.lastZ;
            if (dx * dx + dz * dz < STRIDE * STRIDE) continue;
            trail.lastX = pig.getX();
            trail.lastZ = pig.getZ();
            trail.left = !trail.left;

            // Alternate sides of the body, a hoof's width out from the middle.
            float yaw = pig.getYRot() * Mth.DEG_TO_RAD;
            float size = pig.isBaby() ? 0.5f : 1.0f;
            double side = (trail.left ? 0.15 : -0.15) * size;
            double x = pig.getX() + Math.cos(yaw) * side;
            double z = pig.getZ() + Math.sin(yaw) * side;
            mc.particleEngine.add(new Print(level, x, pig.getY() + 0.02, z, yaw, size));
        }
    }

    /** One hoofprint: a small square of the mud block's texture lying flat on the ground. */
    static final class Print extends TextureSheetParticle {
        /** The print stays a while, then fades over its last three seconds. */
        private static final int LIFETIME = 300;
        private static final int FADE = 60;

        private final float yaw;
        private final float u;
        private final float v;

        Print(ClientLevel level, double x, double y, double z, float yaw, float scale) {
            super(level, x, y, z);
            setSprite(Minecraft.getInstance().getBlockRenderer().getBlockModelShaper()
                    .getParticleIcon(Blocks.MUD.defaultBlockState()));
            this.yaw = yaw;
            this.lifetime = LIFETIME;
            this.gravity = 0.0f;
            this.hasPhysics = false;
            this.xd = this.yd = this.zd = 0.0;
            this.quadSize = 0.09f * Math.max(0.5f, scale);
            this.u = this.random.nextFloat() * 0.75f;
            this.v = this.random.nextFloat() * 0.75f;
            setColor(0.7f, 0.62f, 0.55f);
        }

        @Override
        public void tick() {
            if (this.age++ >= this.lifetime) remove();
            int left = this.lifetime - this.age;
            setAlpha(left < FADE ? Math.max(0.0f, left / (float) FADE) : 1.0f);
        }

        /** Flat on the ground, facing up, turned with the pig; both faces, so culling cannot hide it. */
        @Override
        public void render(VertexConsumer buffer, Camera camera, float partialTick) {
            Vec3 cam = camera.getPosition();
            float x = (float) (this.x - cam.x());
            float y = (float) (this.y - cam.y());
            float z = (float) (this.z - cam.z());
            float c = Mth.cos(this.yaw) * this.quadSize;
            float s = Mth.sin(this.yaw) * this.quadSize;
            float[][] corners = {{-c + s, -s - c}, {-c - s, -s + c}, {c - s, s + c}, {c + s, s - c}};
            float u0 = this.sprite.getU(this.u * 16.0f);
            float u1 = this.sprite.getU((this.u + 0.25f) * 16.0f);
            float v0 = this.sprite.getV(this.v * 16.0f);
            float v1 = this.sprite.getV((this.v + 0.25f) * 16.0f);
            float[][] uv = {{u1, v1}, {u1, v0}, {u0, v0}, {u0, v1}};
            int light = getLightColor(partialTick);
            for (int i = 0; i < 4; i++) vertex(buffer, x + corners[i][0], y, z + corners[i][1], uv[i], light);
            for (int i = 3; i >= 0; i--) vertex(buffer, x + corners[i][0], y, z + corners[i][1], uv[i], light);
        }

        private void vertex(VertexConsumer buffer, float x, float y, float z, float[] uv, int light) {
            buffer.vertex(x, y, z).uv(uv[0], uv[1]).color(this.rCol, this.gCol, this.bCol, this.alpha)
                    .uv2(light).endVertex();
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.TERRAIN_SHEET;
        }
    }
}
