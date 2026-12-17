package com.babyneeds;

import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.equine.TraderLlama;
import net.minecraft.world.entity.animal.equine.ZombieHorse;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.core.BlockPos;

/**
 * All BabyNeeds state lives in the entity's Forge persistent data, so it saves and loads with the
 * animal and no capability or mixin is needed. Vanilla's age field is not storage here - it is an
 * output: {@link #applyStageToAge} pins it to whatever the stage says, which is how the mod takes
 * the growth timer away from vanilla without touching the entity classes.
 */
public final class AnimalState {

    private static final String ROOT = "BabyNeeds";

    private static final String STAGE = "Stage";
    private static final String PROGRESS = "Progress";
    private static final String NUTRITION = "Nutrition";
    private static final String MILK = "Milk";
    private static final String STAGE_TICKS = "StageTicks";
    private static final String STARVE_TICKS = "StarveTicks";
    private static final String NURSE_COOLDOWN = "NurseCooldown";
    private static final String LACTATION_TICKS = "LactationTicks";
    private static final String MOTHER = "Mother";
    private static final String DEPENDENTS = "Dependents";
    private static final String POSE = "Pose";
    private static final String ADOPTION_COOLDOWN = "AdoptCd";
    private static final String REJECTED_BY = "RejectedBy";
    private static final String HEAD_DOWN_TICKS = "HeadDown";
    private static final String POSE_TICKS = "PoseTicks";
    private static final String POSE_START = "PoseStart";
    private static final String DEFEND_TICKS = "Defend";
    private static final String AFRAID_UNTIL = "AfraidUntil";
    private static final String MUDDINESS = "Muddiness";
    private static final String MUD_SYNCED = "MudSynced";
    private static final String LIE_COOLDOWN = "LieCooldown";
    private static final String LIE_REQUEST = "LieRequest";
    private static final String ASK_COOLDOWN = "AskCooldown";
    private static final String INITIALIZED = "Init";
    private static final String BROOD_TICKS = "Brood";

    /** Vanilla age pinned on a stage that should read as a baby. */
    private static final int BABY_AGE = -24000;
    /** Positive age = vanilla breeding cooldown, which is exactly what a juvenile needs. */
    private static final int JUVENILE_AGE = 24000;

    private AnimalState() {
    }

    // ------------------------------------------------------------------ species

    public static Species speciesOf(Entity entity) {
        // Cows and mooshrooms both extend AbstractCow.
        if (entity instanceof AbstractCow) return Species.COW;
        if (entity instanceof Sheep) return Species.SHEEP;
        if (entity instanceof Pig) return Species.PIG;
        if (entity instanceof Goat) return Species.GOAT;
        if (entity instanceof Chicken) return Species.CHICKEN;
        if (entity instanceof Rabbit) return Species.RABBIT;
        if (entity instanceof Wolf) return Species.WOLF;
        if (entity instanceof Cat) return Species.CAT;
        if (entity instanceof Axolotl) return Species.AXOLOTL;
        if (entity instanceof Turtle) return Species.TURTLE;
        if (entity instanceof Camel) return Species.CAMEL;
        if (entity instanceof Fox) return Species.FOX;
        if (entity instanceof Panda) return Species.PANDA;
        if (entity instanceof PolarBear) return Species.POLAR_BEAR;
        if (entity instanceof Frog) return Species.FROG;
        // Llama before horse: it is a horse to the class hierarchy. Trader llamas are left alone -
        // they come and go with the trader and never breed.
        if (entity instanceof TraderLlama) return null;
        if (entity instanceof Llama) return Species.LLAMA;
        // Horses, donkeys and mules. Skeleton and zombie horses are undead and do not belong in the
        // nursery. (The camel is a horse to the class hierarchy too, and was caught above.)
        if (entity instanceof SkeletonHorse || entity instanceof ZombieHorse) return null;
        if (entity instanceof AbstractHorse) return Species.HORSE;
        return null;
    }

    /**
     * What an animal eats, from the hand or off the ground. Vanilla's breeding food, except for the
     * polar bear, which vanilla never breeds and so gives no food at all: it eats fish.
     */
    public static boolean eats(Animal animal, ItemStack stack) {
        if (animal instanceof PolarBear) return stack.is(ItemTags.FISHES);
        return animal.isFood(stack);
    }

    public static boolean isSupported(Entity entity) {
        return entity instanceof Animal && speciesOf(entity) != null;
    }

    // ------------------------------------------------------------------ raw access

    private static CompoundTag data(Entity entity) {
        CompoundTag root = Platform.INSTANCE.persistentData(entity);
        if (!root.contains(ROOT)) {
            root.put(ROOT, new CompoundTag());
        }
        return root.getCompoundOrEmpty(ROOT);
    }

