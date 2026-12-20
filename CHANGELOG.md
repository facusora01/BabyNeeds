# Changelog

## Unreleased

- A muddy pig now leaves hoofprints for a minute after leaving the mud or the water, up from five
  seconds, and each print lasts two minutes, up from fifteen seconds.
- Hoofprints no longer hang in the air when a pig climbs onto a bed or walks along an edge, and
  they go away if the block under them does.
- A pig that was already muddy when you joined the world no longer leaves prints without end.

## 0.2.0 for NeoForge and Fabric (2026-12-18)

- First release for NeoForge and Fabric on Minecraft 26.3, with the same features as the Forge
  version. Worlds played with BabyNeeds on Forge keep their animals and pasture.
- Fabric needs Fabric API and Fabric Loader 0.20.1 or later.
- Fabric has no brown fog under muddy water.
- Going back from NeoForge to Forge loses the growth stage, mother and milk of the animals.

## 0.2.0 (2026-12-17)

- Muddy pigs now wear real mud: wet splotches with a little relief, caked on the legs, belly and
  snout and only splashed on the back, drawn for each pig variant and for piglets.
- Getting into muddy water now coats a pig too. Rolling in mud and muddy water are the only two
  ways to get muddy.
- A wallowing pig rolls over like a rolling pin, onto each flank and all the way onto its back,
  travelling as it turns instead of sliding sideways without turning. The roll is smooth rather
  than tumbling edge to edge, and the pig no longer sinks half into the mud on its back.
- A pig that ends up in deep water stops wallowing and swims instead of drowning.
- A muddy pig leaves hoofprints for five seconds after leaving the mud or the water. They fade
  away after about fifteen seconds.
- Hitting a goat or a camel now scares its herd, as it already did for the other animals. The
  others run off with it, and none of them come for the food in your hand for a minute.
- A cow about to charge now paws like a bull: the hoof drags from under her backwards through the
  dirt, then comes forward lifted, and the dirt flies out behind her. The config keys
  `animation.pawLift` and `animation.pawScrape` are now `animation.pawRaise` (how high the hoof
  lifts on the way forward, in model units) and `animation.pawDrag` (how far back it drags).
- Foxes, pandas, polar bears and frogs join the nursery. Fox kits, panda cubs and polar bear cubs
  nurse, and their mothers defend them. Foxes and polar bears hunt; polar bears eat fish from your
  hand or off the ground. Pandas eat bamboo off the ground and break stalks, leaving the bottom to
  grow back. A polar bear cub that comes with the world is given to the nearest she-bear. Frogs get
  hungry and catch bugs off the ground with their tongue, besides the small slimes and magma cubes
  they hunt and slimeballs from your hand.

## 0.1.1 (2026-12-08)

Fixes the mud coat on pigs, which did not show on Minecraft 1.21.10 and later: a pig that rolled
in a wallow now looks muddy again, and the coat follows its own skin (warm and cold pigs, piglets).

## 0.1.0 for Minecraft 26.3 (2026-12-08)

The same 0.1.0, ported to Forge 26.3 (Forge 66, Java 25). Worlds from 1.21.1 and later open with
their babies, mothers, grazed pasture and wallows: the mod moves its saved data to the new
per-dimension folders that Minecraft 26.1 uses.

## 0.1.0 for Minecraft 1.21.1 (2026-12-08)

The same 0.1.0, ported to Forge 1.21.1 (Forge 52). Worlds from 1.20.1 keep their babies, mothers
and grazed pasture. A baby's hitbox and size now come from vanilla's scale attribute.

## 0.1.0 (2026-12-08)

First version, for Minecraft Forge 1.20.1. Licensed under the LGPL-3.0.

- Babies grow through four stages by eating, not on a timer.
- Mothers make milk only when they are well fed, and babies nurse from their own mother.
- Animals graze the grass for real. Overgrazed pasture turns to bare dirt and recovers over time.
- Species: cow (and mooshroom), sheep, pig, goat, chicken, horse (and donkey and mule), llama,
  rabbit, camel, wolf, cat, axolotl and turtle.
- Mothers defend their young, orphans can be adopted, and hens brood their own chicks.
- Cows, sheep and goats lie down to rest. Pigs sit, lie down and wallow in mud.

### Coming next

- Ports to newer Minecraft versions, up to the latest release.
- NeoForge and Fabric ports are in the works.
