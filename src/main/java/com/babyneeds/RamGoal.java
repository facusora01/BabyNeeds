package com.babyneeds;

import java.util.EnumSet;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.cow.CowSoundVariants;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * A mother defending her baby with a charge: she squares up to whoever it is, then runs the whole
 * distance in a straight line and hits whatever is at the end of it.
 *
 * Cows and goats share the shape and nothing else, because a cow is not a goat. A goat backs off to
 * make room, drops her head and throws you clear, with a goat's sounds: her own vanilla move given a
 * reason. A cow does not back off. Too close and she simply does not charge; otherwise she plants
 * herself and lows, and what lands is a short, heavy shove rather than a launch.
 *
 * Whatever the style, she faces the way she is going. Movement here is set directly rather than
 * through the navigator, and nothing else turns the body to match it, so without turning her by hand
 * she charged in whichever direction she happened to be facing - often backwards.
 *
 * Vanilla builds the goat's version out of brain behaviours, which cows do not have, so this is the
 * same shape rebuilt as a goal.
 */
public class RamGoal extends Goal {

    private static final int WIND_UP_TICKS = 14;
    /** Two strokes of the hoof: one is a twitch, two is a warning. */
    private static final int PAWING_WIND_UP_TICKS = PawStroke.PERIOD_TICKS * 2;
    private static final int MAX_CHARGE_TICKS = 30;
    private static final int MAX_BACKING_TICKS = 50;
    /** Below this there is no room to build up speed, so she makes some. */
    private static final double MIN_RANGE = 3.0;
    private static final double MAX_RANGE = 12.0;
    /** How far past the minimum she backs off, so a step forward does not cancel the charge. */
    private static final double BACKING_MARGIN = 2.0;
    private static final double IMPACT_RANGE_SQ = 4.0;

    private enum Phase { BACKING, WINDING, CHARGING }

    /**
     * How a species charges. The multipliers sit on top of the shared {@code motherhood.ram*}
     * config, so one set of knobs tunes both and the goat stays the fiercer of the two.
     */
    private record Style(boolean backsOff, boolean headDown, boolean paws, SoundEvent windUpSound, float windUpPitch,
                         SoundEvent impactSound, float impactPitch, double chance, double knockback,
                         double lift, double damage) {
    }

