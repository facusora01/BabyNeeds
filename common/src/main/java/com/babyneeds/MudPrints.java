package com.babyneeds;

import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Muddy hoofprints a pig leaves on the ground for a minute after it climbs out of the mud or
 * out of the water. Purely client-side: each client watches the pigs near it and lays the prints
 * itself, so this costs no packets and no server time, and a print is a single flat quad that
 * fades out and is gone.
 */
public final class MudPrints {

    /** Below this coating the hooves are too clean to mark the ground. */
    private static final float MIN_MUDDINESS = 0.2f;
    /** Distance a pig walks between two prints, in blocks. */
    private static final double STRIDE = 0.4;
    /** Only pigs this close to the camera leave prints anyone could see. */
    private static final double RANGE = 32.0;
    /** How far a print floats off its surface, so the two do not flicker. */
    private static final double LIFT = 0.02;

    private static final Map<Pig, Trail> TRAILS = new WeakHashMap<>();

    private MudPrints() {
    }

    private static final class Trail {
        long lastInMud;
        double lastX;
        double lastZ;
        boolean left;

        /** A pig first seen already muddy counts as just out of the mud. */
        Trail(long now) {
            lastInMud = now;
        }
    }

    /** At the end of every client tick. */
    public static void onClientTick() {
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
            Trail trail = TRAILS.computeIfAbsent(pig, p -> new Trail(now));
            if (pig.isInWater() || AnimalState.isInMud(pig)) {
                trail.lastInMud = now;
                trail.lastX = pig.getX();
                trail.lastZ = pig.getZ();
                continue;
            }
            if (!PrintSurface.trailing(now, trail.lastInMud) || !pig.onGround()) continue;

            double dx = pig.getX() - trail.lastX;
            double dz = pig.getZ() - trail.lastZ;
            if (dx * dx + dz * dz < STRIDE * STRIDE) continue;

            // Alternate sides of the body, a hoof's width out from the middle.
            float yaw = pig.getYRot() * Mth.DEG_TO_RAD;
            float size = pig.isBaby() ? 0.5f : 1.0f;
            double side = (trail.left ? -0.15 : 0.15) * size;
            double x = pig.getX() + Math.cos(yaw) * side;
            double z = pig.getZ() + Math.sin(yaw) * side;
            double ground = PrintSurface.height((px, pz) -> groundTop(level, px, pig.getY(), pz),
                    x, pig.getY(), z, yaw, Print.halfSize(size));
            if (Double.isNaN(ground)) continue; // over an edge: the hoof tries again a tick further on
            trail.lastX = pig.getX();
            trail.lastZ = pig.getZ();
            trail.left = !trail.left;
            mc.particleEngine.add(new Print(level, x, ground + LIFT, z, yaw, size));
        }
    }

    /** Top of the highest solid thing at this point no more than a step above {@code y}, or NaN. */
    private static double groundTop(ClientLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int by = Mth.floor(y + PrintSurface.REACH); by >= Mth.floor(y - PrintSurface.REACH); by--) {
            pos.set(Mth.floor(x), by, Mth.floor(z));
            double top = Double.NEGATIVE_INFINITY;
            for (AABB box : level.getBlockState(pos).getCollisionShape(level, pos).toAabbs()) {
                double lx = x - pos.getX();
                double lz = z - pos.getZ();
                if (lx >= box.minX && lx <= box.maxX && lz >= box.minZ && lz <= box.maxZ) top = Math.max(top, box.maxY);
            }
            if (top > Double.NEGATIVE_INFINITY) return by + top;
        }
        return Double.NaN;
    }

    /** One hoofprint: a small square of the mud block's texture lying flat on the ground. */
    static final class Print extends TextureSheetParticle {
        /** The print stays two minutes and fades over its last three seconds. */
        private static final int LIFETIME = 2400;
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
            this.quadSize = halfSize(scale);
            this.u = this.random.nextFloat() * 0.75f;
            this.v = this.random.nextFloat() * 0.75f;
            setColor(0.7f, 0.62f, 0.55f);
        }

        static float halfSize(float scale) {
            return 0.09f * Math.max(0.5f, scale);
        }

        @Override
        public void tick() {
            if (this.age++ >= this.lifetime) remove();
            // Once a second: the block it lay on may be gone.
            double y = this.y - LIFT;
            if (this.age % 20 == 0 && !(Math.abs(groundTop(this.level, this.x, y, this.z) - y) < 0.01)) remove();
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
