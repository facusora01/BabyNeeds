# BabyNeeds

Minecraft Forge mod (1.20.1) that replaces the vanilla "baby turns into an adult on a timer" rule
with the real thing: a newborn depends on its mother, its mother depends on the pasture, and the
pasture depends on how many animals you crammed into it.

Supported species in this version: **cow (and mooshroom), sheep, pig, goat, chicken, horse (and
donkey and mule), llama, rabbit, camel, wolf, cat, axolotl, turtle, fox, panda, polar bear, frog**.

## The idea

Vanilla growth is a countdown that runs whether or not the animal ever eats. BabyNeeds makes
growth a consequence of food, and food a consequence of land:

```
grass  ->  mother's nutrition  ->  milk  ->  the baby grows
  ^                                            |
  |                                            v
overgrazing degrades the pasture        no milk = it stops growing, then starves
```

## Four life stages

| Stage | Diet | Body | Breeds |
|---|---|---|---|
| **Baby** | milk only | baby model, extra small | no |
| **Weanling** | milk + grass | baby model, near full baby size | no |
| **Juvenile** | grass | adult model at 80% | no |
| **Adult** | grass | full size | yes |

A stage is left once the animal has eaten the intake that stage requires. An underfed calf simply
stays a calf: there is no timer that saves it. What paces growth is how fast an animal can really be
fed: the udder, the nursing cooldown and how fast grass grows back. Food from your hand is a rescue,
not a shortcut: an animal that is full turns it down, and only a tenth of it counts towards growing
(`growth.handFeedGrowth`), so a stack of wheat no longer takes a calf to adult in seconds.

The vanilla age field is not storage here, it is an output. Baby stages pin a negative age (so
vanilla renders and treats the animal as a baby), a juvenile is pinned to a positive age (vanilla's
own breeding cooldown, which conveniently means "grown but not breeding"), and only adults are left
alone so normal breeding cooldowns still work.

## Nursing

- The **baby walks to its mother**, latches on, and only then gets fed. She never goes to it.
- It nurses from **its own mother only** - the parent that bore it, recorded at birth. A calf
  separated from her by more than the search radius will not find another cow to drink from.
- A **sow must lie down**. Piglets cannot reach the teats of a standing pig, so a litter feeds in
  bouts, when the mother settles, and only if she has milk to give.
- Milk is manufactured out of the mother's own nutrition. Below the lactation threshold she makes
  none at all, and a mother with no demand (no nursing baby, no one milking her) dries up.
- **A whole litter feeds off one udder.** Yield and capacity scale with the number of babies
  nursing from her, so a sow with four piglets makes four times what a cow with one calf does, and
  no bout may take more than its even share of what is in there - with a guaranteed floor per bout
  on top, so the last piglet to reach her is never the one that starves. The cost is hers: four
  piglets means four times the nutrition burnt, so a big litter needs real pasture behind it.
- Players share the udder: a bucket takes real milk out of it, and milk is held back while a baby
  still nurses, so you cannot milk a fresh cow dry and starve her calf.
- Bottle feeding a milk bucket to an orphan is allowed by default (`milk.allowBottleFeeding`), but
  only while it is a newborn. A weanling learns to graze beside its mother, and a bucket would let it
  skip exactly the stage the mod exists to make matter.

## Pasture and rotation

Animals graze for themselves. What they walk to follows two rules: **whatever is under their feet
first** - it needs no pathfinding and cannot fail, so a crowded pen keeps feeding its herd until the
pen itself is bare - and otherwise the nearest grass they can actually *reach*, verified with the
navigator's own A* before it is chosen. An animal never fixates on grass beyond the fence, or on a
tuft its herdmates are stood on, and starve staring at it.

Every mouthful strips the sward: whether they crop the turf
directly or pull up a tuft of loose grass, the block underneath is left as **bare dirt** and its
recovery clock starts. A herd standing in a pen visibly eats it down to soil.

Grass does not creep back onto that dirt within seconds, as it would in vanilla. It stays bare for the
recovery window and only then does vanilla's spread take it back at its usual pace.