    public static boolean isInitialized(Entity entity) {
        return Platform.INSTANCE.persistentData(entity).getCompoundOrEmpty(ROOT).getBooleanOr(INITIALIZED, false);
    }

    public static void clear(Entity entity) {
        Platform.INSTANCE.persistentData(entity).remove(ROOT);
    }

    // ------------------------------------------------------------------ stage

    public static GrowthStage stage(Entity entity) {
        return GrowthStage.byIndex(data(entity).getIntOr(STAGE, 0));
    }

    public static void setStage(Entity entity, GrowthStage stage) {
        CompoundTag tag = data(entity);
        tag.putInt(STAGE, stage.index());
        tag.putDouble(PROGRESS, 0.0);
        tag.putInt(STAGE_TICKS, 0);
    }

    public static double progress(Entity entity) {
        return data(entity).getDoubleOr(PROGRESS, 0.0);
    }

    public static void setProgress(Entity entity, double progress) {
        data(entity).putDouble(PROGRESS, progress);
    }

    public static int stageTicks(Entity entity) {
        return data(entity).getIntOr(STAGE_TICKS, 0);
    }

    public static void addStageTicks(Entity entity, int ticks) {
        CompoundTag tag = data(entity);
        tag.putInt(STAGE_TICKS, tag.getIntOr(STAGE_TICKS, 0) + ticks);
    }

    // ------------------------------------------------------------------ nutrition

    public static double nutrition(Entity entity) {
        return data(entity).getDoubleOr(NUTRITION, 0.0);
    }

    public static void setNutrition(Entity entity, double nutrition) {
        data(entity).putDouble(NUTRITION, nutrition);
    }

    public static int starvingTicks(Entity entity) {
        return data(entity).getIntOr(STARVE_TICKS, 0);
    }

    public static void setStarvingTicks(Entity entity, int ticks) {
        data(entity).putInt(STARVE_TICKS, ticks);
    }

    // ------------------------------------------------------------------ milk

    public static double milk(Entity entity) {
        return data(entity).getDoubleOr(MILK, 0.0);
    }

    public static void setMilk(Entity entity, double milk) {
        data(entity).putDouble(MILK, milk);
    }

    public static int lactationTicks(Entity entity) {
        return data(entity).getIntOr(LACTATION_TICKS, 0);
    }

    public static void setLactationTicks(Entity entity, int ticks) {
        data(entity).putInt(LACTATION_TICKS, Math.max(0, ticks));
    }

    public static boolean isLactating(Entity entity) {
        return lactationTicks(entity) > 0;
    }

    /** Called on birth, on every nursing bout and on every bucket taken: demand keeps her in milk. */
    public static void refreshLactation(Entity entity) {
        setLactationTicks(entity, Config.LACTATION_DURATION_TICKS.get());
    }

    /** Babies currently nursing from this mother; drives both her yield and how milk is shared. */
    public static int dependents(Entity entity) {
        return data(entity).getIntOr(DEPENDENTS, 0);
    }

    public static void setDependents(Entity entity, int count) {
        data(entity).putInt(DEPENDENTS, Math.max(0, count));
    }

    public static int nurseCooldown(Entity entity) {
        return data(entity).getIntOr(NURSE_COOLDOWN, 0);
    }

    public static void setNurseCooldown(Entity entity, int ticks) {
        data(entity).putInt(NURSE_COOLDOWN, Math.max(0, ticks));
    }

    // ------------------------------------------------------------------ motherhood

    public static UUID mother(Entity entity) {
        CompoundTag tag = data(entity);
        return tag.read(MOTHER, UUIDUtil.CODEC).orElse(null);
    }

    public static void setMother(Entity entity, UUID mother) {
        data(entity).store(MOTHER, UUIDUtil.CODEC, mother);
    }

    /** Resolves the baby's own mother, and only her - a calf never nurses from a stranger. */
    public static Animal findMother(Animal baby) {
        UUID id = mother(baby);
        if (id == null) return null;
        if (!(baby.level() instanceof ServerLevel server)) return null;
        Entity found = server.getEntity(id);
        if (!(found instanceof Animal animal) || !animal.isAlive()) return null;
        double radius = Config.NURSE_SEARCH_RADIUS.get();
        if (baby.distanceToSqr(animal) > radius * radius) return null;
        return animal;
    }

    /** What the animal is doing with its body. The client eases into whatever this says. */
    public static PigPose pose(Entity entity) {
        return PigPose.byIndex(data(entity).getIntOr(POSE, 0));
    }

    public static void setPose(Entity entity, PigPose pose) {
        data(entity).putInt(POSE, pose.index());
    }

