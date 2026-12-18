package com.babyneeds;


import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.Iterator;
import java.util.List;

/**
 * Where the mod meets the game. Everything here runs server-side on live animals: adopting them
 * into the stage system, installing the nursing and grazing goals, running the hunger and milk
 * economy on a 20-tick budget, and intercepting the player interactions vanilla would otherwise
 * resolve with its own age timer.
 */
public class AnimalEvents {

    /** The systems run once a second rather than every tick; a herd is cheap this way. */
    static final int TICK_STEP = 20;
    /** Babies on a mother are recounted this often, not every tick - it costs an entity scan. */
    private static final int DEPENDENT_RECOUNT_TICKS = 100;
    /** Sanity ceiling so a pile of babies on one mother cannot scale her yield without bound. */
    private static final int MAX_DEPENDENTS = 8;
    /** How far around itself a pig keeps its own wallow honest. */
    private static final int PIG_WALLOW_RADIUS = 3;
    private static final int WALLOW_UPDATE_TICKS = 100;

    // ------------------------------------------------------------------ lifecycle

    public static void onEntityJoinLevel(Level level, Entity entity) {
        if (level.isClientSide()) return;
        if (!(entity instanceof Animal animal)) return;
        if (!AnimalState.isSupported(animal)) return;

        if (Config.UNINSTALL_MODE.get()) {
            stripModData(animal);
            return;
        }

        if (!AnimalState.isInitialized(animal)) {
            AnimalState.initializeExisting(animal);
        }

        GrowthStage stage = AnimalState.stage(animal);
        AnimalState.applyStageToAge(animal, stage);
        installGoals(animal);
        ModMessages.syncToTracking(animal);
    }

    /**
     * Binds the newborn to the animal that bore it. Vanilla has no sexes, so the parent that
     * initiated the breeding is treated as the mother - she is the one the calf will follow, and
     * the only one it can ever nurse from.
     */
    /** @return true to cancel the vanilla birth */
    public static boolean onBabySpawn(Mob parentA, Mob parentB, AgeableMob child) {
        if (Config.UNINSTALL_MODE.get()) return false;
        if (child == null || child.level().isClientSide()) return false;
        if (!AnimalState.isSupported(child)) return false;

        Animal mother = motherOf(parentA, parentB);
        // A bred hen does not produce a chick on the spot: she goes broody, and her chicks hatch
        // under her when the clutch is done. Cancelling puts both parents on breeding cooldown.
        if (mother instanceof Chicken hen) {
            Brooding.start(hen);
            return true;
        }
        AnimalState.initializeNewborn(child, mother);
        AnimalState.applyStageToAge(child, GrowthStage.BABY);

        if (mother != null && lactates(mother)) {
            int born = 1 + spawnLitter(mother, parentB);
            // Giving birth is what puts her in milk, and she comes in with a first feed ready for
            // every baby she just had - a litter of four is not born into an empty udder.
            AnimalState.refreshLactation(mother);
            AnimalState.setDependents(mother, Math.max(AnimalState.dependents(mother), born));
            AnimalState.setMilk(mother,
                    Math.max(AnimalState.milk(mother), Config.SUCKLE_AMOUNT.get() * born));
            ModMessages.syncToTracking(mother);
        }
        return false;
    }

    /**
     * A sow with a mud wallow sometimes farrows a whole litter instead of the single piglet vanilla
     * makes. Bigger litters are rarer, and every extra piglet is bound to her and competes for the
     * same udder, though her yield scales with the litter so none of them goes hungry for it.
     *
     * @return how many extra piglets were actually spawned
     */
    private static int spawnLitter(Animal mother, Mob otherParent) {
        Species species = AnimalState.speciesOf(mother);
        if (species != Species.PIG && species != Species.RABBIT) return 0;
        if (!(mother.level() instanceof ServerLevel server)) return 0;

        int extra;
        if (species == Species.RABBIT) {
            // A doe kindles a litter almost every time, mud or no mud.
            extra = LitterCalculator.extraBabies(
                    mother.getRandom().nextDouble(), Config.RABBIT_LITTER_CHANCE.get(),
                    mother.getRandom().nextDouble(),
                    Config.RABBIT_MAX_LITTER_SIZE.get(), Config.RABBIT_LITTER_RARITY_EXPONENT.get());
        } else {
            double chance = AnimalState.isInMud(mother)
                    ? Config.MUD_LITTER_CHANCE.get()
                    : Config.DRY_LITTER_CHANCE.get();
            extra = LitterCalculator.extraBabies(
                    mother.getRandom().nextDouble(), chance,
                    mother.getRandom().nextDouble(),
                    Config.MAX_LITTER_SIZE.get(), Config.LITTER_RARITY_EXPONENT.get());
        }
        if (extra <= 0) return 0;

        AgeableMob partner = otherParent instanceof AgeableMob ageable ? ageable : mother;
        int spawned = 0;
        for (int i = 0; i < extra; i++) {
            AgeableMob piglet = mother.getBreedOffspring(server, partner);
            if (piglet == null) continue;
            piglet.setBaby(true);
            piglet.snapTo(mother.getX(), mother.getY(), mother.getZ(), mother.getYRot(), 0.0f);
            AnimalState.initializeNewborn(piglet, mother);
            AnimalState.applyStageToAge(piglet, GrowthStage.BABY);
            server.addFreshEntity(piglet);
            spawned++;
        }
        return spawned;
    }

    private static Animal motherOf(Mob parentA, Mob parentB) {
        if (parentA instanceof Animal a && AnimalState.isSupported(a)) return a;
        if (parentB instanceof Animal b && AnimalState.isSupported(b)) return b;
        return null;
    }