Grazing never ruins soil on its own. Ground is only lost when it stays bare well past the recovery
window (a full in-game day by default) **and** keeps being trampled by the herd standing on it.
Only then can it compact into **coarse dirt**, which vanilla grass never spreads back onto. There are
two ways back: a player hoes it, or a pig roots through it. A single rooting loosens it, and it comes up
as freshly grazed dirt on a new recovery clock, so a pig pen moved onto a worn-out feedlot readies it
for grass again.

That split is the whole design: a pasture the animals leave alone for a while always grows back, so
rotating a herd - or simply giving it room to wander - costs you nothing. A pen the animals never
leave gets worked past the grace period every day, turns to coarse dirt, stops feeding them, the
mothers dry up, and the babies go with them.

Each level keeps a small record of its bare ground (when the turf came off, how much it has been
walked on), pruned automatically and dropped the moment grass grows back over a block.

*Technical note:* during the recovery window grazed ground is a block of the mod's own,
`babyneeds:grazed_dirt`. To a player it is dirt in every way (texture, sound, shovel, it drops dirt),
but vanilla only spreads grass onto `minecraft:dirt` itself, so it cannot be regrown early. When the
window is up it turns into ordinary dirt and vanilla takes over.

## Pigs

Pigs are the one species that does not live off pasture, because in a wallow pen no grass grows at
all. They feed themselves three other ways, in the order they prefer:

1. **Scraps on the ground.** Anything edible dropped near them, worth its own food value - a thrown
   loaf of bread is several potatoes. This is how you feed a herd without hand-feeding each animal.
2. **Ripe crops they can reach.** Only mature ones, and they still have to path to them, so a fenced
   garden is safe. An open pen door is not.
3. **Rooting.** Nose down, turning the soil over for roots and grubs. It works on dirt, coarse dirt,
   podzol and mud, and it is a living rather than a feast: each patch pays less every time it is
   worked over and is exhausted until it recovers. Rooted-over pasture comes up as bare dirt - a pig
   ploughs the field it feeds on, so a pig pen should not be your good grass. Rooting also loosens
   coarse dirt (see *Pasture and rotation*).

The upshot is that a pig pen supports fewer animals than a pasture of the same size unless the
farmer brings crops, which is exactly how pigs are actually kept.

**The wallow.** Mud is not just decoration for them. It is **richer to root** than dry ground, and a
sow with access to one sometimes farrows a **litter of up to four** instead of a single piglet -
about 8% of births, and the bigger the litter the rarer it is (roughly 69% twins, 18% triplets, 13%
quadruplets). Every extra piglet is bound to her and competes for the same udder, though her yield
scales with the litter so none of them goes hungry for it. Without mud anywhere near her, a sow
throws one piglet like everything else.

**Water near mud turns brown**, and it is still ordinary `Blocks.WATER` while it does. Only the
colour changes: the tint is read per block from how much mud is around that spot, blended against the
biome's own water colour, so a pool shades from its banks inwards instead of meeting clean water at a
hard line. Put your head under and the fog goes brown and closes in, thicker the deeper into the
wallow you are.

It was its own fluid once, which is the obvious way to do it and the wrong one. Two distinct fluids
never merge: vanilla decides whether a neighbour counts towards forming a source with `Fluid.isSame`,
and `WaterFluid.isSame` compares by hand against `Fluids.WATER` and `Fluids.FLOWING_WATER`, so clean
water can never count a muddy neighbour whatever a mod does. Two clean sources make a source between
them, two muddy ones do, **one of each never does** - and the surface mesh has the same rule, which is
where the seam at the edge came from. Leaving it as vanilla water means every one of those mechanics
is vanilla's, because it is vanilla's fluid.

The cost is one hack, kept small and loud about itself: Forge stores a fluid's rendering in a private
field written once at registration, so tinting vanilla water means reaching into that field and
putting a wrapper there that delegates everything except the tint and the fog. It is client-only,
runs once at startup, and if the reflection is ever refused it logs and gives up - water goes back to
looking like water and nothing else in the mod notices. A second mod that recolours water the same
way would conflict with it.