    /** 0 clean, 1 caked. Earned by rolling in a wallow, lost by drying off and by washing. */
    public static double muddiness(Entity entity) {
        return data(entity).getDoubleOr(MUDDINESS, 0.0);
    }

    public static void setMuddiness(Entity entity, double muddiness) {
        data(entity).putDouble(MUDDINESS, Math.max(0.0, Math.min(1.0, muddiness)));
    }

    /** Coarse copy of what the client was last told, so a coating syncs in steps, not every tick. */
    public static int syncedMuddiness(Entity entity) {
        return data(entity).getIntOr(MUD_SYNCED, 0);
    }

    public static void setSyncedMuddiness(Entity entity, int tenths) {
        data(entity).putInt(MUD_SYNCED, tenths);
    }

    /** Ticks left before an orphan may ask another adult to take it on. */
    public static int adoptionCooldown(Entity entity) {
        return data(entity).getIntOr(ADOPTION_COOLDOWN, 0);
    }

    public static void setAdoptionCooldown(Entity entity, int ticks) {
        data(entity).putInt(ADOPTION_COOLDOWN, Math.max(0, ticks));
    }

    /** The adult that most recently refused this baby, so it does not pester the same one. */
    public static UUID rejectedBy(Entity entity) {
        CompoundTag tag = data(entity);
        return tag.read(REJECTED_BY, UUIDUtil.CODEC).orElse(null);
    }

    public static void setRejectedBy(Entity entity, UUID adult) {
        data(entity).store(REJECTED_BY, UUIDUtil.CODEC, adult);
    }

    public static void clearRejectedBy(Entity entity) {
        data(entity).remove(REJECTED_BY);
    }

    /** Ticks the head stays lowered. One timer for grazing, rooting and the dip of a headbutt. */
    public static int headDownTicks(Entity entity) {
        return data(entity).getIntOr(HEAD_DOWN_TICKS, 0);
    }

    public static void setHeadDownTicks(Entity entity, int ticks) {
        data(entity).putInt(HEAD_DOWN_TICKS, Math.max(0, ticks));
    }

    /**
     * Ticks a settled pose has left to live. Whatever is holding the animal down refreshes it while
     * it holds; when nothing does, the animal gets up. Without it an animal put into a pose by
     * something that then went away - an operator command, a goal that ended oddly - stays sat down
     * for the rest of the world's life.
     */
    /** Ticks a broody hen still has to sit before her clutch hatches; zero when she is not. */
    public static int broodTicks(Entity entity) {
        return data(entity).getIntOr(BROOD_TICKS, 0);
    }

    public static void setBroodTicks(Entity entity, int ticks) {
        data(entity).putInt(BROOD_TICKS, Math.max(0, ticks));
    }

    public static int poseTicks(Entity entity) {
        return data(entity).getIntOr(POSE_TICKS, 0);
    }

    public static void setPoseTicks(Entity entity, int ticks) {
        data(entity).putInt(POSE_TICKS, Math.max(0, ticks));
    }

    /**
     * The game time a pose began. A roll is a function of how long it has been going, so both sides
     * work it out from this rather than the server streaming an angle every tick: one number, sent
     * once, and the client's animation and the server's movement stay in step by construction.
     */
    public static long poseStart(Entity entity) {
        return data(entity).getLongOr(POSE_START, 0L);
    }

    public static void setPoseStart(Entity entity, long gameTime) {
        data(entity).putLong(POSE_START, gameTime);
    }

    /** Ticks a mother stays angry at whoever hurt her baby. */
    /** Whether it is still too scared of being hit to come for food, by game time. */
    public static boolean isAfraid(Entity entity) {
        return entity.level().getGameTime() < data(entity).getLongOr(AFRAID_UNTIL, 0L);
    }

    /** Ticks it stays afraid, 0 when it is not. */
    public static long afraidTicks(Entity entity) {
        return Math.max(0L, data(entity).getLongOr(AFRAID_UNTIL, 0L) - entity.level().getGameTime());
    }

    public static void frighten(Entity entity, int ticks) {
        data(entity).putLong(AFRAID_UNTIL, entity.level().getGameTime() + ticks);
    }

    public static int defendTicks(Entity entity) {
        return data(entity).getIntOr(DEFEND_TICKS, 0);
    }

    public static void setDefendTicks(Entity entity, int ticks) {
        data(entity).putInt(DEFEND_TICKS, Math.max(0, ticks));
    }

    public static int lieCooldown(Entity entity) {
        return data(entity).getIntOr(LIE_COOLDOWN, 0);
    }

    public static void setLieCooldown(Entity entity, int ticks) {
        data(entity).putInt(LIE_COOLDOWN, Math.max(0, ticks));
    }