    public static void onStartTracking(Player watcher, Entity target) {
        if (!(watcher instanceof ServerPlayer player)) return;
        if (!AnimalState.isSupported(target) || !AnimalState.isInitialized(target)) return;
        ModMessages.syncToPlayer(target, player);
    }

    // ------------------------------------------------------------------ the economy

    public static void onLivingTick(LivingEntity entity) {
        if (entity.level().isClientSide()) return;
        if (!(entity instanceof Animal animal) || !AnimalState.isSupported(animal)) return;
        if (Config.UNINSTALL_MODE.get()) return;
        if (!AnimalState.isInitialized(animal)) return;
        if (animal.tickCount % TICK_STEP != 0) return;

        Species species = AnimalState.speciesOf(animal);
        GrowthStage stage = AnimalState.stage(animal);

        tickCooldowns(animal);
        Motherhood.keepBrainWary(animal);
        AnimalState.applyStageToAge(animal, stage);

        double nutrition = tickHunger(animal, species);
        nutrition = tickLactation(animal, species, nutrition);
        AnimalState.setNutrition(animal, nutrition);

        tickGrowth(animal, stage);
        tickEggs(animal, stage);
        if (animal instanceof Chicken hen) {
            Brooding.tick(hen, stage);
        }
        tickStarvation(animal, nutrition);
        tickTrample(animal);
        tickMuddiness(animal);
        tickPose(animal);
        Motherhood.tickDefending(animal);
        if (AnimalState.mother(animal) == null || AnimalState.findMother(animal) == null) {
            Motherhood.tickOrphan(animal);
        }

        // A pig is the only reason a wallow gets built at all, so its own tick is where the ground
        // and water around it are kept honest - no global block scanning anywhere in the mod.
        if (species == Species.PIG && Config.MUDDY_WATER.get()
                && animal.tickCount % WALLOW_UPDATE_TICKS < TICK_STEP
                && animal.level() instanceof ServerLevel server) {
            MuddyWater.updateArea(server, animal.blockPosition(), PIG_WALLOW_RADIUS);
        }
    }

    /**
     * One footfall on the ground the animal is standing on. Grass underfoot means the pasture
     * recovered and the block is forgotten; bare dirt accumulates trampling, and once it has been
     * bare well past the recovery window and worked hard enough, it can finally compact into coarse
     * dirt. Both branches are a single block lookup per animal per second.
     */
    private static void tickTrample(Animal animal) {
        if (!Config.PASTURE_DEGRADATION.get()) return;
        if (!animal.onGround()) return;
        if (!(animal.level() instanceof ServerLevel server)) return;

        BlockPos pos = animal.blockPosition().below();
        BlockState state = server.getBlockState(pos);
        PastureData pasture = PastureData.get(server);

        if (state.is(Blocks.GRASS_BLOCK)) {
            pasture.forget(pos);
            return;
        }
        if (!PastureBlocks.isBareSoil(state)) return;

        long gameTime = server.getGameTime();
        int tramples = pasture.trample(pos, gameTime);
        double chance = PastureCalculator.compactChance(
                pasture.bareTicks(pos, gameTime),
                Config.PASTURE_RECOVERY_GRACE_TICKS.get(),
                tramples,
                Config.PASTURE_TRAMPLE_THRESHOLD.get(),
                PastureBlocks.grassRatioAround(server, pos, Config.PASTURE_SCAN_RADIUS.get()),
                Config.PASTURE_COMPACT_MAX_CHANCE.get());

        if (PastureCalculator.compact(chance, animal.getRandom().nextDouble())) {
            server.setBlockAndUpdate(pos, Blocks.COARSE_DIRT.defaultBlockState());
            pasture.forget(pos);
        }
    }

    private static void tickCooldowns(Animal animal) {
        AnimalState.setNurseCooldown(animal, AnimalState.nurseCooldown(animal) - TICK_STEP);
        AnimalState.setLieCooldown(animal, AnimalState.lieCooldown(animal) - TICK_STEP);
        // The two halves of a nursing request: how long a baby waits before asking again, and how
        // long a yes stays good for if the mother has not acted on it yet.
        AnimalState.setAskCooldown(animal, AnimalState.askCooldown(animal) - TICK_STEP);
        AnimalState.setLieRequest(animal, AnimalState.lieRequest(animal) - TICK_STEP);
    }

    private static double tickHunger(Animal animal, Species species) {
        double perTick = HungerCalculator.decayPerTick(
                Config.HUNGER_DECAY_PER_MINUTE.get(), species.hungerRate());
        return HungerCalculator.drain(AnimalState.nutrition(animal), perTick * TICK_STEP);
    }

    /** Produces milk out of the mother's own nutrition, and dries her up when nothing demands it. */
    private static double tickLactation(Animal animal, Species species, double nutrition) {
        if (!species.lactates()) return nutrition;
        if (!AnimalState.isLactating(animal)) return nutrition;

        int dependents = countDependents(animal);
        int remaining = AnimalState.lactationTicks(animal) - TICK_STEP;
        AnimalState.setLactationTicks(animal, remaining);
        if (remaining <= 0) {
            AnimalState.setMilk(animal, 0.0);
            return nutrition;
        }

        if (!LactationCalculator.canProduce(nutrition, Config.LACTATION_MIN_NUTRITION.get())) {
            return nutrition;
        }

        // Yield and capacity are per mouth, so a sow feeding four makes four times the milk of a
        // cow feeding one. Without that, the litter would share a single calf's worth of udder and
        // the slowest piglets would starve no matter how fairly it was split.
        double perTick = LactationCalculator.productionPerTick(
                Config.MILK_PER_MINUTE.get(), species.milkRate(), dependents);
        double before = AnimalState.milk(animal);
        double after = LactationCalculator.produce(before, perTick * TICK_STEP,
                LactationCalculator.capacity(dependents));
        if (after <= before) return nutrition;

        AnimalState.setMilk(animal, after);
        double cost = LactationCalculator.nutritionCost(after - before, Config.MILK_NUTRITION_COST.get());
        return HungerCalculator.drain(nutrition, cost);
    }

