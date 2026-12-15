package com.babyneeds;

import java.util.EnumSet;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.phys.Vec3;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * An animal settling down because it feels like it. Nothing commands this and no player triggers it:
 * a fed, unbothered pig will sit on its haunches for a while, and one standing in a wallow will lie
 * over and start rocking, which is what actually works mud into its hide.
 *
 * Both are the same behaviour with a different pose, because the decision is the same one - stop
 * walking, settle, get up again later - and only the reason and the payoff differ.
 *
 * Like {@link SowNursingGoal} it holds no movement flag. {@link HoldPoseGoal} takes MOVE and JUMP at
 * priority 0 as soon as the pose turns into a resting one, and it would evict anything down here
 * that claimed them - running this goal's stop(), which stands the animal straight back up. So this
 * decides when to settle and for how long, and HoldPoseGoal is what actually keeps the animal put.
 */
public class RestGoal extends Goal {

    /** Comfortably longer than the gap between two ticks of this goal, and no longer. */
    private static final int POSE_REFRESH_TICKS = 40;

    private final Animal animal;
    /** Cow, sheep, goat: lies on its chest instead of sitting, and never wallows. */
    private final boolean beds;
    /** Chicken: its only rest is a dust bath, its equivalent of the pig's wallow. */
    private final boolean dustBathes;
    private Vec3 restingSpot;
    private PigPose chosenPose;
    private int restingTicks;
    private int duration;

    public RestGoal(Animal animal) {
        this.animal = animal;
        Species species = AnimalState.speciesOf(animal);
        this.dustBathes = species == Species.CHICKEN;
        this.beds = !dustBathes && species != null && species.beds();
        setFlags(EnumSet.noneOf(Flag.class));
    }

