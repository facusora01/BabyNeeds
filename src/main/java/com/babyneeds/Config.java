package com.babyneeds;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Every balance number the mod uses. The defaults are tuned for a pasture that comfortably feeds
 * roughly one animal per 25 surface blocks of grass; pack them tighter than that and the pen
 * degrades to coarse dirt, the mothers dry up, and the babies stop growing.
 */
public class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    // ---------------------------------------------------------------- growth

    public static final ForgeConfigSpec.DoubleValue GROWTH_SPEED = BUILDER
            .comment("Global growth speed multiplier. 1.0 = default (a well fed calf reaches adult",
                    "in roughly two and a half in-game days of steady nursing and grazing).",
                    "2.0 = twice as fast, 0.5 = twice as slow.")
            .defineInRange("growth.growthSpeed", 1.0, 0.1, 20.0);

    public static final ForgeConfigSpec.DoubleValue BASE_STAGE_INTAKE = BUILDER
            .comment("Food units a BABY must drink to leave its first stage. Later stages need",
                    "1.6x and 2.2x this amount, because a bigger animal eats more to grow.")
            .defineInRange("growth.baseStageIntake", 60.0, 1.0, 10000.0);

    public static final ForgeConfigSpec.DoubleValue HAND_FEED_GROWTH = BUILDER
            .comment("Share of hand-fed food that counts towards growth. Feeding from the hand is a",
                    "rescue for a hungry animal, not a way to raise one: at 1.0 a stack of wheat took",
                    "a calf to adult in seconds. Nursing and grazing always count in full.")
            .defineInRange("growth.handFeedGrowth", 0.1, 0.0, 1.0);

    // ---------------------------------------------------------------- hunger

    public static final ForgeConfigSpec.DoubleValue HUNGER_DECAY_PER_MINUTE = BUILDER
            .comment("Nutrition (0-100) lost per real minute. An in-game day is 20 real minutes, so",
                    "3.5 empties a full animal in a day and a half of game time - it grazes most",
                    "days and starves if a pen is left without pasture over a weekend. Much lower",
                    "and an animal can go most of a week without eating, which makes the whole",
                    "feeding chain decorative. A lactating mother spends far more than this on top,",
                    "because milk is made out of what she ate.")
            .defineInRange("hunger.decayPerMinute", 3.5, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue GRAZE_THRESHOLD = BUILDER
            .comment("Nutrition below which an animal actively goes looking for grass.")
            .defineInRange("hunger.grazeThreshold", 70.0, 0.0, 100.0);

    public static final ForgeConfigSpec.IntValue STARVATION_GRACE_TICKS = BUILDER
            .comment("Ticks an animal survives at zero nutrition before starvation damage starts.",
                    "6000 = 5 real minutes of grace after it has already run completely empty.")
            .defineInRange("hunger.starvationGraceTicks", 6000, 0, 1000000);

    public static final ForgeConfigSpec.IntValue STARVATION_DEATH_TICKS = BUILDER
            .comment("Ticks at zero nutrition before starvation can kill. Until then it wears an animal",
                    "down to half a heart and stops, so a forgotten day leaves it weak, not dead. 72000",
                    "is three in-game days of going without; on top of the day it takes to get that",
                    "hungry. Once fed, it mends half a heart a minute.")
            .defineInRange("hunger.starvationDeathTicks", 72000, 0, 10000000);

    public static final ForgeConfigSpec.IntValue STARVATION_DAMAGE_INTERVAL = BUILDER
            .comment("Ticks between starvation damage ticks once starving. Rounded to a multiple of 20.")
            .defineInRange("hunger.starvationDamageIntervalTicks", 200, 20, 100000);

    public static final ForgeConfigSpec.DoubleValue STARVATION_DAMAGE = BUILDER
            .comment("Damage per starvation tick.")
            .defineInRange("hunger.starvationDamage", 1.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue FEED_ITEM_NUTRITION = BUILDER
            .comment("Nutrition restored when a player hand-feeds a breeding item (wheat, carrot...).",
                    "Hand feeding is meant as a rescue, not as a replacement for pasture.")
            .defineInRange("hunger.feedItemNutrition", 25.0, 0.0, 100.0);

    // ---------------------------------------------------------------- lactation

    public static final ForgeConfigSpec.DoubleValue MILK_PER_MINUTE = BUILDER
            .comment("Milk units a mother produces per real minute, per baby nursing from her, while",
                    "she is well fed. A sow with a litter of four yields four times this, and burns",
                    "four times the nutrition making it, so a big litter needs real pasture behind it.")
            .defineInRange("milk.milkPerMinute", 7.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue LACTATION_MIN_NUTRITION = BUILDER
            .comment("A mother below this nutrition makes no milk at all. This is the link between",
                    "pasture and calves: a hungry mother's babies starve with her.")
            .defineInRange("milk.minNutrition", 35.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue MILK_NUTRITION_COST = BUILDER
            .comment("Nutrition burnt per unit of milk produced. A nursing mother eats noticeably more.")
            .defineInRange("milk.nutritionCost", 0.8, 0.0, 10.0);

    public static final ForgeConfigSpec.DoubleValue SUCKLE_AMOUNT = BUILDER
            .comment("Milk drawn in one nursing bout, which is also the growth intake the baby gains.")
            .defineInRange("milk.suckleAmount", 12.0, 0.1, 100.0);

    public static final ForgeConfigSpec.IntValue SUCKLE_DURATION_TICKS = BUILDER
            .comment("Ticks the baby must stay latched onto its mother to finish a bout.")
            .defineInRange("milk.suckleDurationTicks", 60, 1, 6000);

    public static final ForgeConfigSpec.IntValue SUCKLE_COOLDOWN_TICKS = BUILDER
            .comment("Ticks before the same baby nurses again (600 = 30 seconds).")
            .defineInRange("milk.suckleCooldownTicks", 600, 0, 100000);

    public static final ForgeConfigSpec.DoubleValue MILK_NUTRITION_VALUE = BUILDER
            .comment("Nutrition a baby gains per unit of milk. Milk is its only food while BABY.")
            .defineInRange("milk.nutritionValue", 2.5, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue PLAYER_BUCKET_MILK_COST = BUILDER
            .comment("Milk a player's bucket takes out of the udder. An empty udder gives no bucket.")
            .defineInRange("milk.playerBucketCost", 34.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue MIN_RATION = BUILDER
            .comment("Milk a baby is guaranteed per bout while the udder is not completely empty, even",
                    "when its siblings drank first. Sized to cover survival, so a litter sharing one",
                    "udder never loses a piglet to its brothers being faster.")
            .defineInRange("milk.minRation", 4.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue MILK_RESERVE_FOR_CHILD = BUILDER
            .comment("Milk kept out of the player's reach per nursing baby, so milking a fresh cow",
                    "cannot starve her calf - and a sow with a litter is protected four times over.")
            .defineInRange("milk.reserveForChild", 20.0, 0.0, 100.0);

    public static final ForgeConfigSpec.IntValue LACTATION_DURATION_TICKS = BUILDER
            .comment("Ticks a mother keeps lactating with no demand before she dries up. Every nursing",
                    "bout and every bucket a player takes refreshes it, so a milked or nursed cow stays",
                    "in milk and one whose calf died stops producing (96000 = 80 real minutes).")
            .defineInRange("milk.lactationDurationTicks", 96000, 20, 10000000);

    public static final ForgeConfigSpec.BooleanValue ALLOW_BOTTLE_FEEDING = BUILDER
            .comment("Allow a player to feed a milk bucket to a BABY or WEANLING as a substitute for",
                    "its mother. Turn off for a harder run where an orphan is simply lost.")
            .define("milk.allowBottleFeeding", true);

    // ---------------------------------------------------------------- nursing behaviour

    public static final ForgeConfigSpec.DoubleValue NURSE_SEARCH_RADIUS = BUILDER
            .comment("How far a baby will walk to find its own mother. It never nurses from another",
                    "female, so a calf separated from its mother by more than this dies.")
            .defineInRange("nursing.searchRadius", 24.0, 1.0, 128.0);

    public static final ForgeConfigSpec.IntValue SOW_LIE_DOWN_TICKS = BUILDER
            .comment("Ticks a sow stays lying down for a nursing bout. Pigs cannot nurse standing up,",
                    "so a litter only feeds when the mother settles.")
            .defineInRange("nursing.sowLieDownTicks", 400, 20, 100000);

    public static final ForgeConfigSpec.IntValue SOW_LIE_COOLDOWN_TICKS = BUILDER
            .comment("Ticks before a sow lies down again after a bout. Kept in step with the babies'",
                    "own nursing cooldown so a litter is never left waiting on the mother.")
            .defineInRange("nursing.sowLieCooldownTicks", 600, 0, 100000);

    public static final ForgeConfigSpec.DoubleValue LIE_DOWN_ACCEPT_CHANCE = BUILDER
            .comment("Odds a sow agrees to lie down when a hungry piglet asks her to, given she has",
                    "the milk and has not just been down. She is not a vending machine: a refusal is",
                    "a normal answer, and the piglet has to come back and ask again.")
            .defineInRange("nursing.lieDownAcceptChance", 0.5, 0.0, 1.0);

    public static final ForgeConfigSpec.DoubleValue LIE_DOWN_MIN_MILK = BUILDER
            .comment("Milk a sow must be carrying before she will bother lying down at all. Below this",
                    "the bout would be over before the litter had drunk anything worth the trouble.")
            .defineInRange("nursing.lieDownMinMilk", 12.0, 0.0, 100.0);

    public static final ForgeConfigSpec.IntValue NURSE_ASK_COOLDOWN_TICKS = BUILDER
            .comment("Ticks a piglet waits before asking its mother again after being turned down.")
            .defineInRange("nursing.askCooldownTicks", 100, 1, 100000);

    public static final ForgeConfigSpec.IntValue LIE_REQUEST_TICKS = BUILDER
            .comment("How long an accepted request stays open. Only needs to outlast the gap between",
                    "two AI ticks, so the sow acts on a yes she has just given.")
            .defineInRange("nursing.lieRequestTicks", 60, 1, 1000);

    // ---------------------------------------------------------------- pasture

    public static final ForgeConfigSpec.BooleanValue PASTURE_DEGRADATION = BUILDER
            .comment("Grazed grass blocks can degrade into coarse dirt, which vanilla grass never",
                    "spreads back onto until a player hoes it. This is what forces rotation instead",
                    "of one permanent pen.")
            .define("pasture.degradation", true);

    public static final ForgeConfigSpec.IntValue PASTURE_RECOVERY_GRACE_TICKS = BUILDER
            .comment("Ticks bare ground is safe after being grazed, no matter how much it is walked",
                    "on. This is the window for grass to creep back if the herd moves on, so a",
                    "rotated pasture never loses soil at all (24000 = one full in-game day).")
            .defineInRange("pasture.recoveryGraceTicks", 24000, 0, 10000000);

    public static final ForgeConfigSpec.IntValue PASTURE_REGROWTH_DELAY_TICKS = BUILDER
            .comment("Ticks grazed ground stays bare before vanilla grass is allowed to creep back",
                    "onto it (24000 = one full in-game day). This is the setting that makes rotation",
                    "mean anything: vanilla regrows turf in a couple of minutes, which is faster than",
                    "the ground can be worn out, so without a delay here soil can never be lost at",
                    "all. 0 hands regrowth back to vanilla and switches pasture wear off in practice.")
            .defineInRange("pasture.regrowthDelayTicks", 24000, 0, 10000000);

    public static final ForgeConfigSpec.IntValue PASTURE_TRAMPLE_THRESHOLD = BUILDER
            .comment("Times an animal must be recorded standing on the same bare block (once per",
                    "second per animal) before that soil can be lost. 60 = a full minute of an animal",
                    "parked on the same spot, or four animals crossing it repeatedly.")
            .defineInRange("pasture.trampleThreshold", 60, 1, 100000);

    public static final ForgeConfigSpec.DoubleValue PASTURE_COMPACT_MAX_CHANCE = BUILDER
            .comment("Chance per recorded trample that badly overworked bare ground turns to coarse",
                    "dirt, once the grace period is over. Scaled down by any grass still left around",
                    "the spot, so damage concentrates where the herd actually crowds.")
            .defineInRange("pasture.compactMaxChance", 0.02, 0.0, 1.0);

    public static final ForgeConfigSpec.IntValue PASTURE_SCAN_RADIUS = BUILDER
            .comment("Radius in blocks used to judge how healthy the pasture around a grazed spot is.")
            .defineInRange("pasture.scanRadius", 3, 1, 8);

    public static final ForgeConfigSpec.IntValue GRAZE_CHEW_TICKS = BUILDER
            .comment("Ticks an animal spends head-down on a block before the mouthful counts.")
            .defineInRange("pasture.grazeChewTicks", 40, 1, 6000);

    // ---------------------------------------------------------------- pigs and mud

    public static final ForgeConfigSpec.DoubleValue ROOT_FOOD_VALUE = BUILDER
            .comment("Nutrition a pig gets from turning over a fresh patch of dry ground. Well below",
                    "a mouthful of grass, because rooting is a living, not a feast: a pig pen keeps",
                    "fewer animals than a pasture the same size unless the farmer brings crops.")
            .defineInRange("pig.rootFoodValue", 9.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue MUD_ROOT_MULTIPLIER = BUILDER
            .comment("How much richer mud is to root than dry ground. 1.6 = a wallow feeds 60% better,",
                    "which is the practical reason to build one, on top of the litters it brings.")
            .defineInRange("pig.mudRootMultiplier", 1.6, 0.0, 10.0);

    public static final ForgeConfigSpec.IntValue MAX_ROOTS_PER_BLOCK = BUILDER
            .comment("How many times a patch can be worked over before it is exhausted. Each root",
                    "yields less than the last, so the third is worth a third of the first.")
            .defineInRange("pig.maxRootsPerBlock", 3, 1, 100);

    public static final ForgeConfigSpec.IntValue ROOT_RECOVERY_TICKS = BUILDER
            .comment("Ticks before an exhausted patch is worth rooting again (24000 = one in-game day).")
            .defineInRange("pig.rootRecoveryTicks", 24000, 20, 10000000);

    public static final ForgeConfigSpec.IntValue ROOT_TICKS = BUILDER
            .comment("Ticks a pig spends nose-down before a mouthful counts.")
            .defineInRange("pig.rootTicks", 50, 1, 6000);

    public static final ForgeConfigSpec.BooleanValue PIGS_EAT_CROPS = BUILDER
            .comment("Pigs eat ripe crops they can reach. Leave the pen door open at your own risk.",
                    "Only mature crops are taken, and they still have to path to them.")
            .define("pig.eatsCrops", true);

    public static final ForgeConfigSpec.DoubleValue CROP_FOOD_VALUE = BUILDER
            .comment("Nutrition from one ripe crop - the best food a pig can find on its own.")
            .defineInRange("pig.cropFoodValue", 28.0, 0.0, 100.0);

    public static final ForgeConfigSpec.BooleanValue PIGS_EAT_SCRAPS = BUILDER
            .comment("Pigs go after food dropped on the ground. This is how a player feeds a herd",
                    "without hand-feeding each animal: throw the harvest over the fence.")
            .define("pig.eatsScraps", true);

    public static final ForgeConfigSpec.DoubleValue SCRAP_NUTRITION_PER_POINT = BUILDER
            .comment("Nutrition per hunger point of food eaten off the ground, so a loaf of bread is",
                    "worth several potatoes and a rotten scrap is worth almost nothing.")
            .defineInRange("pig.scrapNutritionPerPoint", 3.0, 0.0, 50.0);

    public static final ForgeConfigSpec.DoubleValue SCAVENGE_RADIUS = BUILDER
            .comment("How far a pig will go for food lying on the ground.")
            .defineInRange("pig.scavengeRadius", 12.0, 1.0, 64.0);

    public static final ForgeConfigSpec.IntValue SOIL_TO_MUD_TICKS = BUILDER
            .comment("Ticks for dirt, grass or coarse dirt under muddy water to soak through and",
                    "become mud. This is how a wallow beds itself in: every block it converts makes",
                    "the water above silt faster, so a puddle in a dirt hollow turns into a proper",
                    "wallow on its own. Two full in-game days by default: a wallow is something",
                    "a farm grows into, not something that appears over a lunch break.")
            .defineInRange("pig.soilToMudTicks", 48000, 20, 10000000);

    public static final ForgeConfigSpec.BooleanValue MUDDY_WATER = BUILDER
            .comment("The wallow's effect on the water around it: soil under water near mud slowly",
                    "becomes mud itself, a haze drifts through water close to a wallow, and a",
                    "swimmer's vision fogs while their head is under it. Purely presentation and",
                    "player feel - a pig gets the same benefit from plain mud either way.")
            .define("pig.muddyWater", true);

    public static final ForgeConfigSpec.IntValue SIT_CHANCE = BUILDER
            .comment("One in this many chances per tick that a contented pig sits down on its own.",
                    "900 is roughly once every 45 seconds of standing around with nothing to do.")
            .defineInRange("pig.sitChance", 900, 1, 100000);

    public static final ForgeConfigSpec.IntValue SIT_TICKS = BUILDER
            .comment("Base ticks a pig stays sat down; the real duration is randomised around it.")
            .defineInRange("pig.sitTicks", 200, 20, 100000);

    public static final ForgeConfigSpec.IntValue BED_CHANCE = BUILDER
            .comment("One in this many chances per tick that a fed, unbothered cow, sheep or goat lies",
                    "down on its chest. 1200 is roughly once a minute of standing around.")
            .defineInRange("rest.bedChance", 1200, 1, 100000);

    public static final ForgeConfigSpec.IntValue BED_TICKS = BUILDER
            .comment("Base ticks a cow, sheep or goat stays lying down; the real time is randomised",
                    "between half and one and a half times this.")
            .defineInRange("rest.bedTicks", 600, 20, 100000);

    public static final ForgeConfigSpec.IntValue WALLOW_CHANCE = BUILDER
            .comment("One in this many chances per tick that a pig standing in mud lies over and",
                    "starts rolling. Much likelier than sitting: that is what mud is for.")
            .defineInRange("pig.wallowChance", 200, 1, 100000);

    public static final ForgeConfigSpec.IntValue WALLOW_TICKS = BUILDER
            .comment("Ticks a wallowing pig spends rocking in the mud before getting up.")
            .defineInRange("pig.wallowTicks", 160, 20, 100000);

    public static final ForgeConfigSpec.DoubleValue WALLOW_MUD_PER_TICK = BUILDER
            .comment("Coating picked up per tick of rolling, where 1.0 is caked head to trotter.",
                    "0.012 covers a pig in about four seconds of proper wallowing.")
            .defineInRange("pig.wallowMudPerTick", 0.012, 0.0, 1.0);

    public static final ForgeConfigSpec.DoubleValue MUD_DRIES_PER_MINUTE = BUILDER
            .comment("How much of a mud coating dries off per real minute. Standing in clean water",
                    "scrubs it off four times faster.")
            .defineInRange("pig.mudDriesPerMinute", 0.3, 0.0, 10.0);

    public static final ForgeConfigSpec.DoubleValue MUD_LITTER_CHANCE = BUILDER
            .comment("Chance that a sow with access to a mud wallow farrows a litter instead of a",
                    "single piglet. 0.08 = 8%. This is the payoff for building a pig pen with mud in",
                    "it: not fatter pigs, but more of them.")
            .defineInRange("pig.mudLitterChance", 0.08, 0.0, 1.0);

    public static final ForgeConfigSpec.DoubleValue DRY_LITTER_CHANCE = BUILDER
            .comment("Same chance for a sow with no mud anywhere near her. Zero by default, so mud is",
                    "what makes the difference.")
            .defineInRange("pig.dryLitterChance", 0.0, 0.0, 1.0);

    public static final ForgeConfigSpec.IntValue MAX_LITTER_SIZE = BUILDER
            .comment("Largest possible litter, counting the piglet vanilla already made.")
            .defineInRange("pig.maxLitterSize", 4, 1, 16);

    public static final ForgeConfigSpec.DoubleValue LITTER_RARITY_EXPONENT = BUILDER
            .comment("How much rarer each extra piglet is. Higher = big litters rarer. At 3.0 with a",
                    "max of 4, a litter that happens is about 69% twins, 18% triplets, 13% quads.")
            .defineInRange("pig.litterRarityExponent", 3.0, 1.0, 10.0);

    // ---------------------------------------------------------------- chickens

    public static final ForgeConfigSpec.DoubleValue PECK_FOOD_VALUE = BUILDER
            .comment("Nutrition a chicken gets from working over a patch of ground. Small on purpose:",
                    "a chicken lives off what it can find, not off what it can dig up, so a flock",
                    "needs range rather than depth. Unlike a pig, it leaves the grass where it is.")
            .defineInRange("chicken.peckFoodValue", 6.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue PECK_SUCCESS_CHANCE = BUILDER
            .comment("Odds that a peck actually turns up anything. A chicken can feed on ground that",
                    "no other animal here can touch, so what balances it is that most of its pecking",
                    "comes up empty - it works the ground over and over for the few times it finds a",
                    "seed or a grub. A miss costs the patch nothing, so the ground only wears from",
                    "food actually taken out of it.")
            .defineInRange("chicken.peckSuccessChance", 0.30, 0.0, 1.0);

    public static final ForgeConfigSpec.IntValue PECK_TICKS = BUILDER
            .comment("Ticks a chicken spends head-down before a peck counts. Quicker than a pig's",
                    "rooting, and worth much less.")
            .defineInRange("chicken.peckTicks", 30, 1, 6000);

    public static final ForgeConfigSpec.DoubleValue BROWSE_FOOD_VALUE = BUILDER
            .comment("Nutrition a camel gets from browsing a dead bush or nibbling a lone cactus. Biting",
                    "the top off a cactus two or more blocks tall is worth twice this, and the cactus",
                    "grows it back.")
            .defineInRange("camel.browseFoodValue", 10.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue KILL_NUTRITION_PER_HEALTH = BUILDER
            .comment("Nutrition a wolf, cat or axolotl gets from a kill, per point of the prey's maximum",
                    "health. A sheep (8 health) is a good meal at the default; a cod (3) a snack.")
            .defineInRange("hunter.killNutritionPerHealth", 3.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue RABBIT_LITTER_CHANCE = BUILDER
            .comment("Chance that a doe has a litter instead of vanilla's single kit.")
            .defineInRange("rabbit.litterChance", 0.85, 0.0, 1.0);

    public static final ForgeConfigSpec.IntValue RABBIT_MAX_LITTER_SIZE = BUILDER
            .comment("Largest possible litter, counting the kit vanilla already made.")
            .defineInRange("rabbit.maxLitterSize", 5, 1, 16);

    public static final ForgeConfigSpec.DoubleValue RABBIT_LITTER_RARITY_EXPONENT = BUILDER
            .comment("How much rarer each extra kit is. Lower than the pig's, so big litters are common.")
            .defineInRange("rabbit.litterRarityExponent", 1.5, 0.1, 10.0);

    public static final ForgeConfigSpec.DoubleValue BROOD_CHANCE = BUILDER
            .comment("Chance that the egg a grown hen is about to lay becomes a clutch she sits on",
                    "instead, hatching chicks that are hers and follow her. 0 turns brooding off.")
            .defineInRange("chicken.broodChance", 0.15, 0.0, 1.0);

    public static final ForgeConfigSpec.IntValue BROOD_TICKS = BUILDER
            .comment("Ticks a broody hen sits before her clutch hatches. 6000 is five minutes.")
            .defineInRange("chicken.broodTicks", 6000, 20, 1000000);

    public static final ForgeConfigSpec.IntValue BROOD_MAX_NEARBY = BUILDER
            .comment("A hen with this many chickens or more within 16 blocks (herself included) lays",
                    "as usual and never goes broody, so a yard of hens does not breed itself into lag.")
            .defineInRange("chicken.broodMaxNearby", 12, 1, 1000);

    public static final ForgeConfigSpec.IntValue CLUTCH_MIN = BUILDER
            .comment("Fewest chicks a clutch hatches.")
            .defineInRange("chicken.clutchMin", 1, 1, 16);

    public static final ForgeConfigSpec.IntValue CLUTCH_MAX = BUILDER
            .comment("Most chicks a clutch hatches.")
            .defineInRange("chicken.clutchMax", 3, 1, 16);

    public static final ForgeConfigSpec.IntValue DUST_BATH_CHANCE = BUILDER
            .comment("One in this many chances per tick that a fed chicken on dry, loose ground (sand,",
                    "dirt, coarse or grazed dirt) settles into a dust bath.")
            .defineInRange("chicken.dustBathChance", 1200, 1, 100000);

    public static final ForgeConfigSpec.IntValue DUST_BATH_TICKS = BUILDER
            .comment("Base ticks a dust bath lasts; the real time is randomised between half and one",
                    "and a half times this.")
            .defineInRange("chicken.dustBathTicks", 160, 20, 100000);

    public static final ForgeConfigSpec.BooleanValue RESTRICT_EGGS_TO_ADULTS = BUILDER
            .comment("Only grown hens lay eggs. Vanilla lays on a timer the moment a chick stops",
                    "being a baby, which would hand a player eggs from a juvenile - the one stage",
                    "that is meant to look grown and not be.")
            .define("chicken.restrictEggsToAdults", true);

    // ---------------------------------------------------------------- carcass condition

    public static final ForgeConfigSpec.BooleanValue CONDITION_AFFECTS_DROPS = BUILDER
            .comment("Scale what an animal drops by the condition it died in. A starved carcass is",
                    "skin and bone and cannot yield the meat and hide of a well fed one.")
            .define("loot.conditionAffectsDrops", true);

    public static final ForgeConfigSpec.DoubleValue STARVED_DROP_MULTIPLIER = BUILDER
            .comment("What the worst carcass yields, as a fraction of normal. 0.25 = a quarter.",
                    "An animal that starved to death always lands exactly here. Fractions are settled",
                    "by a roll, so a single hide at 0.25 is a 25% chance of a hide, not a guaranteed",
                    "nothing.")
            .defineInRange("loot.starvedDropMultiplier", 0.25, 0.0, 1.0);

    public static final ForgeConfigSpec.DoubleValue FULL_CONDITION_NUTRITION = BUILDER
            .comment("Nutrition at which a carcass is in full condition and drops normally. Below it",
                    "the yield slides towards starvedDropMultiplier, so butchering a hungry herd is",
                    "already a loss before anything actually dies of hunger.")
            .defineInRange("loot.fullConditionNutrition", 50.0, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue JUVENILE_YIELD = BUILDER
            .comment("What an adolescent carcass yields against a full grown one. 0.45 = a bit under",
                    "half. An adolescent is a smaller animal; without this it dropped exactly as much",
                    "as an adult and the optimal play was to slaughter everything one stage early.",
                    "This multiplies with condition, so a half-grown animal that starved is the worst",
                    "of both. Babies and weanlings drop nothing at all (vanilla's own rule).")
            .defineInRange("loot.juvenileYield", 0.45, 0.0, 1.0);

    public static final ForgeConfigSpec.DoubleValue SIT_HEAD_PITCH = BUILDER
            .comment("Extra pitch on the head while sitting, in radians, on top of wherever the animal",
                    "is already looking. Negative lifts the snout.")
            .defineInRange("animation.sitHeadPitch", 0.15, -1.5, 1.5);

    public static final ForgeConfigSpec.DoubleValue SIT_HEAD_SHIFT = BUILDER
            .comment("How far the head slides forwards (negative) or backwards (positive).")
            .defineInRange("animation.sitHeadShift", 1.3, -8.0, 8.0);

    public static final ForgeConfigSpec.DoubleValue SIT_FRONT_FOLD = BUILDER
            .comment("Rotation of the front legs, in radians. Zero leaves them straight and planted,",
                    "which is usually what holds the chest up; a little positive leans them back under",
                    "a pig that is sitting well onto its rump.")
            .defineInRange("animation.sitFrontFold", -0.25, -2.0, 2.0);

    public static final ForgeConfigSpec.DoubleValue SIT_FRONT_DROP = BUILDER
            .comment("How far the front leg pivots move down.")
            .defineInRange("animation.sitFrontDrop", -0.3, -8.0, 8.0);

    public static final ForgeConfigSpec.DoubleValue SIT_FRONT_SHIFT = BUILDER
            .comment("How far the front legs slide forwards (negative) or backwards (positive).")
            .defineInRange("animation.sitFrontShift", 0.3, -8.0, 8.0);

    public static final ForgeConfigSpec.DoubleValue LIE_FRONT_FOLD = BUILDER
            .comment("Rotation of the front legs while lying down or wallowing, in radians. Negative",
                    "reaches them out ahead of the chest. Kept apart from the hind pair because an",
                    "animal on its side does not hold all four the same way: the front reach forward",
                    "and the hind trail behind, and one shared number can only ever do one of those.")
            .defineInRange("animation.lieFrontFold", -0.70, -2.0, 2.0);

    public static final ForgeConfigSpec.DoubleValue LIE_HIND_FOLD = BUILDER
            .comment("Rotation of the hind legs while lying down or wallowing, in radians. Positive",
                    "throws them out behind the rump, which is how a pig on its flank actually lies.")
            .defineInRange("animation.lieHindFold", 0.55, -2.0, 2.0);

    public static final ForgeConfigSpec.DoubleValue LIE_TOP_LEG_DROOP = BUILDER
            .comment("Extra downward lean, in radians, on the two legs left facing the sky once the",
                    "animal is over on its flank. Nothing holds those two up, so they hang towards",
                    "the ground; without this they stick straight out sideways and the whole pose",
                    "reads as a stiff toy rather than an animal that has flopped down.")
            .defineInRange("animation.lieTopLegDroop", 1.05, -1.5, 1.5);

    public static final ForgeConfigSpec.DoubleValue LIE_LEG_SPLAY = BUILDER
            .comment("How far the legs open away from each other while stretched out, in radians.",
                    "A little stops them reading as one flat plank of pig.")
            .defineInRange("animation.lieLegSplay", 0.60, -1.0, 1.0);

    public static final ForgeConfigSpec.DoubleValue LIE_ANGLE = BUILDER
            .comment("How far an animal rolls onto its flank when it lies down, in degrees. 90 is",
                    "flat on its side, which is what a nursing sow needs to be so her litter can",
                    "reach her. This is lying only - a wallowing animal rolls right through upright",
                    "and past it, and takes its angle from wallowRollAngle instead.")
            .defineInRange("animation.lieAngle", 96.0, 0.0, 180.0);

    public static final ForgeConfigSpec.DoubleValue LIE_LIFT = BUILDER
            .comment("How far the body rises as it rolls, in blocks. This one follows from the",
                    "geometry rather than from taste: rolling a quarter turn about the ground line",
                    "carries the flank half the animal's width below the floor, so the lift has to",
                    "put exactly that back. A pig is 0.9 wide, hence 0.45. Too much and it hovers.")
            .defineInRange("animation.lieLift", 0.38, -1.0, 1.0);

    public static final ForgeConfigSpec.DoubleValue LIE_SECONDS = BUILDER
            .comment("Seconds a full lie-down takes. The client eases across this on its own, so the",
                    "whole animation still costs exactly one packet.")
            .defineInRange("animation.lieSeconds", 1.75, 0.1, 10.0);

    public static final ForgeConfigSpec.DoubleValue WALLOW_ROLL_ANGLE = BUILDER
            .comment("How far a wallowing animal rolls to each side, in degrees. 90 puts it flat on",
                    "one flank, then back through upright onto the other. Bigger values roll it onto",
                    "its back and past it; 270 read as a full turn too many in game.")
            .defineInRange("animation.wallowRollAngle", 90.0, 0.0, 720.0);

    public static final ForgeConfigSpec.DoubleValue WALLOW_ROLL_SPEED = BUILDER
            .comment("How fast it rolls, in radians per second of the swing from one side to the",
                    "other. Slower than a rock, because it is covering a lot more turn.")
            .defineInRange("animation.wallowRollSpeed", 0.9, 0.05, 10.0);

    public static final ForgeConfigSpec.DoubleValue WALLOW_ROLL_RADIUS = BUILDER
            .comment("How far the animal travels sideways per radian it turns, in blocks - its own",
                    "radius, in other words, because that is what a body rolling on the ground",
                    "covers. Zero makes it spin on the spot; a negative value rolls it the other way",
                    "if the travel comes out backwards.")
            .defineInRange("animation.wallowRollRadius", -0.45, -2.0, 2.0);

    public static final ForgeConfigSpec.DoubleValue WALLOW_ROLL_HEIGHT = BUILDER
            .comment("Height of the axis a rolling animal turns about, in blocks above its feet. A",
                    "body rolling on the ground turns about its own middle, a radius up; turning it",
                    "about its feet instead makes it swing like a pendulum, and anything past a",
                    "quarter turn swings it underground.")
            .defineInRange("animation.wallowRollHeight", 0.45, 0.0, 2.0);

    public static final ForgeConfigSpec.DoubleValue WALLOW_SINK = BUILDER
            .comment("How far a wallowing animal settles into the mud, in blocks. About a fifth of",
                    "the animal is the mark: enough to read as being in the wallow rather than on",
                    "top of it, without burying the pig.")
            .defineInRange("animation.wallowSink", 0.18, 0.0, 0.8);

    // ---------------------------------------------------------------- motherhood

    public static final ForgeConfigSpec.BooleanValue ALLOW_ADOPTION = BUILDER
            .comment("An orphan that trails after a grown animal of its own kind may be taken on by",
                    "it. A foster mother comes into milk for it despite never having given birth.")
            .define("motherhood.allowAdoption", true);

    public static final ForgeConfigSpec.DoubleValue ADOPTION_CHANCE = BUILDER
            .comment("Chance that a given adult accepts a given orphan. The answer stands for a while",
                    "either way, so an orphan cannot re-roll the same cow once a second.")
            .defineInRange("motherhood.adoptionChance", 0.5, 0.0, 1.0);

    public static final ForgeConfigSpec.IntValue ADOPTION_RETRY_TICKS = BUILDER
            .comment("Ticks before a refused orphan tries its luck again (6000 = five real minutes).")
            .defineInRange("motherhood.adoptionRetryTicks", 6000, 20, 1000000);

    public static final ForgeConfigSpec.DoubleValue REJECTION_DAMAGE = BUILDER
            .comment("Damage from the headbutt an adult gives an orphan it will not take on. Meant to",
                    "teach rather than to kill.")
            .defineInRange("motherhood.rejectionDamage", 1.0, 0.0, 20.0);

    public static final ForgeConfigSpec.DoubleValue REJECTION_KNOCKBACK = BUILDER
            .comment("How hard that headbutt sends the orphan away.")
            .defineInRange("motherhood.rejectionKnockback", 0.6, 0.0, 5.0);

    public static final ForgeConfigSpec.IntValue HEADBUTT_DIP_TICKS = BUILDER
            .comment("Ticks the adult holds its head down for the butt. Short: the whole gesture is a",
                    "dip and a snap back up.")
            .defineInRange("motherhood.headbuttDipTicks", 8, 1, 200);

    public static final ForgeConfigSpec.BooleanValue MOTHERS_DEFEND_BABIES = BUILDER
            .comment("A mother goes after whoever hurts her baby. She is a farm animal, so this is a",
                    "shove rather than a real threat, but she will not stand and watch.")
            .define("motherhood.defendBabies", true);

    public static final ForgeConfigSpec.DoubleValue DEFEND_SPEED = BUILDER
            .comment("Movement multiplier while charging whoever hurt her baby. A cow that ambles",
                    "over at walking pace is an escort, not a defence: 1.9 is a run.")
            .defineInRange("motherhood.defendSpeed", 1.9, 0.5, 5.0);

    public static final ForgeConfigSpec.DoubleValue RAM_CHANCE_NEAR = BUILDER
            .comment("Chance a defending cow rams rather than simply chasing (a goat is half as likely",
                    "again, and hits harder). Measured when the target is as",
                    "close as she will bother charging from. A ram is a run-up: standing on top of",
                    "someone there is nothing to run, so she mostly shoves instead.")
            .defineInRange("motherhood.ramChanceNear", 0.08, 0.0, 1.0);

    public static final ForgeConfigSpec.DoubleValue RAM_CHANCE_FAR = BUILDER
            .comment("The same chance at the far edge of her range, where distance is exactly what",
                    "the move is for. The odds climb between the two, so backing away from a cow",
                    "whose calf you just hit is the worst thing you can do. Halfway across her range",
                    "these defaults come out at about a third, which is where the flat number was.")
            .defineInRange("motherhood.ramChanceFar", 0.55, 0.0, 1.0);

    public static final ForgeConfigSpec.DoubleValue RAM_KNOCKBACK = BUILDER
            .comment("How far the impact throws whoever it catches.")
            .defineInRange("motherhood.ramKnockback", 1.6, 0.0, 10.0);

    public static final ForgeConfigSpec.DoubleValue RAM_DAMAGE = BUILDER
            .comment("Damage from a connected ram, on top of the knockback.")
            .defineInRange("motherhood.ramDamage", 3.0, 0.0, 40.0);

    public static final ForgeConfigSpec.DoubleValue RAM_SPEED = BUILDER
            .comment("How fast she covers the ground mid-charge. This is raw movement, not a walking",
                    "speed multiplier: the charge does not steer once it has been committed to.")
            .defineInRange("motherhood.ramSpeed", 0.62, 0.1, 3.0);

    public static final ForgeConfigSpec.IntValue RAM_COOLDOWN_TICKS = BUILDER
            .comment("Ticks before she can line up another ram, win or miss.")
            .defineInRange("motherhood.ramCooldownTicks", 100, 20, 100000);

    public static final ForgeConfigSpec.DoubleValue FEED_NUTRITION_PER_POINT = BUILDER
            .comment("Nutrition an animal gains per hunger point of food hand-fed to it that is not",
                    "one of its vanilla breeding items. Feeding is feeding: anything edible feeds it,",
                    "and food that carries effects gives it those too - a golden apple is a golden",
                    "apple. What it does NOT do is breed the animal or make it follow you, because",
                    "that is vanilla's rule and it stays vanilla's rule.")
            .defineInRange("hunger.feedNutritionPerPoint", 3.0, 0.0, 50.0);

    public static final ForgeConfigSpec.DoubleValue DEFEND_RADIUS = BUILDER
            .comment("How far a mother will carry a grudge before she gives up and goes back to grazing.")
            .defineInRange("motherhood.defendRadius", 16.0, 1.0, 64.0);

    public static final ForgeConfigSpec.IntValue FEAR_TICKS = BUILDER
            .comment("Ticks an animal stays wary of food after it, or one of its kind close by, is hit",
                    "by a player: it will not come for food in anyone's hand. 0 turns it off, and with",
                    "it the herd running off with the one that was hit.")
            .defineInRange("motherhood.fearTicks", 1200, 0, 100000);

    public static final ForgeConfigSpec.IntValue DEFEND_TICKS = BUILDER
            .comment("Ticks she stays angry after the last time her baby was hurt (200 = ten seconds).")
            .defineInRange("motherhood.defendTicks", 200, 20, 100000);

    // ---------------------------------------------------------------- animation tuning

    // The sitting pose, in model units and radians. The defaults are derived from the pig's own
    // geometry rather than picked by eye - see SittingPigModel for the working - but a pose is
    // ultimately something you look at, so they are read live: edit the file with the game running
    // and the pig changes shape under you.

    public static final ForgeConfigSpec.DoubleValue SIT_TILT = BUILDER
            .comment("Tilt of the trunk when sitting, in radians. Negative drops the rump and lifts",
                    "the chest, which is what sitting is. The default of -0.38 is asin(6/16): the",
                    "rump has six units to fall to reach the ground, over the sixteen between the",
                    "chest and the tail.")
            .defineInRange("animation.sitTilt", -0.73, -1.5, 1.5);

    public static final ForgeConfigSpec.DoubleValue SIT_ANCHOR_FORWARD = BUILDER
            .comment("How far forward of the body's pivot the point that holds still sits. A pig sits",
                    "by pivoting about its chest, not its neck - and the body's own pivot is up at",
                    "neck height, which is why rotating it alone drives the snout into the ground.",
                    "10 puts this at the front of the trunk, above the front legs.")
            .defineInRange("animation.sitAnchorForward", 5.5, 0.0, 24.0);

    public static final ForgeConfigSpec.DoubleValue SIT_ANCHOR_BELOW = BUILDER
            .comment("How far below the pivot that same point sits. 7 puts it at the underside of the",
                    "trunk, where the chest meets the top of the front legs - the part of a sitting",
                    "animal that genuinely does not move.")
            .defineInRange("animation.sitAnchorBelow", 6.0, 0.0, 24.0);

    public static final ForgeConfigSpec.DoubleValue SIT_HEAD_DROP = BUILDER
            .comment("How far the head follows the chest. The head is a sibling of the body rather",
                    "than a child, so it holds still on its own; with the chest anchored it should",
                    "barely need to move at all.")
            .defineInRange("animation.sitHeadDrop", 0.3, -8.0, 8.0);

    public static final ForgeConfigSpec.DoubleValue SIT_HIND_FOLD = BUILDER
            .comment("Rotation of the hind legs, in radians. Negative swings the trotters forwards",
                    "under the animal; -1.5 lays them almost flat along the ground, which is the",
                    "shape a sitting pig makes.")
            .defineInRange("animation.sitHindFold", -1.55, -2.0, 2.0);

    public static final ForgeConfigSpec.DoubleValue SIT_HIND_DROP = BUILDER
            .comment("How far the hind leg pivots move down. A leg folded flat no longer reaches the",
                    "six units below its pivot that it does standing, so without this the trotters",
                    "hang in the air; 4 puts a horizontal leg on the floor.")
            .defineInRange("animation.sitHindDrop", 4.0, -8.0, 8.0);

    public static final ForgeConfigSpec.DoubleValue SIT_HIND_SHIFT = BUILDER
            .comment("How far the hind legs slide forwards (negative) or backwards (positive).")
            .defineInRange("animation.sitHindShift", -3.8, -8.0, 8.0);

    public static final ForgeConfigSpec.DoubleValue PAW_LIFT = BUILDER
            .comment("How far a cow swings her front hoof forward and up while pawing before a charge,",
                    "in radians. A leg is one straight box, so swinging it forward is what lifts it.")
            .defineInRange("animation.pawLift", 0.7, 0.0, 1.5);

    public static final ForgeConfigSpec.DoubleValue PAW_SCRAPE = BUILDER
            .comment("How far back past upright the hoof rakes the ground, in radians. Past about 0.25",
                    "the hoof visibly sinks into the dirt.")
            .defineInRange("animation.pawScrape", 0.2, 0.0, 1.0);

    public static final ForgeConfigSpec.DoubleValue PAW_HEAD_DROP = BUILDER
            .comment("How far a pawing cow lowers her head, in radians.")
            .defineInRange("animation.pawHeadDrop", 0.45, 0.0, 1.2);

    // ---------------------------------------------------------------- misc

    public static final ForgeConfigSpec.BooleanValue SHOW_STATUS_ON_SNEAK = BUILDER
            .comment("Sneak and right-click an animal with an empty hand to read its stage, nutrition",
                    "and milk in chat.")
            .define("misc.showStatusOnSneak", true);

    public static final ForgeConfigSpec.BooleanValue RESTRICT_PRODUCE_TO_ADULTS = BUILDER
            .comment("Block milking and shearing of animals that are not ADULT yet.")
            .define("misc.restrictProduceToAdults", true);

    public static final ForgeConfigSpec.BooleanValue UNINSTALL_MODE = BUILDER
            .comment("Set to true before removing the mod: BabyNeeds stops applying its systems and",
                    "strips its data from every animal as its chunk loads, returning them to vanilla",
                    "ages. Let the world run, visit your farms, then remove the jar.")
            .define("misc.uninstallMode", false);

    static final ForgeConfigSpec SPEC = BUILDER.build();
}