**Soil beds itself in.** Dirt, grass or coarse dirt sitting under water near mud soaks through and
becomes mud on its own, at a pace timestamped rather than ticked - a hollow flooded ten minutes ago has
already made progress by the time you walk back to it. Flood a dirt hollow near a mud patch and come
back two in-game days later to a proper wallow: it is something a farm grows into, not something that
appears over a lunch break.

## What pigs do with their time

Pigs have body poses of their own, and they choose them - nothing here is a player command:

- **Sitting.** A fed, unbothered pig sits back on its haunches for a while, roughly once a minute of
  having nothing better to do. Rump on the ground, hind legs folded forward under it, front legs
  planted, head level - posed part by part rather than by tipping the whole animal backwards, which
  is what used to bury its hind legs in the floor and point its snout at the sky.
- **Wallowing.** A pig standing in mud rolls over like a rolling pin - one flank, its back, then
  back again and over the other flank - travelling across the mud as it turns, so every side of
  it goes into the mud, which is what actually works mud into a hide. It stops rolling and swims
  if the water gets deep. It comes out **coated in mud**: wet splotches caked on its legs, belly
  and snout and splashed over its back, that dry off over a few minutes and wash away much faster
  in clean water. Rolling in mud and getting into muddy water are the only two ways a pig gets
  muddy. For a minute after it climbs out, a muddy pig leaves **hoofprints** on the ground,
  which fade away on their own after two minutes (drawn by each client, no network cost).
- **Nursing.** A sow lies flat so her litter can reach her, because piglets cannot nurse from a
  standing pig. A piglet can nurse from a wallowing sow too - she is on her flank either way.
- **Eating.** The head goes down, and only the head. Sheep get their real vanilla eating animation
  back (replacing their eat goal had taken it off them); everything else has its own head pitch
  driven down, which bends the neck through vanilla's rig without rotating the body.

Every one of those is animated rather than switched. The server only ever sends the target pose; the
client eases into it over about a second on a smoothstep curve, so a sow folds down under her own
weight instead of teleporting onto her side. A whole lie-down costs exactly one packet.

## Chickens

The one bird, and the one animal here that is not a mammal, which changes more than it sounds like.
There is no udder, so no milk and no nursing. A chick feeds itself from the day it hatches, so a chick
that loses its hen is an orphan, not a death sentence, and the nearest grown hen simply takes it in -
there is no milk at stake, so she never refuses.

A chicken feeds by **pecking**: head down over grass or bare ground, after seeds and insects. It works
like a pig's rooting with two differences. It takes far less out of a block, and it **leaves the turf**,
so a flock can be kept on good pasture without ruining it. Pecked ground still runs out until it has
had time to recover, so a hen run still needs room.

Only grown hens lay eggs (`chicken.restrictEggsToAdults`). Vanilla starts the egg timer the moment a
chick stops being a baby, which would hand you eggs from a juvenile.

Now and then a hen **goes broody**: the egg she was about to lay is not laid, she settles on it, and
five minutes later one to three chicks hatch from under her. They are hers and follow her. She will not
go broody in a crowded run (12 chickens or more within 16 blocks), and she abandons the clutch if she is
hit, ends up in water or goes hungry. Breeding two hens with seeds works the same way: no chick pops
out, the hen goes broody and the chicks hatch under her.

On dry, loose ground (sand, dirt, coarse or grazed dirt, and not in the rain) a contented hen takes a
**dust bath**: she settles into it and throws the ground about. It is her way of resting, as the wallow
is the pig's.

## Horses, llamas and rabbits

- **Horses, donkeys and mules** graze far afield and feed one foal. A foal is fed wheat, sugar,
  apples or hay from the hand like any other weanling; a hay bale is worth nine wheat. A hungry adult
  eats its feed from your hand; a full one is left to vanilla, which heals it and counts the food
  towards taming. Golden carrots and apples still mean breeding. A mare defending her foal rears and
  screams before she goes for you. A horse with a rider never lies down.
- **Llamas** are the same, with hay as the breeding feed, and a mother defends her cria the llama way:
  she spits, through her own vanilla goal.