    /**
     * A granted request to lie down, waiting to be acted on. A sow does not decide to nurse on her
     * own any more: a hungry piglet asks, she says yes or no, and this is the yes - held for a few
     * seconds so the goal that actually lies her down has time to pick it up.
     */
    public static int lieRequest(Entity entity) {
        return data(entity).getIntOr(LIE_REQUEST, 0);
    }

    public static void setLieRequest(Entity entity, int ticks) {
        data(entity).putInt(LIE_REQUEST, Math.max(0, ticks));
    }

    /** How long a piglet has to wait before asking again, whatever the answer was. */
    public static int askCooldown(Entity entity) {
        return data(entity).getIntOr(ASK_COOLDOWN, 0);
    }

    public static void setAskCooldown(Entity entity, int ticks) {
        data(entity).putInt(ASK_COOLDOWN, Math.max(0, ticks));
    }

    // ------------------------------------------------------------------ setup

    /**
     * First contact with an animal that has no BabyNeeds data: everything already in the world is
     * adopted at the stage its vanilla age implies, so adding the mod mid-save does not wipe a farm.
     */
    public static void initializeExisting(Animal animal) {
        GrowthStage stage = animal.isBaby() ? GrowthStage.BABY : GrowthStage.ADULT;
        CompoundTag tag = data(animal);
        tag.putBoolean(INITIALIZED, true);
        setStage(animal, stage);
        // Existing animals start comfortably fed rather than instantly starving on mod install.
        setNutrition(animal, HungerCalculator.MAX_NUTRITION * 0.75);
        setMilk(animal, 0.0);
        setLactationTicks(animal, 0);
    }

    /** A newborn from breeding: hungry, milk-dependent, and bound to the mother that bore it. */
    public static void initializeNewborn(AgeableMob child, Animal mother) {
        CompoundTag tag = data(child);
        tag.putBoolean(INITIALIZED, true);
        setStage(child, GrowthStage.BABY);
        setNutrition(child, HungerCalculator.MAX_NUTRITION * 0.6);
        setMilk(child, 0.0);
        if (mother != null) {
            setMother(child, mother.getUUID());
        }
    }

    // ------------------------------------------------------------------ vanilla age

    /**
     * Keeps the vanilla age in sync with our stage. Negative age makes vanilla render and treat the
     * animal as a baby; a positive age is vanilla's own post-breeding cooldown, which conveniently
     * means "grown but not allowed to breed" - exactly a juvenile. Only ADULT is left free, so a
     * bred cow keeps its normal breeding cooldown.
     */
    public static void applyStageToAge(AgeableMob animal, GrowthStage stage) {
        switch (stage) {
            case BABY, WEANLING -> {
                if (animal.getAge() != BABY_AGE) {
                    animal.setAge(BABY_AGE);
                }
            }
            case JUVENILE -> {
                if (animal.getAge() < JUVENILE_AGE / 2) {
                    animal.setAge(JUVENILE_AGE);
                }
            }
            case ADULT -> {
                if (animal.getAge() < 0) {
                    animal.setAge(0);
                }
            }
        }
        applyStageScale(animal, stage);
    }

    private static final Identifier STAGE_SCALE_ID =
            Identifier.fromNamespaceAndPath(BabyNeeds.MODID, "stage_scale");

    /**
     * Sizes the animal for its stage through vanilla's scale attribute, which moves the model and
     * the hitbox together and reaches the client on its own. Transient, so it is never saved: it
     * is put back each time the animal loads, and a world without the mod has nothing left over.
     */
    public static void applyStageScale(LivingEntity animal, GrowthStage stage) {
        AttributeInstance scale = animal.getAttribute(Attributes.SCALE);
        if (scale == null) return;
        if (stage.renderScale() == 1.0f) {
            scale.removeModifier(STAGE_SCALE_ID);
        } else {
            scale.addOrUpdateTransientModifier(new AttributeModifier(STAGE_SCALE_ID,
                    stage.renderScale() - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    // ------------------------------------------------------------------ environment

    /**
     * In water brown enough to coat a pig. A quarter of {@link MuddyWater#MURK_SATURATION}: about
     * one muddy bank, the point where the water is drawn visibly dirty.
     */
    public static boolean isInMurkyWater(Animal animal) {
        return Config.MUDDY_WATER.get() && animal.isInWater()
                && MuddyWater.mudDensity(animal.level(), animal.blockPosition()) >= MuddyWater.MURK_SATURATION * 0.25;
    }

    /** A pig standing in actual mud is wallowing - the water beside it is never a wallow on its own. */
    public static boolean isInMud(Animal animal) {
        BlockPos at = animal.blockPosition();
        return MuddyWater.isMud(animal.level().getBlockState(at))
                || MuddyWater.isMud(animal.level().getBlockState(at.below()));
    }
}
