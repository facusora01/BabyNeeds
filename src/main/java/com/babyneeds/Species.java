package com.babyneeds;

/**
 * Per-species traits. Kept free of Minecraft types so the balance numbers can be unit tested;
 * {@link AnimalState} maps a live entity onto one of these.
 */
public enum Species {
    //      key       hunger  milk   lie   graze  grass  omni   lact  chick
    //                rate    rate   down  radius food   vore   ates  feeds
    COW   ("cow",     1.00,   1.00,  false, 12,   22.0,  false, true,  false),
    SHEEP ("sheep",   0.85,   0.80,  false, 10,   20.0,  false, true,  false),
    // A sow physically cannot nurse standing up: the piglets can only reach the teats when she
    // lies down, so a litter feeds in bouts instead of whenever a piglet feels like it.
    PIG   ("pig",     1.15,   0.90,  true,  10,   18.0,  true,  true,  false),
    GOAT  ("goat",    0.90,   0.75,  false, 14,   20.0,  false, true,  false),
    // The one bird, and the one animal here that is not a mammal - which changes more than it
    // sounds like. There is no udder, so there is no milk, no nursing, no lactation drain on the
    // mother and nothing for an orphan to be adopted for. A chick that loses its hen is an
    // inconvenience, not a death sentence, because it feeds itself from the moment it hatches.
    // Grass food value is zero because a chicken never grazes a block: it pecks, which is its own
    // goal with its own yield.
    CHICKEN("chicken", 1.05,  0.00,  false,  8,    0.0,  false, false, true),
    // Horse, donkey and mule: one foal, a big grazer that ranges far for grass.
    HORSE ("horse",   1.10,   0.90,  false, 16,   22.0,  false, true,  false),
    LLAMA ("llama",   0.90,   0.80,  false, 12,   20.0,  false, true,  false),
    // A doe nurses a whole litter on very little milk each and the kits are on grass early, so the
    // udder is small and the appetite, for a small animal, is large.
    RABBIT("rabbit",  1.25,   0.45,  false,  8,   16.0,  false, true,  false),
    // Built for the desert: slow to go hungry, and browses where there is no grass (Diet.BROWSER).
    CAMEL ("camel",   0.50,   0.85,  false, 16,   22.0,  false, true,  false),
    // The two carnivores. Pups and kittens nurse; grown ones eat meat or fish, hunt and scavenge.
    WOLF  ("wolf",    1.00,   0.80,  false, 16,    0.0,  false, true,  false),
    CAT   ("cat",     0.90,   0.60,  false, 10,    0.0,  false, true,  false),
    // Born from eggs and on their own from the first day: no milk, no nursing.
    AXOLOTL("axolotl", 0.60,  0.00,  false, 10,    0.0,  false, false, true),
    TURTLE("turtle",  0.40,   0.00,  false, 12,    0.0,  false, false, true),
    // Third batch. The fox and the polar bear are hunters like the wolf; the polar bear never breeds
    // in vanilla, so its cubs only ever come with the world and are given to the nearest she-bear
    // (Motherhood.tickOrphan). The panda lives on bamboo. The frog is only ever an adult here: its
    // young is a tadpole, a fish to the game, which has no stages and no mother.
    FOX   ("fox",     1.05,   0.70,  false, 12,    0.0,  false, true,  false),
    PANDA ("panda",   1.20,   0.80,  false, 12,    0.0,  false, true,  false),
    POLAR_BEAR("polar_bear", 0.80, 0.90, false, 16, 0.0, false, true,  false),
    FROG  ("frog",    0.30,   0.00,  false, 10,    0.0,  false, false, true);

    /** How an animal of this kind feeds itself, which decides the feeding goal it gets. */
    public enum Diet {
        /** Crops pasture: cows, sheep, goats, horses, llamas, rabbits. */
        GRAZER,
        /** The camel: grazes where there is grass and browses dead bushes and cactus where there is not. */
        BROWSER,
        /** The pig: roots, forages and takes scraps. */
        ROOTER,
        /** The chicken: pecks without taking the turf. */
        PECKER,
        /** Wolf, cat, axolotl, fox, polar bear, frog: lives on what it kills and, on land, on meat or fish lying about. */
        HUNTER,
        /** The turtle: grazes seagrass. */
        SEAGRASS,
        /** The panda: bamboo, off the ground and off the stalk. */
        BAMBOO
    }

    private final String key;
    private final double hungerRate;
    private final double milkRate;
    private final boolean nursesLyingDown;
    private final int grazeRadius;
    private final double grassFoodValue;
    private final boolean omnivore;
    private final boolean lactates;
    private final boolean babyEatsSolids;

    Species(String key, double hungerRate, double milkRate, boolean nursesLyingDown,
            int grazeRadius, double grassFoodValue, boolean omnivore,
            boolean lactates, boolean babyEatsSolids) {
        this.key = key;
        this.hungerRate = hungerRate;
        this.milkRate = milkRate;
        this.nursesLyingDown = nursesLyingDown;
        this.grazeRadius = grazeRadius;
        this.grassFoodValue = grassFoodValue;
        this.omnivore = omnivore;
        this.lactates = lactates;
        this.babyEatsSolids = babyEatsSolids;
    }

