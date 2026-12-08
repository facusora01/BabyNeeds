package com.babyneeds;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.animal.chicken.ChickenSoundVariants;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A broody hen. Now and then the egg a grown hen is about to lay is not laid at all: she settles
 * down where she stands and sits on it, and when her time is up a clutch of chicks hatches out from
 * under her, every one of them hers - so they follow her, which a chick out of a thrown egg, with no
 * mother at all, never does.
 *
 * She holds the clutch through anything but trouble: hit her, drop her in water or let her go
 * hungry and she gets up and the clutch is lost. The time left is stored on her, so a clutch survives
 * the chunk unloading.
 *
 * Ticked from the animal tick every {@link AnimalEvents#TICK_STEP} ticks, not as a goal: sitting
 * still is {@link HoldPoseGoal}'s job, and the rest is a timer.
 */
final class Brooding {

    private static final double NEARBY_RADIUS = 16.0;

    private Brooding() {
    }

    static void tick(Chicken hen, GrowthStage stage) {
        int left = AnimalState.broodTicks(hen);
        if (left > 0) {
            sit(hen, left);
        } else if (stage == GrowthStage.ADULT) {
            maybeGoBroody(hen);
        }
    }

    /** Called before vanilla's egg timer runs out, so the egg can become a clutch instead. */
    private static void maybeGoBroody(Chicken hen) {
        if (hen.isChickenJockey() || hen.eggTime > AnimalEvents.TICK_STEP) return;
        if (hen.getLastHurtByMob() != null) return;
        if (!hen.onGround() || hen.isInWater() || AnimalState.pose(hen) != PigPose.STANDING) return;

        int nearby = hen.level().getEntitiesOfClass(Chicken.class,
                hen.getBoundingBox().inflate(NEARBY_RADIUS)).size();
        if (!BroodCalculator.goesBroody(hen.getRandom().nextDouble(), Config.BROOD_CHANCE.get(),
                nearby, Config.BROOD_MAX_NEARBY.get())) {
            return; // vanilla lays the egg as usual
        }

        // The egg she would have laid is the one she sits on; vanilla's next one starts from scratch.
        hen.eggTime = hen.getRandom().nextInt(6000) + 6000;
        start(hen);
    }

    /**
     * Sets her on a clutch. Also how a bred hen has her chicks: a hen lays and sits, and vanilla's
     * chick popping out of thin air the moment two hens are fed seeds is not how it happens.
     */
    static void start(Chicken hen) {
        if (AnimalState.broodTicks(hen) > 0) return;
        AnimalState.setBroodTicks(hen, Config.BROOD_TICKS.get());
        settle(hen);
        hen.playSound(SoundEvents.CHICKEN_SOUNDS.get(ChickenSoundVariants.SoundSet.CLASSIC).adultSounds().ambientSound().value(), 1.0f, 0.6f);
    }

    private static void sit(Chicken hen, int left) {
        if (hen.getLastHurtByMob() != null || hen.isInWater()
                || HungerCalculator.wantsToGraze(AnimalState.nutrition(hen), Config.GRAZE_THRESHOLD.get())) {
            abandon(hen);
            return;
        }

        settle(hen);
        left -= AnimalEvents.TICK_STEP;
        AnimalState.setBroodTicks(hen, Math.max(0, left));
        if (left <= 0) {
            hatch(hen);
            return;
        }
        // The low, contented churr of a sitting hen, now and again.
        if (hen.getRandom().nextInt(8) == 0) {
            hen.playSound(SoundEvents.CHICKEN_SOUNDS.get(ChickenSoundVariants.SoundSet.CLASSIC).adultSounds().ambientSound().value(), 0.6f, 0.5f);
        }
    }

    /** Down on the clutch, and kept there for a little longer than the gap between two ticks. */
    private static void settle(Chicken hen) {
        AnimalState.setPoseTicks(hen, AnimalEvents.TICK_STEP * 2);
        AnimalEvents.setPose(hen, PigPose.BEDDED);
    }

    private static void abandon(Chicken hen) {
        AnimalState.setBroodTicks(hen, 0);
        AnimalEvents.setPose(hen, PigPose.STANDING);
    }

    private static void hatch(Chicken hen) {
        AnimalEvents.setPose(hen, PigPose.STANDING);
        if (!(hen.level() instanceof ServerLevel server)) return;

        int clutch = BroodCalculator.clutchSize(hen.getRandom().nextDouble(),
                Config.CLUTCH_MIN.get(), Config.CLUTCH_MAX.get());
        for (int i = 0; i < clutch; i++) {
            Chicken chick = EntityTypes.CHICKEN.create(server, EntitySpawnReason.BREEDING);
            if (chick == null) continue;
            chick.setBaby(true);
            chick.snapTo(hen.getX(), hen.getY(), hen.getZ(), hen.getRandom().nextFloat() * 360.0f, 0.0f);
            AnimalState.initializeNewborn(chick, hen);
            AnimalState.applyStageToAge(chick, GrowthStage.BABY);
            server.addFreshEntity(chick);
        }

        server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, Items.EGG),
                hen.getX(), hen.getY(0.2), hen.getZ(), 10, 0.2, 0.05, 0.2, 0.05);
        hen.playSound(SoundEvents.TURTLE_EGG_HATCH, 1.0f, 1.4f);
    }
}