- **Rabbits** kindle litters (two to five kits most of the time, `rabbit.*`), on a small udder shared
  between them. A doe does not fight for her kits: she is prey, and she runs.

Skeleton and zombie horses and the wandering trader's llamas are left to vanilla.

## Camels, wolves, cats, axolotls and turtles

These five live where food is harder to come by - a desert, a hunt that may not come off, a cave
pool, a beach - and each gets a way of feeding that fits where it lives.

- **Camels** nurse their calves and are slow to go hungry. Where there is grass they graze; in the
  desert they browse: the twigs of dead bushes, and the top block off a cactus two or more tall,
  leaving the base to grow it back (a lone cactus block is only nibbled). Spines do not hurt them.
  Cactus is still for breeding.
- **Wolves and cats** are hunters. Pups and kittens nurse; grown ones eat meat (fish, for a cat) from
  your hand or off the ground, and every kill they make feeds them by the size of the prey
  (`hunter.killNutritionPerHealth`). A wolf defends her pups with her own bite - but never against
  her owner. A cat does not fight for her kittens.
- **Axolotls and turtles** hatch on their own and feed themselves from the start. An axolotl eats
  what it kills, or a bucket of tropical fish from your hand (you keep the water bucket). A turtle
  grazes seagrass without uprooting it, since seagrass never grows back.

Parrots are left to vanilla: they never breed, so there is nothing to raise.

## Foxes, pandas, polar bears and frogs

- **Foxes** hunt like wolves: every kill feeds them, and they eat sweet berries from your hand or
  off the ground. Kits nurse, and a vixen bites whoever hurts her kit.
- **Pandas** live on bamboo. They take it off the ground, and they break a stalk they can reach,
  eating the piece they bite through: the rest of the stalk falls as bamboo, and the bottom segment
  stays to grow it back. Cubs nurse, and a mother fights for her cub.
- **Polar bears** eat fish: what they catch, raw cod or salmon from your hand, or fish lying on the
  ground. Vanilla never breeds them, so a cub only ever comes with the world: it is given to the
  nearest she-bear, which comes into milk for it. She defends it as vanilla's polar bears do.
- **Frogs** are only ever adults here: a tadpole is a fish to the game, with no stages and no
  mother. A frog gets hungry slowly and lives on bugs: it flicks its tongue at grass, dirt, mud,
  moss or a lily pad, and now and then catches something. A patch it has worked over needs time to
  recover, as with a hen. It also eats the small slimes and magma cubes it catches, and slimeballs
  from your hand.

Bees are left to vanilla: a bee larva grows in the hive on nectar, with nobody to nurse it and no
pasture to graze.

## Orphans, foster mothers and angry cows

An orphan trails after any grown animal of its kind, which is vanilla behaviour and looks exactly
like what it is: a calf looking for a mother. So it gets an answer. An adult that an orphan gets
close to decides, once, whether to take it on:

- **Accepted** (50% by default): it becomes her baby, and she comes into milk for it despite never
  having given birth.
- **Refused**: a headbutt. Head down, snapped back up, and the calf goes flying with a heart of
  damage. The answer stands for a few minutes, and the orphan will not pester the same animal again
  in that time, so it wanders off to try its luck elsewhere.

And **a mother goes after whoever hurts her baby**, at a run rather than a walk. Farm animals have no
attack damage in vanilla, so the mod gives them some.

Cows and goats have one move beyond the chase: they **ram**, and **the further away you are the
likelier it is** - a ram is a run-up, so standing on top of her there is nothing to run, while backing
off across her range is the worst thing you can do. Halfway across it a cow's odds are about a third.

She turns to face you, winds up - a tell you can see coming and dodge - and then runs the whole
distance in a straight line, hitting whatever is at the end of it. The charge does not steer once
committed, because a charge that follows a dodging player is not a charge, it is a magnet; and it is
spent if she hits a fence instead of you.

The two species do it differently:

- **A cow** does not back off to make room: too close and she shoves you through the plain chase
  instead. She plants herself, lows and paws the ground twice before she goes, with a snort as she
  sets off. What lands is a heavy shove, a good deal smaller than a goat's.