    /**
     * Whether mothers of this species make milk at all. Everything downstream of an udder hangs off
     * this: nursing, bottle feeding, the nutrition a mother spends on production, and adoption -
     * which exists so an orphan can find a new source of milk and is meaningless without one.
     */
    public boolean lactates() {
        return lactates;
    }

    /**
     * Whether a newborn of this species can already feed itself. A calf cannot: it has no rumen yet
     * and grass would kill it, which is what makes losing its mother fatal. A chick can, and does,
     * within minutes of hatching.
     */
    public boolean babyEatsSolids() {
        return babyEatsSolids;
    }

    /**
     * Whether this animal eats anything edible or only what vanilla feeds it. The pig is the mod's
     * one omnivore - it roots, it raids the vegetable patch and it takes scraps off the ground -
     * and a cow is not a pig: a herbivore keeps vanilla's diet exactly, wheat and nothing else.
     */
    public boolean omnivore() {
        return omnivore;
    }

    /**
     * How far, in blocks, the whole animal sinks when it lies down on its chest. A cow or a sheep
     * folds its 12-unit legs flat under it ({@link LegFold}), four units thick, so it sinks the other
     * 10 and rests on them, plus one more for the tip onto its flank; a goat's folded legs vanish
     * into its body and it sinks the 4 that showed below its coat; a hen's 5 units of leg simply
     * go. Zero for an animal that does not rest that way. For an adult: see
     * {@link #beddedDepth(boolean)} for a baby.
     */
    public double beddedDepth() {
        return switch (this) {
            case COW, SHEEP -> 11.0 / 16.0;
            case GOAT -> 4.0 / 16.0;
            // Five units of leg under a hen: down on a clutch or in a dust bath, they vanish.
            case CHICKEN -> 5.0 / 16.0;
            // Eleven units of leg under a horse's belly, twelve under a llama's.
            case HORSE -> 11.0 / 16.0;
            case LLAMA -> 12.0 / 16.0;
            // The pig sits and lies on its flank; a rabbit's model already crouches; the camel, the
            // wolf and the cat lie down by vanilla's own means; the axolotl and the turtle do not.
            // The fox, the panda and the polar bear sit and sleep by vanilla's own means too.
            case PIG, RABBIT, CAMEL, WOLF, CAT, AXOLOTL, TURTLE, FOX, PANDA, POLAR_BEAR, FROG -> 0.0;
        };
    }

    /**
     * {@link #beddedDepth()} for an adult or a baby. Most babies are their parent at half size, so
     * half the depth; the foal and the young llama are not. A foal stands on legs far longer for its
     * body, its belly about nine units (with the horse renderer's 1.1 scale) off the ground; a young
     * llama's are short, its belly three units up. Sunk by those, each rests its belly on the ground
     * with its folded legs out of sight beneath, as the adults do.
     */
    public double beddedDepth(boolean baby) {
        if (!baby) return beddedDepth();
        return switch (this) {
            case HORSE -> 9.0 / 16.0;
            case LLAMA -> 3.0 / 16.0;
            default -> beddedDepth() / 2.0;
        };
    }

    public Diet diet() {
        return switch (this) {
            case PIG -> Diet.ROOTER;
            case CHICKEN -> Diet.PECKER;
            case WOLF, CAT, AXOLOTL, FOX, POLAR_BEAR, FROG -> Diet.HUNTER;
            case PANDA -> Diet.BAMBOO;
            case TURTLE -> Diet.SEAGRASS;
            case CAMEL -> Diet.BROWSER;
            default -> Diet.GRAZER;
        };
    }

    /**
     * Whether a mother of this kind turns on whoever hurts her young. A doe rabbit does not: she is
     * prey, and the right answer to a threat is to run, which her vanilla panic already does.
     */
    public boolean defends() {
        return switch (this) {
            // Prey, a camel that would rather sit on you, a cat, and the cold-blooded two.
            // The frog has no young to defend: its tadpoles are on their own.
            case RABBIT, CAMEL, CAT, AXOLOTL, TURTLE, FROG -> false;
            default -> true;
        };
    }

    /** Whether it rests lying on its chest. */
    public boolean beds() {
        return beddedDepth() > 0.0;
    }

    public String key() {
        return key;
    }

    /** Multiplier on the configured hunger decay. Pigs burn through food fastest. */
    public double hungerRate() {
        return hungerRate;
    }

    /** Multiplier on the configured milk production rate. */
    public double milkRate() {
        return milkRate;
    }

    public boolean nursesLyingDown() {
        return nursesLyingDown;
    }

    public int grazeRadius() {
        return grazeRadius;
    }

    public double grassFoodValue() {
        return grassFoodValue;
    }

    public static Species byKey(String key) {
        for (Species s : values()) {
            if (s.key.equals(key)) return s;
        }
        return COW;
    }
}