    private static final Style COW = new Style(false, false, true, SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).ambientSound().value(), 0.55f,
            SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.7f, 1.0, 0.45, 0.15, 1.5);
    private static final Style GOAT = new Style(true, true, false, SoundEvents.GOAT_PREPARE_RAM, 0.8f,
            SoundEvents.GOAT_RAM_IMPACT, 0.9f, 1.5, 1.25, 0.42, 1.25);

    /** The sound of a blow landing: a goat's horns, or a plain thud from anything without them. */
    static SoundEvent impactSound(Animal animal) {
        return styleOf(animal).impactSound;
    }

    private static Style styleOf(Animal animal) {
        return animal instanceof Goat ? GOAT : COW;
    }

    private final Animal animal;
    private final Style style;
    private LivingEntity target;
    private Phase phase;
    private Vec3 chargeDirection;
    private int windUpTicks;
    private int chargeTicks;
    private int backingTicks;
    private int cooldown;

    public RamGoal(Animal animal) {
        this.animal = animal;
        this.style = styleOf(animal);
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (cooldown-- > 0) return false;
        if (AnimalState.pose(animal).isResting()) return false;
        if (!animal.onGround() || animal.isInWater()) return false;

        LivingEntity current = animal.getTarget();
        if (current == null || !current.isAlive()) return false;

        double distanceSq = animal.distanceToSqr(current);
        if (distanceSq > MAX_RANGE * MAX_RANGE) return false;
        // No run-up and no backing off to make one: she shoves instead, through the plain chase.
        if (!style.backsOff && distanceSq < MIN_RANGE * MIN_RANGE) return false;
        if (!animal.getSensing().hasLineOfSight(current)) return false;

        // Rolled once per opportunity rather than once per tick, so the odds mean what they say
        // instead of becoming a certainty within half a second. The further off the target is, the
        // likelier she is to take the run at them - and from close up she has to make the room
        // first, which is a decision worth making less often.
        cooldown = Config.RAM_COOLDOWN_TICKS.get();
        double chance = RamCalculator.chance(Math.sqrt(distanceSq), MIN_RANGE, MAX_RANGE,
                Config.RAM_CHANCE_NEAR.get(), Config.RAM_CHANCE_FAR.get()) * style.chance;
        if (animal.getRandom().nextDouble() >= chance) return false;

        this.target = current;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (target == null || !target.isAlive()) return false;
        if (phase == Phase.BACKING && backingTicks > MAX_BACKING_TICKS) return false;
        if (chargeTicks > MAX_CHARGE_TICKS) return false;
        // Hit a fence or a wall mid-charge: the charge is spent, exactly as a goat's is.
        return !(phase == Phase.CHARGING && chargeTicks > 0 && animal.horizontalCollision);
    }

    private int windUpLength() {
        return style.paws ? PAWING_WIND_UP_TICKS : WIND_UP_TICKS;
    }

    @Override
    public void start() {
        windUpTicks = windUpLength();
        chargeTicks = 0;
        backingTicks = 0;
        chargeDirection = null;

        boolean roomToRun = animal.distanceToSqr(target) >= MIN_RANGE * MIN_RANGE;
        phase = roomToRun ? Phase.WINDING : Phase.BACKING;
        animal.getNavigation().stop();

        if (phase == Phase.WINDING) {
            brace();
        }
    }

    @Override
    public void stop() {
        target = null;
        phase = null;
        chargeDirection = null;
        windUpTicks = 0;
        chargeTicks = 0;
        backingTicks = 0;
        cooldown = Config.RAM_COOLDOWN_TICKS.get();
        AnimalState.setHeadDownTicks(animal, 0);
        AnimalEvents.setPose(animal, PigPose.STANDING);
        animal.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        // Eyes on the target throughout, including while retreating - backing away while staring at
        // someone is the part that reads as a threat rather than as running off.
        animal.getLookControl().setLookAt(target, 30.0f, 30.0f);

        switch (phase) {
            case BACKING -> backOff();
            case WINDING -> windUp();
            case CHARGING -> charge();
        }
    }

    /** Making room for the run-up, walking backwards away from whoever she is squaring up to. */
    private void backOff() {
        backingTicks++;

        if (animal.distanceToSqr(target) >= (MIN_RANGE + BACKING_MARGIN) * (MIN_RANGE + BACKING_MARGIN)) {
            phase = Phase.WINDING;
            windUpTicks = windUpLength();
            animal.getNavigation().stop();
            brace();
            return;
        }

        if (backingTicks % 10 == 1) {
            Vec3 away = animal.position().subtract(target.position());
            if (away.horizontalDistanceSqr() < 1.0E-4) {
                away = animal.getLookAngle().reverse();
            }
            Vec3 spot = animal.position().add(away.normalize().scale(MIN_RANGE + BACKING_MARGIN));
            animal.getNavigation().moveTo(spot.x, spot.y, spot.z, Config.DEFEND_SPEED.get());
        }
    }

    /** Feet planted, facing them: the tell that gives whoever it is a moment to move. */
    private void brace() {
        if (style.headDown) {
            AnimalEvents.setPose(animal, PigPose.HEAD_DOWN);
            AnimalState.setHeadDownTicks(animal, WIND_UP_TICKS + MAX_CHARGE_TICKS);
        } else if (style.paws) {
            AnimalEvents.setPose(animal, PigPose.PAWING);
            // A little past the wind-up, as a safety net: the goal puts her back on her feet itself.
            AnimalState.setHeadDownTicks(animal, PAWING_WIND_UP_TICKS + 10);
        }
        animal.playSound(style.windUpSound, 1.0f, style.windUpPitch);
    }

    private void windUp() {
        windUpTicks--;
        animal.setDeltaMovement(0.0, animal.getDeltaMovement().y, 0.0);
        face(target.position().subtract(animal.position()));
        if (style.paws) {
            paw();
        }
        if (windUpTicks > 0) return;

        if (style.paws) {
            snort();
            // The hoof comes down for the run: a cow does not charge on three legs.
            AnimalEvents.setPose(animal, PigPose.STANDING);
        }

        chargeDirection = target.position().subtract(animal.position());
        chargeDirection = new Vec3(chargeDirection.x, 0.0, chargeDirection.z).normalize();
        phase = Phase.CHARGING;
    }

    /**
     * Dirt and the sound of it on the tick the hoof rakes back, worked out from the same clock the
     * client draws the stroke from, so what is heard is what is seen.
     */
    private void paw() {
        if (AnimalState.pose(animal) != PigPose.PAWING) return;
        if (!(animal.level() instanceof ServerLevel server)) return;
        long ticksIntoPose = server.getGameTime() - AnimalState.poseStart(animal);
        if (!PawStroke.scrapesOn(ticksIntoPose)) return;

        BlockPos below = animal.getOnPos();
        BlockState ground = server.getBlockState(below);
        if (ground.isAir()) return;

        // Under her right front hoof: half a block ahead and a little to her side.
        Vec3 forward = Vec3.directionFromRotation(0.0f, animal.yBodyRot);
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        Vec3 hoof = animal.position().add(forward.scale(0.45)).add(right.scale(0.25));
        // Thrown back and up behind the hoof, the way the drag throws it. A count of zero makes
        // the three offsets the particle's velocity instead of a spread.
        BlockParticleOption dirt = new BlockParticleOption(ParticleTypes.BLOCK, ground);
        for (int i = 0; i < 8; i++) {
            double back = 0.15 + animal.getRandom().nextDouble() * 0.15;
            double side = (animal.getRandom().nextDouble() - 0.5) * 0.1;
            server.sendParticles(dirt, hoof.x, hoof.y + 0.05, hoof.z, 0,
                    -forward.x * back + right.x * side,
                    0.12 + animal.getRandom().nextDouble() * 0.1,
                    -forward.z * back + right.z * side, 1.0);
        }
        SoundType sound = ground.getSoundType(server, below, animal);
        animal.playSound(sound.getHitSound(), sound.getVolume() * 0.8f, sound.getPitch() * 0.8f);
    }

    /** One hard breath out through the nose, the last thing before she goes. */
    private void snort() {
        if (!(animal.level() instanceof ServerLevel server)) return;
        Vec3 forward = Vec3.directionFromRotation(0.0f, animal.yBodyRot);
        Vec3 nose = animal.position().add(forward.scale(0.9)).add(0.0, animal.getEyeHeight() * 0.8, 0.0);
        server.sendParticles(ParticleTypes.POOF, nose.x, nose.y, nose.z, 4, 0.05, 0.05, 0.05, 0.02);
        animal.playSound(SoundEvents.HORSE_BREATHE, 1.0f, 0.6f);
    }

    private void charge() {
        chargeTicks++;
        if (chargeDirection == null) return;

        face(chargeDirection);
        double speed = Config.RAM_SPEED.get();
        animal.setDeltaMovement(chargeDirection.x * speed,
                animal.getDeltaMovement().y,
                chargeDirection.z * speed);

        if (animal.distanceToSqr(target) <= IMPACT_RANGE_SQ) {
            impact();
        }
    }

    private void impact() {
        DamageSource source = animal.damageSources().mobAttack(animal);
        float damage = (float) (Config.RAM_DAMAGE.get() * style.damage);
        target.hurt(source, damage);

        // Knockback is measured from her to the target, so it throws them along the line she ran.
        target.knockback(Config.RAM_KNOCKBACK.get() * style.knockback, -chargeDirection.x, -chargeDirection.z,
                source, damage);
        target.push(0.0, style.lift, 0.0);
        target.syncVelocity = true;

        animal.playSound(style.impactSound, 1.0f, style.impactPitch);
        if (animal.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SWEEP_ATTACK,
                    target.getX(), target.getY(0.6), target.getZ(), 3, 0.2, 0.2, 0.2, 0.0);
        }
        chargeTicks = MAX_CHARGE_TICKS + 1;
    }

    /** Turns her whole body, not just her head, so she runs nose first. */
    private void face(Vec3 direction) {
        if (direction.horizontalDistanceSqr() < 1.0E-6) return;
        float yaw = (float) (Math.toDegrees(Math.atan2(direction.z, direction.x)) - 90.0);
        animal.setYRot(yaw);
        animal.yBodyRot = yaw;
        animal.yHeadRot = yaw;
    }
}