- **A goat** backs off to get a run-up, drops her head and throws you clear, with a goat's sounds. She
  rams half as often again as a cow and hits harder.

Vanilla builds the goat's ram out of brain behaviours, which cows do not have, so both are the same
shape rebuilt as a goal.

She gives it all up when the attacker gets far enough away or her temper runs out, and she never
starts anything: she only ever has a target because something hurt her calf.

**Feeding is not courting.** A pig - the mod's one omnivore - will take anything edible from your
hand and it counts as a meal: nutrition by the food's own value, and its effects carried through, so
a golden apple is a golden apple. The herbivores keep vanilla's diet exactly: wheat for
cows, sheep and goats, a horse's or a llama's own feed, a rabbit's carrots and dandelions.

What feeding never does, for any of them, is breed the animal or make it follow you. Those are
vanilla's rules, keyed to vanilla's breeding items, and they stay vanilla's.

**A blow scares the herd.** Hit an animal and the others of its kind within ten blocks run with it,
not only the one you hit - except a mother that turns to defend her young. For a minute after
(`motherhood.fearTicks`) none of them come for the food in your hand. Goats and camels do it too.
Wolves and llamas are left out, since they answer a blow by fighting.

## Carcass yield

What a carcass gives is **how big the animal was, times what condition it died in**.

| Stage | Yield |
|---|---|
| Baby, Weanling | nothing at all - vanilla suppresses loot for babies, and killing calves is deliberately not a business |
| Juvenile | 45% of an adult: it is a smaller animal |
| Adult | full |

Without the adolescent penalty the fourth stage is decoration - a juvenile dropped exactly as much
meat and hide as an adult, so the optimal play was to slaughter everything one stage early and keep
only a pair of breeders.

An animal that starved to death is skin and bone, and drops accordingly: a quarter of its normal
meat and hide by default. The same scale runs on animals butchered while underfed, sliding from a
full carcass at good condition down to the starved floor, so neglecting a herd costs the player
real yield even when they slaughter before hunger does.

Fractions are settled by a roll rather than rounded, so a single hide at quarter condition is a 25%
chance of a hide, not a guaranteed nothing. Turn the whole thing off with `loot.conditionAffectsDrops`.

**Playing with other loot mods.** Condition is a property of the animal, not a bonus on the kill, so
BabyNeeds settles what the carcass is *first* and everyone else works from that number. Concretely:

- Mods that hook `LivingDropsEvent` (looting boosters, drop multipliers, extra-drop mods) run at the
  usual NORMAL priority; BabyNeeds runs at HIGHEST, so it goes first and they multiply the real,
  thin carcass. A x3 multiplier on a starved cow gives three quarter-carcasses, not a full one.
  It also means the stacks BabyNeeds scales are only the animal's own vanilla loot - items other
  mods add afterwards are theirs and are left untouched.
- Mods that rewrite the **loot table** instead (global loot modifiers, datapacks) resolve during
  loot generation, before any drop event exists, so they necessarily run before BabyNeeds. The
  result is still the same for a plain multiplier - x3 then x0.25 is x0.25 then x3 - but if such a
  mod replaces beef with something else entirely, BabyNeeds simply scales whatever it finds.

## Commands

All require permission level 2, and act on animals within 8 blocks:

- `/babyneeds info` - stage, nutrition and milk of the animals around you
- `/babyneeds stage <baby|weanling|juvenile|adult>` - force a stage (balance testing)
- `/babyneeds feed` - top up nutrition, and milk for mothers in lactation
- `/babyneeds drain` - empty nutrition and push straight to starving (testing the failure path)
- `/babyneeds uninstall` / `/babyneeds uninstall cancel` - strip BabyNeeds data and return animals
  to vanilla ages before removing the jar

Sneak + right-click an animal with an empty hand for the same status readout in chat.

## Configuration

Everything is in `config/babyneeds-common.toml`, grouped as `growth`, `hunger`, `milk`, `nursing`,
`pasture`, `pig`, `chicken`, `motherhood`, `loot` and `misc`. Every value carries a comment explaining what it does and what the
default implies in real minutes. The headline knobs:

- `growth.growthSpeed` - global multiplier over the whole four-stage ramp
- `hunger.decayPerMinute` - how fast animals get hungry
- `hunger.starvationDeathTicks` - how long an animal has to go without before hunger can kill it.
  Until then starvation wears it down to half a heart and stops, so one forgotten day leaves a weak
  animal, not a dead one; by default it takes three in-game days at empty, on top of the day it takes
  to get there. A well-fed animal mends half a heart a minute.
- `milk.minNutrition` - how well fed a mother must be to make any milk
- `milk.milkPerMinute` - yield per nursing baby; `milk.minRation` - the per-bout floor that keeps a
  litter fed
- `pasture.recoveryGraceTicks` - how long bare ground is safe before it can ever be lost
- `pasture.trampleThreshold` / `pasture.compactMaxChance` - how much traffic ruins soil, and how fast
- `pig.rootFoodValue` / `pig.maxRootsPerBlock` - how well a pig lives off bare ground
- `pig.mudLitterChance` / `pig.mudRootMultiplier` - the mud wallow payoff
- `pig.eatsCrops` / `pig.eatsScraps` - whether pigs raid gardens and eat dropped food
- `pig.sitChance` / `pig.wallowChance` - how often pigs sit down and roll in the mud
- `pig.mudDriesPerMinute` - how long a mud coating lasts
- `pig.siltingTicks` / `pig.soilToMudTicks` - how fast a wallow forms and beds itself in
- `chicken.peckFoodValue` / `chicken.peckSuccessChance` - how well a hen lives off pecking
- `motherhood.adoptionChance` - the odds an adult takes an orphan on
- `motherhood.defendBabies` / `motherhood.defendRadius` - whether mothers retaliate, and how far
- `motherhood.ramChanceNear` / `motherhood.ramChanceFar` - how the odds of a ram climb with distance
- `motherhood.ramKnockback` / `motherhood.ramDamage` - how hard it lands
- `loot.juvenileYield` - how much less an adolescent carcass is worth than a grown one
- `loot.starvedDropMultiplier` / `loot.fullConditionNutrition` - how much a neglected herd costs you
- `misc.uninstallMode` - clean removal

## Building

```
./gradlew build      # one jar per loader, in forge/build/libs and fabric/build/libs
./gradlew test       # balance logic unit tests
./gradlew :forge:runClient  # dev client (or :fabric:runClient)
```

Requires JDK 17. The balance logic (`GrowthCalculator`, `HungerCalculator`,
`LactationCalculator`, `PastureCalculator`, `Species`, `GrowthStage`) is deliberately free of
Minecraft types: it is unit tested, and it is the part that a future port to a newer Minecraft
version can carry over unchanged.

## Status

v0.1.0 - first playable version. Known limits:

- Horses and llamas lie down with straight legs that sink into the ground; seen from below (glass,
  slabs) the legs show. Cows, sheep and goats fold theirs.
- Sitting is posed part by part, which needs the model itself: BabyNeeds registers its own pig
  renderer (vanilla's, with the model swapped) because the render event fires before `setupAnim`
  writes the standing pose over anything set from outside. A mod that also replaces the pig renderer
  will conflict; a saddled pig keeps its saddle in the standing pose, since that is a separate model.
- The pig's lying and wallowing are whole-body transforms, which is what they genuinely are.
- Vanilla grass spread speed is untouched. Rotation pressure comes from trampled ground compacting
  into coarse dirt instead, which needs no mixin. Slowing vanilla regrowth itself would.
- Bees and parrots still use vanilla growth: bees grow in the hive, and parrots do not breed.
- A wallow's water is ordinary vanilla water; lava, farmland hydration, source forming and
  everything else reacts exactly as vanilla does, because it is vanilla water. Colouring it needs
  reflection into a private Forge field, so a second mod that recolours water will conflict, and a
  future Forge version could move the field - in which case water simply stops looking muddy.

## License

BabyNeeds is licensed under the GNU Lesser General Public License v3.0 (`COPYING.LESSER`, which
builds on the GPL v3 in `COPYING`). You may include it in modpacks and redistribute it; changes to
the mod itself must stay under the same license.