    /**
     * How many babies are nursing from this mother. Recounted every few seconds rather than every
     * tick, and only for mothers actually in milk, so a herd costs almost nothing; between counts
     * the stored number is used. Births and deaths therefore take a moment to register, which no
     * one can feel.
     */
    private static int countDependents(Animal mother) {
        if (mother.tickCount % DEPENDENT_RECOUNT_TICKS >= TICK_STEP) {
            return AnimalState.dependents(mother);
        }

        double radius = Config.NURSE_SEARCH_RADIUS.get();
        List<Animal> babies = mother.level().getEntitiesOfClass(Animal.class,
                mother.getBoundingBox().inflate(radius),
                other -> other != mother
                        && mother.getUUID().equals(AnimalState.mother(other))
                        && GrowthCalculator.acceptsMilk(AnimalState.stage(other),
                                AnimalState.speciesOf(other)));

        int count = Math.min(babies.size(), MAX_DEPENDENTS);
        AnimalState.setDependents(mother, count);
        return count;
    }

    private static void tickGrowth(Animal animal, GrowthStage stage) {
        if (stage == GrowthStage.ADULT) return;

        AnimalState.addStageTicks(animal, TICK_STEP);
        double speed = Config.GROWTH_SPEED.get();
        double required = GrowthCalculator.requiredIntake(stage, Config.BASE_STAGE_INTAKE.get(), speed);

        if (!GrowthCalculator.canAdvance(stage, AnimalState.progress(animal), required)) {
            return;
        }

        GrowthStage next = stage.next();
        AnimalState.setStage(animal, next);
        AnimalState.applyStageToAge(animal, next);
        ModMessages.syncToTracking(animal);

        if (animal.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    animal.getX(), animal.getY(0.7), animal.getZ(), 8, 0.4, 0.4, 0.4, 0.0);
        }
    }

    private static void tickStarvation(Animal animal, double nutrition) {
        if (nutrition > 0.0) {
            if (AnimalState.starvingTicks(animal) != 0) {
                AnimalState.setStarvingTicks(animal, 0);
            }
            // Fed again, it slowly mends what hunger took: half a heart a minute while well fed.
            if (!HungerCalculator.wantsToGraze(nutrition, Config.GRAZE_THRESHOLD.get())
                    && animal.getHealth() < animal.getMaxHealth()
                    && animal.tickCount % 1200 < TICK_STEP) {
                animal.heal(1.0f);
            }
            return;
        }

        int starving = AnimalState.starvingTicks(animal) + TICK_STEP;
        AnimalState.setStarvingTicks(animal, starving);

        // Rounded down to the tick budget so the interval lands on a step we actually run.
        int interval = Math.max(TICK_STEP, (Config.STARVATION_DAMAGE_INTERVAL.get() / TICK_STEP) * TICK_STEP);
        int grace = (Config.STARVATION_GRACE_TICKS.get() / TICK_STEP) * TICK_STEP;
        if (HungerCalculator.shouldTakeStarvationDamage(nutrition, starving, grace, interval)) {
            float damage = HungerCalculator.starvationDamage(animal.getHealth(),
                    Config.STARVATION_DAMAGE.get().floatValue(), starving, Config.STARVATION_DEATH_TICKS.get());
            if (damage > 0.0f) {
                animal.hurt(animal.damageSources().starve(), damage);
            }
        }
    }

    /**
     * Body condition applied to the carcass. A starved animal always yields the worst possible
     * drop, and one butchered while underfed yields somewhere in between, so a neglected herd is
     * worth less meat and less leather even if the player kills it before hunger does.
     *
     * Runs at HIGHEST priority deliberately. Condition is a property of the animal itself, not a
     * bonus on top of the kill, so it has to settle what the carcass actually is before anything
     * else touches it: a looting or drop-multiplier mod at the usual NORMAL priority then multiplies
     * the real, thin carcass rather than a fat one. It also means the list we scale holds only the
     * animal's own vanilla loot - extra items other mods add later are theirs and are left alone.
     */
    public static void onLivingDrops(LivingEntity entity, DamageSource source, Collection<ItemEntity> dropList) {
        double multiplier = carcassMultiplier(entity, source);
        if (multiplier >= 1.0) return;

        Iterator<ItemEntity> drops = dropList.iterator();
        while (drops.hasNext()) {
            ItemStack stack = drops.next().getItem();
            if (!scaleDrop(stack, multiplier, entity)) drops.remove();
        }
    }

    /**
     * The same scaling for a loader that hands over the loot as it rolls, item by item, before it is
     * dropped: what comes out of the returned consumer is the thin carcass.
     */
    public static Consumer<ItemStack> scaleLoot(LivingEntity entity, DamageSource source, Consumer<ItemStack> out) {
        double multiplier = carcassMultiplier(entity, source);
        if (multiplier >= 1.0) return out;
        return stack -> {
            if (scaleDrop(stack, multiplier, entity)) out.accept(stack);
        };
    }

    /** What share of its loot this body is worth, 1.0 when the mod has nothing to say about it. */
    private static double carcassMultiplier(LivingEntity entity, DamageSource source) {
        if (Config.UNINSTALL_MODE.get()) return 1.0;
        if (!Config.CONDITION_AFFECTS_DROPS.get()) return 1.0;
        if (!(entity instanceof Animal animal) || !AnimalState.isSupported(animal)) return 1.0;
        if (!AnimalState.isInitialized(animal)) return 1.0;

        return LootCalculator.carcassYield(
                AnimalState.stage(animal),
                AnimalState.nutrition(animal),
                source.is(DamageTypes.STARVE),
                Config.FULL_CONDITION_NUTRITION.get(),
                Config.STARVED_DROP_MULTIPLIER.get(),
                Config.JUVENILE_YIELD.get());
    }

    /** Scales one stack in place; false when nothing of it is left. */
    private static boolean scaleDrop(ItemStack stack, double multiplier, LivingEntity entity) {
        int scaled = LootCalculator.scaleCount(stack.getCount(), multiplier, entity.getRandom().nextDouble());
        if (scaled <= 0) return false;
        stack.setCount(scaled);
        return true;
    }

    /**
     * Keeps poses honest. The head goes back up when its timer runs out, and anything settled that
     * is nevertheless moving is put back on its feet - a goal that ends badly used to leave an
     * animal tipped on its side while it walked off to graze, which looked like the mod had broken.
     */
    private static void tickPose(Animal animal) {
        PigPose pose = AnimalState.pose(animal);

        if (pose.isResting()) {
            int remaining = AnimalState.poseTicks(animal) - TICK_STEP;
            AnimalState.setPoseTicks(animal, remaining);
            if (remaining <= 0) {
                setPose(animal, PigPose.STANDING);
            }
            return;
        }

        if (pose == PigPose.HEAD_DOWN || pose == PigPose.PAWING) {
            int remaining = AnimalState.headDownTicks(animal) - TICK_STEP;
            AnimalState.setHeadDownTicks(animal, remaining);
            if (remaining <= 0) {
                setPose(animal, PigPose.STANDING);
            }
            return;
        }

    }

    /**
     * Pins a settled animal to the spot it settled on. Stopping its navigation is not enough: other
     * animals shoulder past it and shove it along the ground, so a nursing sow would drift away from
     * her own litter while lying down. An animal that has lain down stays lain down, where it lay,
     * until it gets up.
     */
    static void holdStill(Animal animal, Vec3 restingSpot) {
        animal.getNavigation().stop();
        animal.setDeltaMovement(0.0, Math.min(0.0, animal.getDeltaMovement().y), 0.0);

        if (restingSpot == null) return;
        if (animal.position().distanceToSqr(restingSpot) > 0.02) {
            animal.snapTo(restingSpot.x, restingSpot.y, restingSpot.z,
                    animal.getYRot(), animal.getXRot());
        }
    }

    /** Changes an animal's pose and tells everyone watching, which is what starts the animation. */
    static void setPose(Animal animal, PigPose pose) {
        if (AnimalState.pose(animal) == pose) return;
        AnimalState.setPose(animal, pose);
        AnimalState.setPoseStart(animal, animal.level().getGameTime());
        ModMessages.syncToTracking(animal);
    }

    /**
     * Mud dries off and washes away. Synced in tenths rather than continuously, so a coating that
     * fades over minutes costs a handful of packets instead of one per tick.
     */
    private static void tickMuddiness(Animal animal) {
        double muddiness = AnimalState.muddiness(animal);
        // The only two ways to get muddy: rolling on mud (RestGoal) or getting into muddy water.
        boolean murky = animal instanceof Pig && AnimalState.isInMurkyWater(animal);
        if (muddiness <= 0.0 && !murky) return;

        if (murky) {
            muddiness = Math.min(1.0, muddiness + Config.WALLOW_MUD_PER_TICK.get() * TICK_STEP);
        } else {
            double perMinute = Config.MUD_DRIES_PER_MINUTE.get();
            // Standing in clean water scrubs it off far faster than air does.
            if (animal.isInWater() && !AnimalState.isInMud(animal)) {
                perMinute *= 4.0;
            }
            muddiness = Math.max(0.0, muddiness - perMinute * TICK_STEP / 1200.0);
        }
        AnimalState.setMuddiness(animal, muddiness);

        int tenths = (int) Math.round(muddiness * 10.0);
        if (tenths != AnimalState.syncedMuddiness(animal)) {
            AnimalState.setSyncedMuddiness(animal, tenths);
            ModMessages.syncToTracking(animal);
        }
    }

    // ------------------------------------------------------------------ goals

    private static void installGoals(Animal animal) {
        Species species = AnimalState.speciesOf(animal);
        if (species == null) return;

        // Vanilla sheep already eat grass on their own timer; that goal is replaced so grazing,
        // nutrition and pasture wear all come from one system.
        List<Goal> vanillaEating = new ArrayList<>();
        List<WrappedGoal> vanillaPanic = new ArrayList<>();
        List<WrappedGoal> vanillaTempt = new ArrayList<>();
        boolean ownAttack = false;
        for (WrappedGoal wrapped : animal.goalSelector.getAvailableGoals()) {
            Goal goal = wrapped.getGoal();
            // A wolf's bite, a fox's pounce, a panda's or a polar bear's swipe, a llama's spit.
            ownAttack |= goal instanceof MeleeAttackGoal || goal instanceof RangedAttackGoal;
            if (goal instanceof EatBlockGoal) {
                vanillaEating.add(goal);
            } else if (goal instanceof PanicGoal) {
                vanillaPanic.add(wrapped);
            } else if (goal instanceof TemptGoal) {
                vanillaTempt.add(wrapped);
            } else if (goal instanceof BlockConsumingGoal) {
                return; // already installed on this entity instance
            }
        }
        vanillaEating.forEach(animal.goalSelector::removeGoal);
        // Being hit makes vanilla animals bolt, which ended every fight a mother picked.
        for (WrappedGoal panic : vanillaPanic) {
            animal.goalSelector.removeGoal(panic.getGoal());
            animal.goalSelector.addGoal(panic.getPriority(),
                    new UnlessGoal(animal, panic.getGoal(), a -> AnimalState.defendTicks(a) > 0));
        }
        // A frightened animal does not walk back up to the hand that hit it for a bit of wheat.
        for (WrappedGoal tempt : vanillaTempt) {
            animal.goalSelector.removeGoal(tempt.getGoal());
            animal.goalSelector.addGoal(tempt.getPriority(),
                    new UnlessGoal(animal, tempt.getGoal(), AnimalState::isAfraid));
        }

        // Above everything: a settled animal does not walk, whatever settled it.
        animal.goalSelector.addGoal(0, new HoldPoseGoal(animal));

        if (Config.MOTHERS_DEFEND_BABIES.get() && species.defends()) {
            // No target goal to go with it: she only ever has a target because something hurt her
            // baby, so she is never the one who starts it.
            // The ram goes first: when she picks it, it takes over from the plain chase.
            if (species == Species.COW || species == Species.GOAT) {
                animal.goalSelector.addGoal(1, new RamGoal(animal));
            }
            // An animal that already attacks whatever it targets - the wolf, the fox, the panda and the
            // polar bear bite or swipe, the llama spits - does it with its own vanilla goal. A
            // melee chase on top would only fight it for her legs.
            if (!ownAttack) {
                animal.goalSelector.addGoal(2, new MeleeAttackGoal(animal, Config.DEFEND_SPEED.get(), true));
            }
        }
        animal.goalSelector.addGoal(2, new NurseGoal(animal));
        animal.goalSelector.addGoal(3, new FollowMotherGoal(animal));

        switch (species.diet()) {
            case ROOTER -> {
                // A pig is not a grazer. It roots for a living, robs the vegetable patch when it can
                // reach one, and takes anything edible off the ground - which is what lets it live in
                // a wallow pen, where by definition no grass grows at all.
                animal.goalSelector.addGoal(3, new SowNursingGoal(animal));
                animal.goalSelector.addGoal(4, new ScavengeGoal(animal));
                animal.goalSelector.addGoal(5, new ForageGoal(animal, species));
                animal.goalSelector.addGoal(6, new RootGoal(animal, species));
                // Lowest priority on purpose: an animal only sits or wallows when nothing it needs is
                // outstanding, so this is what a contented pig does with its spare time.
                animal.goalSelector.addGoal(7, new RestGoal(animal));
            }
            case PECKER -> {
                // No nursing goal: a chicken has no udder to offer. It needs a way to feed itself
                // from the day it hatches.
                animal.goalSelector.addGoal(5, new PeckGoal(animal, species));
                // Its one way of resting: a dust bath, where the ground is dry and loose.
                animal.goalSelector.addGoal(7, new RestGoal(animal));
            }
            case GRAZER -> {
                animal.goalSelector.addGoal(5, new GrazeGoal(animal, species));
                // Lies down on its chest when it has eaten and nothing else needs doing.
                if (species.beds()) {
                    animal.goalSelector.addGoal(7, new RestGoal(animal));
                }
            }
            case HUNTER -> {
                // Kills feed it (see onPreyKilled). On land it also takes its own food off the
                // ground; an axolotl's food is a bucket, which nothing eats off the floor.
                if (species != Species.AXOLOTL) {
                    animal.goalSelector.addGoal(5, new ScavengeGoal(animal));
                }
                // A frog's small slimes are rare away from a swamp: it lives on bugs off the ground.
                if (species == Species.FROG) {
                    animal.goalSelector.addGoal(6, new SnapGoal(animal, species));
                }
            }
            case SEAGRASS -> animal.goalSelector.addGoal(5, new SeagrassGoal(animal, species));
            case BAMBOO -> {
                // Bamboo lying about first, then a stalk to break.
                animal.goalSelector.addGoal(5, new ScavengeGoal(animal));
                animal.goalSelector.addGoal(6, new BambooGoal(animal, species));
            }
            case BROWSER -> {
                // Grass when there is some, the desert's own food when there is not.
                animal.goalSelector.addGoal(5, new GrazeGoal(animal, species));
                animal.goalSelector.addGoal(6, new BrowseGoal(animal, species));
            }
        }
    }

    /** True for an animal whose kind makes milk at all. */
    private static boolean lactates(Animal animal) {
        Species species = AnimalState.speciesOf(animal);
        return species != null && species.lactates();
    }

    /**
     * Holds back a hen's egg timer until she is grown. Vanilla starts laying the moment an animal
     * stops counting as a baby, which here is the juvenile - the stage whose whole point is looking
     * grown without being it. Pushing the timer forward is enough; nothing else about laying
     * changes, so a grown hen behaves exactly as vanilla intends.
     */
    private static void tickEggs(Animal animal, GrowthStage stage) {
        if (!Config.RESTRICT_EGGS_TO_ADULTS.get()) return;
        if (stage == GrowthStage.ADULT) return;
        if (animal instanceof Chicken hen) {
            hen.eggTime = Math.max(hen.eggTime, TICK_STEP * 2);
        }
    }

    // ------------------------------------------------------------------ player interaction

    public static void onEntityInteract(Interaction event) {
        if (Config.UNINSTALL_MODE.get()) return;
        if (!(event.getTarget() instanceof Animal animal) || !AnimalState.isSupported(animal)) return;

        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();

        if (player.level().isClientSide()) {
            handleClientPrediction(event, animal, player, stack);
            return;
        }
        if (!AnimalState.isInitialized(animal)) return;

        GrowthStage stage = AnimalState.stage(animal);

        if (Config.SHOW_STATUS_ON_SNEAK.get() && player.isShiftKeyDown() && stack.isEmpty()) {
            sendStatus(player, animal);
            cancel(event);
            return;
        }

        if (stack.is(Items.MILK_BUCKET)
                && GrowthCalculator.acceptsBottle(stage, AnimalState.speciesOf(animal))
                && Config.ALLOW_BOTTLE_FEEDING.get()) {
            bottleFeed(player, animal, stack, stage);
            cancel(event);
            return;
        }

        if (stack.is(Items.BUCKET) && (animal instanceof AbstractCow || animal instanceof Goat)) {
            if (!handleMilking(player, animal, stage)) {
                cancel(event);
            }
            return;
        }

        if (stack.is(Items.SHEARS) && Config.RESTRICT_PRODUCE_TO_ADULTS.get() && stage != GrowthStage.ADULT) {
            message(player, "babyneeds.msg.too_young_to_shear", ChatFormatting.RED);
            cancel(event);
            return;
        }

        if (AnimalState.eats(animal, stack) || (isOmnivore(animal) && stack.has(DataComponents.FOOD))) {
            handleFeeding(event, player, animal, stack, stage);
        }
    }

    /**
     * The client knows nothing about nutrition, milk or stage progress - that state never leaves
     * the server - so it must not guess at the outcome of an interaction the mod governs. Left to
     * itself, vanilla's client-side prediction runs {@code Cow#mobInteract} locally and puts a milk
     * bucket in the player's hand from a cow whose udder the server knows is empty; the item is a
     * ghost that survives until the next inventory sync.
     *
     * So the client simply cancels every case the mod decides, does nothing, and waits. The
     * interaction packet has already been sent by the time this fires, so the server still gets its
     * say and its answer is the only one that counts.
     */
    private static void handleClientPrediction(Interaction event,
                                               Animal animal, Player player, ItemStack stack) {
        boolean governed = (Config.SHOW_STATUS_ON_SNEAK.get() && player.isShiftKeyDown() && stack.isEmpty())
                || (stack.is(Items.MILK_BUCKET) && Config.ALLOW_BOTTLE_FEEDING.get()
                        && GrowthCalculator.acceptsBottle(AnimalState.stage(animal),
                                AnimalState.speciesOf(animal)))
                || (stack.is(Items.BUCKET) && (animal instanceof AbstractCow || animal instanceof Goat))
                || (stack.is(Items.SHEARS) && Config.RESTRICT_PRODUCE_TO_ADULTS.get())
                || AnimalState.eats(animal, stack) || (isOmnivore(animal) && stack.has(DataComponents.FOOD));
        if (governed) {
            cancel(event);
        }
    }

    /** Hand feeding: a rescue for a hungry animal, never a shortcut past a stage. */
    private static void handleFeeding(Interaction event, Player player,
                                      Animal animal, ItemStack stack, GrowthStage stage) {
        boolean breedingItem = AnimalState.eats(animal, stack);

        if (stage == GrowthStage.ADULT) {
            // Horses and llamas eat far more than they court with: wheat, sugar, apples and hay are
            // their feed, and only the golden things (hay, for a llama) start a breeding. A hungry
            // one eats from the hand like any meal; a full one is left to vanilla, which heals it
            // and counts the food towards taming - and declines it when there is nothing to gain,
            // which is what stops a full horse eating the same wheat for free forever.
            // A polar bear's fish is the same: food it eats that vanilla does nothing with.
            boolean feedOnly = !animal.isFood(stack)
                    || (animal instanceof AbstractHorse && !isCourtshipFood(animal, stack));
            if (breedingItem && feedOnly) {
                if (AnimalState.nutrition(animal) < HungerCalculator.MAX_NUTRITION) {
                    cancel(event);
                    consumeFromHand(player, animal, stack);
                    feedNutrition(animal, handFoodValue(stack, animal));
                    eatEffects(animal, ParticleTypes.HAPPY_VILLAGER);
                }
                return;
            }
            if (breedingItem) {
                // Vanilla owns breeding and following, and it keeps owning them: this only adds the
                // nutrition, and only when the food is really eaten.
                if (animal.canFallInLove()) {
                    feedNutrition(animal, Config.FEED_ITEM_NUTRITION.get());
                    return;
                }
                // Vanilla declines the food outright while an animal is on breeding cooldown or
                // already in love - the wheat is not consumed and nothing happens. That is fine for
                // a mod where food only ever meant courtship, and wrong for this one, where a
                // hungry cow in front of a player holding wheat has to be able to eat. So when
                // vanilla will not take it and the animal actually needs it, the mod does.
                if (AnimalState.nutrition(animal) < HungerCalculator.MAX_NUTRITION) {
                    cancel(event);
                    eatFromHand(player, animal, stack);
                }
                return;
            }
            // For an omnivore, anything else edible is a meal rather than a courtship. It feeds
            // and it carries its effects through - a golden apple is a golden apple - but it will
            // never put an animal in love. A herbivore never gets here at all.
            cancel(event);
            eatFromHand(player, animal, stack);
            return;
        }

        // Below adult, vanilla would age the animal up on the spot - that is exactly what the mod
        // takes over, so the interaction is replaced instead of extended.
        cancel(event);

        if (!GrowthCalculator.acceptsSolids(stage, AnimalState.speciesOf(animal))) {
            message(player, "babyneeds.msg.baby_only_milk", ChatFormatting.RED);
            return;
        }

        // A full animal turns the food down, so it cannot be stuffed through a stage.
        if (AnimalState.nutrition(animal) >= HungerCalculator.MAX_NUTRITION) {
            message(player, "babyneeds.msg.not_hungry", ChatFormatting.YELLOW);
            return;
        }
        double food = breedingItem
                ? handFoodValue(stack, animal)
                : nutritionOf(stack, animal);
        consumeFromHand(player, animal, stack);
        feedNutrition(animal, food);
        addGrowth(animal, food * Config.HAND_FEED_GROWTH.get(), stage);
        eatEffects(animal, ParticleTypes.HAPPY_VILLAGER);
    }

    /** A camel's mouth and hide are made for the desert: cactus spines do not hurt it. */
    /** @return true to cancel the damage */
    public static boolean onCactus(LivingEntity entity, DamageSource source) {
        if (Config.UNINSTALL_MODE.get()) return false;
        return entity instanceof Camel && source.is(DamageTypes.CACTUS);
    }

    /**
     * A hunter eats what it kills: a meal worth the size of the prey. Anything counts that a wolf,
     * a cat or an axolotl brings down on its own - a sheep, a rabbit, a skeleton, a fish - except a
     * player, which is a fight, not a meal.
     */
    public static void onPreyKilled(LivingEntity prey, DamageSource source) {
        if (Config.UNINSTALL_MODE.get()) return;
        if (!(source.getEntity() instanceof Animal hunter) || !AnimalState.isSupported(hunter)) return;
        if (hunter.level().isClientSide() || !AnimalState.isInitialized(hunter)) return;
        if (AnimalState.speciesOf(hunter).diet() != Species.Diet.HUNTER) return;
        if (prey instanceof Player) return;

        GrowthStage stage = AnimalState.stage(hunter);
        if (!GrowthCalculator.acceptsSolids(stage, AnimalState.speciesOf(hunter))) return;
        double food = prey.getMaxHealth() * Config.KILL_NUTRITION_PER_HEALTH.get();
        feedNutrition(hunter, food);
        addGrowth(hunter, food, stage);
        eatEffects(hunter, ParticleTypes.HAPPY_VILLAGER);
    }

    /** The feed that puts a horse or a llama in love, as opposed to the feed that only fills it. */
    private static boolean isCourtshipFood(Animal animal, ItemStack stack) {
        if (animal instanceof Camel) return stack.is(Items.CACTUS);
        if (animal instanceof Llama) return stack.is(Items.HAY_BLOCK);
        return stack.is(Items.GOLDEN_CARROT) || stack.is(Items.GOLDEN_APPLE)
                || stack.is(Items.ENCHANTED_GOLDEN_APPLE);
    }

    /**
     * What an animal's own feed is worth from the hand. A bale of hay is nine wheat pressed together
     * and feeds like it; everything else counts as one portion, as it always has.
     */
    private static double handFoodValue(ItemStack stack, Animal animal) {
        double portion = Config.FEED_ITEM_NUTRITION.get();
        return stack.is(Items.HAY_BLOCK) ? portion * 9.0 : portion;
    }

    /** Only the pig eats off-menu; everything else keeps vanilla's diet exactly. */
    private static boolean isOmnivore(Animal animal) {
        Species species = AnimalState.speciesOf(animal);
        return species != null && species.omnivore();
    }

    /** A meal from the player's hand: nutrition, whatever the food itself does, and nothing else. */
    private static void eatFromHand(Player player, Animal animal, ItemStack stack) {
        double food = nutritionOf(stack, animal);
        consumeFromHand(player, animal, stack);
        feedNutrition(animal, food);
        eatEffects(animal, ParticleTypes.HAPPY_VILLAGER);
    }

    private static void consumeFromHand(Player player, Animal animal, ItemStack stack) {
        applyFoodEffects(animal, stack);
        if (!player.getAbilities().instabuild) {
            // A bucket of tropical fish is the fish, not the bucket: the water bucket comes back,
            // as it does when vanilla feeds an axolotl.
            boolean bucket = stack.getItem() instanceof MobBucketItem;
            stack.shrink(1);
            if (bucket && !player.getInventory().add(new ItemStack(Items.WATER_BUCKET))) {
                player.drop(new ItemStack(Items.WATER_BUCKET), false, Prediction.SERVER_ONLY);
            }
        }
    }

    /** Worth what it is worth to a player, so bread beats a potato and a rotten scrap barely counts. */
    private static double nutritionOf(ItemStack stack, Animal animal) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        int points = food == null ? 1 : food.nutrition();
        return points * Config.FEED_NUTRITION_PER_POINT.get();
    }

    /** A golden apple is a golden apple, whoever eats it. */
    private static void applyFoodEffects(Animal animal, ItemStack stack) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null) return;

        // Since 1.21.2 the effects belong to the consumable, not the food. Applied the way eating
        // applies them, chances and all.
        Consumable consumable = stack.get(DataComponents.CONSUMABLE);
        if (consumable == null) return;
        for (ConsumeEffect effect : consumable.onConsumeEffects()) {
            effect.apply(animal.level(), stack, animal);
        }
    }

    /**
     * @return true when vanilla should continue and hand the player their milk bucket
     */
    private static boolean handleMilking(Player player, Animal animal, GrowthStage stage) {
        if (Config.RESTRICT_PRODUCE_TO_ADULTS.get() && stage != GrowthStage.ADULT) {
            message(player, "babyneeds.msg.too_young_to_milk", ChatFormatting.RED);
            return false;
        }

        double milk = AnimalState.milk(animal);
        double cost = Config.PLAYER_BUCKET_MILK_COST.get();
        int dependents = AnimalState.isLactating(animal) ? AnimalState.dependents(animal) : 0;
        if (!LactationCalculator.canBeMilkedByPlayer(milk, cost, dependents,
                Config.MILK_RESERVE_FOR_CHILD.get())) {
            message(player, dependents > 0 ? "babyneeds.msg.udder_empty" : "babyneeds.msg.no_milk",
                    ChatFormatting.YELLOW);
            return false;
        }

        AnimalState.setMilk(animal, milk - cost);
        // Being milked is demand: it keeps her in lactation the same way a calf does.
        AnimalState.refreshLactation(animal);
        return true;
    }

    private static void bottleFeed(Player player, Animal animal, ItemStack stack, GrowthStage stage) {
        double amount = Config.SUCKLE_AMOUNT.get();
        feedMilk(animal, amount, stage);
        eatEffects(animal, ParticleTypes.HAPPY_VILLAGER);
        animal.playSound(SoundEvents.GENERIC_DRINK.value(), 0.8f, 1.4f);

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
            if (!player.addItem(new ItemStack(Items.BUCKET))) {
                player.drop(new ItemStack(Items.BUCKET), false, Prediction.SERVER_ONLY);
            }
        }
    }

    // ------------------------------------------------------------------ shared helpers

    static void feedNutrition(Animal animal, double food) {
        AnimalState.setNutrition(animal, HungerCalculator.feed(AnimalState.nutrition(animal), food));
    }

    /** Solid food counts towards growth for every stage that can digest it. */
    static void addGrowth(Animal animal, double amount, GrowthStage stage) {
        if (stage == GrowthStage.ADULT) return;
        double required = GrowthCalculator.requiredIntake(stage, Config.BASE_STAGE_INTAKE.get(),
                Config.GROWTH_SPEED.get());
        AnimalState.setProgress(animal,
                GrowthCalculator.addIntake(AnimalState.progress(animal), amount, required));
    }

    /** One nursing bout, from either a mother's udder or a player's bucket. */
    static void feedMilk(Animal baby, double milkAmount, GrowthStage stage) {
        feedNutrition(baby, milkAmount * Config.MILK_NUTRITION_VALUE.get());
        addGrowth(baby, milkAmount, stage);
        AnimalState.setNurseCooldown(baby, Config.SUCKLE_COOLDOWN_TICKS.get());
    }

    static void eatEffects(Animal animal, net.minecraft.core.particles.SimpleParticleType particle) {
        if (animal.level() instanceof ServerLevel server) {
            server.sendParticles(particle, animal.getX(), animal.getY(0.6), animal.getZ(),
                    5, 0.3, 0.3, 0.3, 0.0);
        }
        animal.playSound(SoundEvents.GENERIC_EAT.value(), 0.6f, 1.2f);
    }

    static void sendStatus(Player player, Animal animal) {
        GrowthStage stage = AnimalState.stage(animal);
        Species species = AnimalState.speciesOf(animal);
        Component stageName = Component.translatable("babyneeds.stage." + stage.key());

        // Milk is only worth a number on an animal that could have some. A chicken has no udder at
        // all, and nothing below adult has one yet, so printing "Milk 0" for them reported a real
        // reading of a quantity that does not exist and read as the mod being confused.
        boolean couldHaveMilk = species != null && species.lactates() && stage == GrowthStage.ADULT;
        Component line = couldHaveMilk
                ? Component.translatable("babyneeds.status.line",
                        animal.getType().getDescription(), stageName,
                        (int) Math.round(AnimalState.nutrition(animal)),
                        (int) Math.round(AnimalState.milk(animal)))
                : Component.translatable("babyneeds.status.line_dry",
                        animal.getType().getDescription(), stageName,
                        (int) Math.round(AnimalState.nutrition(animal)));
        tell(player, line.copy().withStyle(ChatFormatting.AQUA));

        if (AnimalState.isLactating(animal)) {
            tell(player, Component.translatable("babyneeds.status.lactating")
                    .withStyle(ChatFormatting.GRAY));
            // Who she owes milk to, and whether she is free to go down for them. Without these two
            // numbers a sow standing next to a hungry piglet is unreadable: there is no way to tell
            // a stranger's litter from her own, or a refusal from a mod that has stopped working.
            tell(player, Component.translatable("babyneeds.status.dependents",
                            AnimalState.dependents(animal),
                            AnimalState.lieCooldown(animal) / 20)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (GrowthCalculator.acceptsMilk(stage, species)) {
            Animal mother = AnimalState.findMother(animal);
            String key = mother != null ? "babyneeds.status.mother" : "babyneeds.status.orphan";
            tell(player, Component.translatable(key,
                            AnimalState.askCooldown(animal) / 20)
                    .withStyle(mother != null ? ChatFormatting.GRAY : ChatFormatting.YELLOW));
        }
        if (stage != GrowthStage.ADULT) {
            double required = GrowthCalculator.requiredIntake(stage, Config.BASE_STAGE_INTAKE.get(),
                    Config.GROWTH_SPEED.get());
            int fed = required <= 0 ? 100
                    : (int) Math.round(100.0 * AnimalState.progress(animal) / required);

            tell(player, Component.translatable("babyneeds.status.growth", Math.min(100, fed))
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private static void message(Player player, String key, ChatFormatting color) {
        tell(player, Component.translatable(key).withStyle(color));
    }

    private static void cancel(Interaction event) {
        event.canceled = true;
    }

    /**
     * A player using an item on an entity. The handler marks it canceled when the mod has decided
     * the interaction; the loader then stops vanilla and answers SUCCESS.
     */
    public static final class Interaction {
        private final Player player;
        private final Entity target;
        private final ItemStack stack;
        boolean canceled;

        public Interaction(Player player, Entity target, ItemStack stack) {
            this.player = player;
            this.target = target;
            this.stack = stack;
        }

        Player getEntity() { return player; }
        Entity getTarget() { return target; }
        ItemStack getItemStack() { return stack; }

        public boolean isCanceled() { return canceled; }
    }

    /** Returns an animal to vanilla behaviour: mod data gone, age consistent with its stage. */
    static void stripModData(Animal animal) {
        if (!AnimalState.isInitialized(animal)) return;
        GrowthStage stage = AnimalState.stage(animal);
        AnimalState.clear(animal);
        AnimalState.applyStageScale(animal, GrowthStage.ADULT);
        animal.setAge(stage == GrowthStage.ADULT ? 0 : -24000);
    }

    private static void tell(Player player, Component line) {
        player.sendSystemMessage(line);
    }
}
