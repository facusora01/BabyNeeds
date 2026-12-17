package com.babyneeds;

import java.util.List;
import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What happens between a baby and an adult that is not its mother.
 *
 * Vanilla already has orphans trailing after any adult of their species, which looks like a calf
 * looking for a mother because that is exactly what it is. Two things come out of that here: an
 * adult may take the orphan on - and comes into milk for it, having never given birth - or may
 * refuse, and a refusal from a large animal is a headbutt, not a shrug.
 *
 * And a mother whose baby is attacked goes after whoever did it. She is a cow, so she is not much
 * of a threat, but she is not going to stand and watch either.
 */
@Mod.EventBusSubscriber(modid = BabyNeeds.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Motherhood {

    /** How close an orphan has to get before an adult decides about it. */
    private static final double ADOPTION_RANGE = 4.0;
    /** How far a freshly spawned polar bear cub can be from its pack's she-bear. */
    private static final double CUB_MOTHER_RANGE = 16.0;

    private Motherhood() {
    }

    // ------------------------------------------------------------------ adoption

    /**
     * An orphan close to a grown animal of its own kind, asking to be taken on. Called on the mod's
     * once-a-second budget, and only for babies that have no living mother left.
     */
    static void tickOrphan(Animal baby) {
        if (!Config.ALLOW_ADOPTION.get()) return;
        if (AnimalState.speciesOf(baby) == Species.CHICKEN) {
            takeUnderWing(baby);
            return;
        }
        // Adoption exists so an orphan can find a new source of milk. A chick needs no such
        // thing - it feeds itself - so a species without an udder never goes looking for a mother.
        if (!GrowthCalculator.acceptsMilk(AnimalState.stage(baby), AnimalState.speciesOf(baby))) return;
        if (AnimalState.findMother(baby) != null) return;

        // Polar bears never breed in vanilla: a cub only ever comes with the world, next to the
        // she-bear it spawned with, and nothing records her. It is hers, not a stranger's to refuse.
        if (AnimalState.speciesOf(baby) == Species.POLAR_BEAR && AnimalState.mother(baby) == null) {
            Animal she = findFoster(baby, CUB_MOTHER_RANGE);
            if (she != null) adopt(baby, she);
            return;
        }

        int cooldown = AnimalState.adoptionCooldown(baby) - AnimalEvents.TICK_STEP;
        AnimalState.setAdoptionCooldown(baby, cooldown);
        if (cooldown > 0) return;

        // The wait is over, so the last refusal is spent with it. Without this the adult that said
        // no was struck off the list permanently, and since a lone baby usually has exactly one
        // grown animal near it, one unlucky roll meant it could never be adopted by anyone and
        // starved next to a cow that was standing right there.
        AnimalState.clearRejectedBy(baby);

        Animal candidate = findFoster(baby);
        if (candidate == null) return;

        // One roll per wait, not per second: whichever way it goes, the answer stands until the
        // retry timer runs out, and then the baby is free to try the same adult again.
        AnimalState.setAdoptionCooldown(baby, Config.ADOPTION_RETRY_TICKS.get());
        AnimalState.setRejectedBy(baby, candidate.getUUID());

        if (baby.getRandom().nextDouble() < Config.ADOPTION_CHANCE.get()) {
            adopt(baby, candidate);
        } else {
            reject(baby, candidate);
        }
    }

    /**
     * A chick with no hen - out of a thrown egg, or one whose hen died - is taken in by the nearest
     * grown hen, every time. There is no milk at stake, so nothing for her to refuse: it only gives
     * the chick someone to follow. Bigger chicks than weanlings are left to themselves.
     */
    private static void takeUnderWing(Animal chick) {
        GrowthStage stage = AnimalState.stage(chick);
        if (stage != GrowthStage.BABY && stage != GrowthStage.WEANLING) return;
        if (AnimalState.findMother(chick) != null) return;
        Animal hen = findFoster(chick);
        if (hen != null) {
            AnimalState.setMother(chick, hen.getUUID());
        }
    }

    /** The nearest grown animal of the same species that has not already turned this baby away. */
    private static Animal findFoster(Animal baby) {
        return findFoster(baby, ADOPTION_RANGE);
    }

    private static Animal findFoster(Animal baby, double range) {
        Species species = AnimalState.speciesOf(baby);
        UUID rejectedBy = AnimalState.rejectedBy(baby);

        List<Animal> nearby = baby.level().getEntitiesOfClass(Animal.class,
                baby.getBoundingBox().inflate(range),
                other -> other != baby
                        && AnimalState.speciesOf(other) == species
                        && AnimalState.stage(other) == GrowthStage.ADULT
                        && !other.getUUID().equals(rejectedBy));

        Animal best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Animal candidate : nearby) {
            double distance = baby.distanceToSqr(candidate);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    /** She takes it on, and comes into milk for it despite never having given birth. */
    private static void adopt(Animal baby, Animal foster) {
        AnimalState.setMother(baby, foster.getUUID());
        AnimalState.clearRejectedBy(baby);
        AnimalState.refreshLactation(foster);
        AnimalState.setDependents(foster, AnimalState.dependents(foster) + 1);
        AnimalState.setMilk(foster, Math.max(AnimalState.milk(foster), Config.SUCKLE_AMOUNT.get()));

        ModMessages.syncToTracking(foster);
        foster.playAmbientSound();

        if (baby.level() instanceof ServerLevel server) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART,
                    baby.getX(), baby.getY(1.0), baby.getZ(), 5, 0.3, 0.3, 0.3, 0.0);
        }
    }

    /**
     * She will not have it. A refusal from an animal that size is a headbutt: head down, snapped back
     * up, and the calf goes flying. It does not kill - it teaches.
     */
    private static void reject(Animal baby, Animal foster) {
        AnimalEvents.setPose(foster, PigPose.HEAD_DOWN);
        AnimalState.setHeadDownTicks(foster, Config.HEADBUTT_DIP_TICKS.get());
        foster.getLookControl().setLookAt(baby, 30.0f, 30.0f);

        baby.hurt(baby.damageSources().mobAttack(foster), Config.REJECTION_DAMAGE.get().floatValue());

        Vec3 away = baby.position().subtract(foster.position());
        if (away.lengthSqr() < 1.0E-4) {
            away = foster.getLookAngle();
        }
        away = away.normalize().scale(Config.REJECTION_KNOCKBACK.get());
        baby.push(away.x, 0.35, away.z);
        baby.syncVelocity = true;

        foster.playSound(RamGoal.impactSound(foster), 0.9f, 1.2f);
    }

    /**
     * Makes a landed blow visible. A cow has no attack animation of any kind, so a successful hit
     * shows up as nothing but the damage - and against a creative-mode player, who takes none, as
     * nothing at all. That is indistinguishable from a broken mod, so the blow gets a sound and a
     * puff of its own.
     */
    @SubscribeEvent
    static void onDefenderAttacks(LivingAttackEvent event) {
        if (!Config.MOTHERS_DEFEND_BABIES.get()) return;
        if (!(event.getSource().getEntity() instanceof Animal attacker)) return;
        if (!AnimalState.isSupported(attacker) || AnimalState.defendTicks(attacker) <= 0) return;

        attacker.playSound(RamGoal.impactSound(attacker), 0.7f, 1.3f);
        if (attacker.level() instanceof ServerLevel server) {
            LivingEntity victim = event.getEntity();
            server.sendParticles(ParticleTypes.CRIT,
                    victim.getX(), victim.getY(0.7), victim.getZ(), 6, 0.25, 0.25, 0.25, 0.05);
        }
    }

    // ------------------------------------------------------------------ defence

    /**
     * Hurt a baby in front of its mother and she comes for you. She is a farm animal, so this is a
     * shove and a headbutt rather than a real threat, but standing there watching would be worse.
     */
    @SubscribeEvent
    static void onLivingHurt(LivingHurtEvent event) {
        if (!Config.MOTHERS_DEFEND_BABIES.get()) return;
        if (Config.UNINSTALL_MODE.get()) return;

        // Hitting a mother who is already after you does not calm her down: it keeps her angry.
        if (event.getEntity() instanceof Animal hurt && AnimalState.isSupported(hurt)
                && AnimalState.defendTicks(hurt) > 0
                && hurt.getTarget() != null && hurt.getTarget() == attackerOf(event.getSource())) {
            AnimalState.setDefendTicks(hurt, Config.DEFEND_TICKS.get());
            return;
        }

        if (!(event.getEntity() instanceof Animal baby) || !AnimalState.isSupported(baby)) return;
        if (!AnimalState.isInitialized(baby)) return;
        if (AnimalState.stage(baby) == GrowthStage.ADULT) return;

        LivingEntity attacker = attackerOf(event.getSource());
        if (attacker == null || attacker == baby) return;

        Animal mother = AnimalState.findMother(baby);
        if (mother == null || mother == attacker) return;
        Species species = AnimalState.speciesOf(mother);
        if (species == null || !species.defends()) return;
        // A tame wolf does not go for her own master, whatever he did: vanilla never lets a pet
        // turn on its owner, and this is not the place to start.
        if (mother instanceof TamableAnimal pet && pet.isOwnedBy(attacker)) return;
        // A creeper blast that catches the calf as well is nobody's fault in particular.
        if (mother.distanceToSqr(baby) > Config.DEFEND_RADIUS.get() * Config.DEFEND_RADIUS.get()) return;

        mother.setTarget(attacker);
        AnimalState.setDefendTicks(mother, Config.DEFEND_TICKS.get());
        // Her own alarm call, whatever she is: a cow bellows, a sheep bleats, a goat sounds like a goat.
        mother.playAmbientSound();
        // A mare rears up and screams before she goes for you - vanilla's own angry horse.
        if (mother instanceof AbstractHorse mare && !mare.isVehicle()) {
            mare.makeMad();
        }
    }

    private static final double HERD_ALARM_RADIUS = 10.0;

    /**
     * Hit one of a herd and the herd runs, not just the one that was hit - and none of them come
     * back for the food in your hand for a while. Vanilla only ever panics the victim, and five
     * seconds later it is following the wheat again.
     *
     * Grazers, the pig, the hen and the camel only: a wolf or a llama answers a blow by turning on
     * you, which a witness should not start doing. The mother of the one that was hit is left to her
     * own defence goals - she is defending, so her panic is switched off anyway. The goat and the
     * camel think with a vanilla brain instead of goals, so for them the same fear is written into
     * its memories ({@link #panicBrain}, {@link #keepBrainWary}).
     */
    @SubscribeEvent
    static void onHerdAlarm(LivingHurtEvent event) {
        if (Config.UNINSTALL_MODE.get() || Config.FEAR_TICKS.get() <= 0) return;
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        if (!(event.getEntity() instanceof Animal victim) || !AnimalState.isSupported(victim)) return;
        if (victim.level().isClientSide()) return;

        int fear = Config.FEAR_TICKS.get();
        AnimalState.frighten(victim, fear);
        Species species = AnimalState.speciesOf(victim);
        if (!fleesAsHerd(species)) return;

        for (Animal other : victim.level().getEntitiesOfClass(Animal.class,
                victim.getBoundingBox().inflate(HERD_ALARM_RADIUS),
                a -> a != victim && AnimalState.speciesOf(a) == species)) {
            AnimalState.frighten(other, fear);
            if (AnimalState.defendTicks(other) > 0) continue;
            if (species.defends() && AnimalState.findMother(victim) == other) continue;
            if (other instanceof TamableAnimal pet && pet.isTame()) continue;
            // What vanilla's panic goal reacts to: as if the blow had landed on it.
            other.setLastHurtByMob(player);
            panicBrain(other, event.getSource());
        }
    }

    /**
     * A witness run by a vanilla brain (the goat, the camel) bolts the way it would had the blow
     * landed on it: its panic starts on {@code HURT_BY}. The hurt sensor clears that memory again
     * when it next looks at the animal's own last damage, so the panic has to start before then.
     */
    // ponytail: about 1 in 20 witnesses can miss the panic when the sensor runs first.
    private static void panicBrain(Animal animal, DamageSource witnessed) {
        Brain<?> brain = animal.getBrain();
        if (brain.checkMemory(MemoryModuleType.HURT_BY, MemoryStatus.REGISTERED)) {
            brain.setMemory(MemoryModuleType.HURT_BY, witnessed);
        }
    }

    /**
     * Keeps an animal run by a vanilla brain from following food while it is afraid. Called once a
     * second: vanilla resets the temptation cooldown to five seconds whenever a temptation ends,
     * and a panic ends one, so a single long cooldown set on the blow does not hold.
     */
    static void keepBrainWary(Animal animal) {
        long left = AnimalState.afraidTicks(animal);
        if (left <= 0) return;
        Brain<?> brain = animal.getBrain();
        if (brain.checkMemory(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, MemoryStatus.REGISTERED)) {
            brain.setMemory(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS, (int) left);
        }
    }

    private static boolean fleesAsHerd(Species species) {
        if (species == null || species == Species.LLAMA) return false;
        return switch (species.diet()) {
            case GRAZER, ROOTER, PECKER, BROWSER -> true;
            default -> false;
        };
    }

    private static LivingEntity attackerOf(DamageSource source) {
        Entity direct = source.getEntity();
        if (direct instanceof Player player) return player;
        return direct instanceof LivingEntity living ? living : null;
    }

    /**
     * Anger has a shelf life and a leash. She gives up when the timer runs out or when whoever it
     * was has put enough distance between them, because a cow that follows a player across the map
     * is a bug wearing a feature's clothes.
     */
    static void tickDefending(Animal mother) {
        // Not defending: whatever it is targeting is vanilla's business - a tame wolf going for
        // what its owner hit lost that target every second when this cleared it regardless.
        if (AnimalState.defendTicks(mother) <= 0) return;
        int remaining = AnimalState.defendTicks(mother) - AnimalEvents.TICK_STEP;
        AnimalState.setDefendTicks(mother, remaining);

        LivingEntity target = mother.getTarget();
        if (target == null) return;

        double radius = Config.DEFEND_RADIUS.get();
        boolean tooFar = mother.distanceToSqr(target) > radius * radius;
        if (remaining <= 0 || tooFar || !target.isAlive()) {
            mother.setTarget(null);
        }
    }
}