    @Override
    public boolean canUse() {
        if (AnimalState.pose(animal).isResting()) return false;
        // A horse with someone on its back goes where it is ridden.
        if (animal.isVehicle()) return false;
        if (!animal.onGround() || animal.isInWater() && !inWallow()) return false;
        // Anything more pressing - hunger, a litter waiting to nurse, being chased - wins, because
        // those goals sit at a higher priority and this one simply never gets the chance to run.
        if (animal.getLastHurtByMob() != null || animal.getTarget() != null) return false;
        // Hunger beats comfort, always. Without this a pig standing in its own wallow rolls in it
        // roughly every ten seconds, and while it is settled the pose goal holds the right to move
        // away from every feeding goal there is - so a hungry pig wallows instead of eating, and
        // goes on wallowing until it starves.
        if (isHungry()) return false;

        if (dustBathes) {
            if (!onDustyGround()) return false;
            if (animal.getRandom().nextInt(Config.DUST_BATH_CHANCE.get()) != 0) return false;
            chosenPose = PigPose.BEDDED;
            duration = Config.DUST_BATH_TICKS.get() / 2 + animal.getRandom().nextInt(Config.DUST_BATH_TICKS.get());
            return true;
        }

        if (beds) {
            // A ruminant lies down to chew the cud and stays down a good while: the longest rest
            // of any animal here.
            if (animal.getRandom().nextInt(Config.BED_CHANCE.get()) != 0) return false;
            chosenPose = PigPose.BEDDED;
            duration = Config.BED_TICKS.get() / 2 + animal.getRandom().nextInt(Config.BED_TICKS.get());
            return true;
        }

        if (inWallow() && AnimalState.muddiness(animal) < 1.0
                && animal.getRandom().nextInt(Config.WALLOW_CHANCE.get()) == 0) {
            chosenPose = PigPose.WALLOWING;
            duration = Config.WALLOW_TICKS.get();
            return true;
        }

        if (animal.getRandom().nextInt(Config.SIT_CHANCE.get()) == 0) {
            chosenPose = PigPose.SITTING;
            duration = Config.SIT_TICKS.get() / 2 + animal.getRandom().nextInt(Config.SIT_TICKS.get());
            return true;
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        if (restingTicks >= duration) return false;
        // Up at once if something comes for her or her young.
        if (animal.getLastHurtByMob() != null || animal.getTarget() != null) return false;
        if (animal.isVehicle()) return false;
        // Gets up to eat if it goes hungry mid-wallow.
        if (isHungry()) return false;
        if (chosenPose == PigPose.WALLOWING && !inWallow()) return false;
        if (dustBathes && !onDustyGround()) return false;
        return AnimalState.pose(animal) == chosenPose;
    }

    @Override
    public void start() {
        restingTicks = 0;
        restingSpot = animal.position();
        animal.getNavigation().stop();
        AnimalEvents.setPose(animal, chosenPose);
    }

    @Override
    public void stop() {
        restingTicks = 0;
        if (AnimalState.pose(animal) == chosenPose) {
            AnimalEvents.setPose(animal, PigPose.STANDING);
        }
    }

    @Override
    public void tick() {
        restingTicks++;
        // Refreshed while this goal is what is holding the animal down; when it stops, the pose
        // expires on its own and the animal gets up.
        AnimalState.setPoseTicks(animal, POSE_REFRESH_TICKS);

        if (chosenPose == PigPose.WALLOWING) {
            // Deliberately not pinned to the spot: rolling travels, and the pose goal is what
            // carries it - see HoldPoseGoal. Pinning it here would undo that.
            wallow();
        } else {
            AnimalEvents.holdStill(animal, restingSpot);
            if (dustBathes) {
                dustBath();
            }
        }
    }

    /**
     * Flinging dry dirt up into the feathers, which is what keeps a hen free of mites. Plays the
     * ground's own sound and throws the ground's own particles, so a bath in sand looks like sand.
     */
    private void dustBath() {
        if (!(animal.level() instanceof ServerLevel server)) return;
        BlockPos below = animal.getOnPos();
        BlockState ground = server.getBlockState(below);
        if (restingTicks % 4 == 0) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground),
                    animal.getX(), animal.getY(0.4), animal.getZ(), 5, 0.2, 0.15, 0.2, 0.1);
        }
        if (restingTicks % 12 == 0) {
            SoundType sound = ground.getSoundType(server, below, animal);
            animal.playSound(sound.getStepSound(), 0.5f, 1.2f + animal.getRandom().nextFloat() * 0.3f);
        }
    }

    /** Dry, loose ground: what a hen can work into her feathers. Not in the rain. */
    private boolean onDustyGround() {
        BlockPos below = animal.getOnPos();
        BlockState ground = animal.level().getBlockState(below);
        boolean loose = ground.is(BlockTags.SAND) || ground.is(Blocks.COARSE_DIRT)
                || PastureBlocks.isBareSoil(ground);
        return loose && !animal.level().isRainingAt(animal.blockPosition());
    }

    /** Rocking in the mud: it coats the animal, and it throws mud around while it happens. */
    private void wallow() {
        AnimalState.setMuddiness(animal,
                Math.min(1.0, AnimalState.muddiness(animal) + Config.WALLOW_MUD_PER_TICK.get()));

        if (!(animal.level() instanceof ServerLevel server)) return;
        if (restingTicks % 6 == 0) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()),
                    animal.getX(), animal.getY(0.3), animal.getZ(), 6, 0.35, 0.1, 0.35, 0.02);
        }
        if (restingTicks % 25 == 0) {
            animal.playSound(SoundEvents.MUD_STEP, 0.7f, 0.8f + animal.getRandom().nextFloat() * 0.3f);
        }
    }

    private boolean isHungry() {
        return HungerCalculator.wantsToGraze(AnimalState.nutrition(animal), Config.GRAZE_THRESHOLD.get());
    }

    /** In the mud, and not in water deep enough to have to swim: rolling there drowns it. */
    private boolean inWallow() {
        return AnimalState.isInMud(animal) && !HoldPoseGoal.mustSwim(animal);
    }
}
