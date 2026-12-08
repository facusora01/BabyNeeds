# BabyNeeds test arena. Run standing on the ground of a flat world.
gamerule doMobSpawning false
gamerule doWeatherCycle false
weather clear
time set 1000
execute positioned ~-2 ~-5 ~-3 run kill @e[type=!player,dx=74,dy=20,dz=56]
# --- 1 VACA
fill ~1 ~0 ~0 ~17 ~8 ~17 air
fill ~1 ~-3 ~0 ~17 ~-2 ~17 dirt
fill ~1 ~-1 ~0 ~17 ~-1 ~17 grass_block
fill ~2 ~0 ~2 ~16 ~0 ~16 oak_fence
fill ~3 ~0 ~3 ~15 ~0 ~15 air
setblock ~9 ~1 ~2 air
setblock ~9 ~0 ~2 oak_fence_gate[facing=south]
setblock ~7 ~0 ~1 oak_sign[rotation=8]{front_text:{messages:['{"text": "1 VACA"}','{"text": "parto + mamar"}','{"text": "embestida"}','{"text": "pose pawing"}']}}
summon cow ~8 ~0 ~9 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
summon cow ~9 ~0 ~9 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
summon mooshroom ~8 ~0 ~12 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
summon mooshroom ~9 ~0 ~12 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
execute positioned ~9 ~1 ~9 run babyneeds feed
# --- 2 OVEJA CABRA
fill ~18 ~0 ~0 ~34 ~8 ~17 air
fill ~18 ~-3 ~0 ~34 ~-2 ~17 dirt
fill ~18 ~-1 ~0 ~34 ~-1 ~17 grass_block
fill ~19 ~0 ~2 ~33 ~1 ~16 oak_fence
fill ~20 ~0 ~3 ~32 ~1 ~15 air
setblock ~26 ~1 ~2 air
setblock ~26 ~0 ~2 oak_fence_gate[facing=south]
setblock ~24 ~0 ~1 oak_sign[rotation=8]{front_text:{messages:['{"text": "2 OVEJA CABRA"}','{"text": "parto, alarma"}','{"text": "cabra embiste"}','{"text": ""}']}}
summon sheep ~23 ~0 ~9 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
summon sheep ~24 ~0 ~9 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
summon goat ~28 ~0 ~9 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
summon goat ~29 ~0 ~9 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
execute positioned ~26 ~1 ~9 run babyneeds feed
# --- 3 CHANCHO
fill ~35 ~0 ~0 ~51 ~8 ~17 air
fill ~35 ~-3 ~0 ~51 ~-2 ~17 dirt
fill ~35 ~-1 ~0 ~51 ~-1 ~17 grass_block
fill ~36 ~0 ~2 ~50 ~0 ~16 oak_fence
fill ~37 ~0 ~3 ~49 ~0 ~15 air
setblock ~43 ~1 ~2 air
setblock ~43 ~0 ~2 oak_fence_gate[facing=south]
setblock ~41 ~0 ~1 oak_sign[rotation=8]{front_text:{messages:['{"text": "3 CHANCHO"}','{"text": "barro, hozar"}','{"text": "cultivo, camada"}','{"text": ""}']}}
fill ~38 ~-1 ~4 ~40 ~-1 ~6 mud
fill ~41 ~-1 ~4 ~42 ~-1 ~6 water
fill ~45 ~-1 ~4 ~47 ~-1 ~6 coarse_dirt
fill ~38 ~-1 ~12 ~40 ~-1 ~13 farmland[moisture=7]
fill ~38 ~0 ~12 ~39 ~0 ~13 carrots[age=7]
fill ~40 ~0 ~12 ~40 ~0 ~13 wheat[age=7]
summon pig ~43 ~0 ~9 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
summon pig ~44 ~0 ~9 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
execute positioned ~43 ~1 ~9 run babyneeds feed
# --- 4 GALLINA
fill ~52 ~0 ~0 ~68 ~8 ~17 air
fill ~52 ~-3 ~0 ~68 ~-2 ~17 dirt
fill ~52 ~-1 ~0 ~68 ~-1 ~17 grass_block
fill ~53 ~0 ~2 ~67 ~0 ~16 oak_fence
fill ~54 ~0 ~3 ~66 ~0 ~15 air
setblock ~60 ~1 ~2 air
setblock ~60 ~0 ~2 oak_fence_gate[facing=south]
setblock ~58 ~0 ~1 oak_sign[rotation=8]{front_text:{messages:['{"text": "4 GALLINA"}','{"text": "clueca, polvo"}','{"text": "pollito huerfano"}','{"text": ""}']}}
fill ~55 ~-1 ~4 ~57 ~-1 ~6 sand
fill ~62 ~-1 ~4 ~64 ~-1 ~6 dirt
summon chicken ~58 ~0 ~9 {Tags:["bntest"],PersistenceRequired:1b}
summon chicken ~59 ~0 ~9 {Tags:["bntest"],PersistenceRequired:1b}
summon chicken ~60 ~0 ~9 {Tags:["bntest"],PersistenceRequired:1b}
summon chicken ~61 ~0 ~9 {Tags:["bntest"],PersistenceRequired:1b}
summon chicken ~65 ~0 ~14 {Tags:["bntest"],PersistenceRequired:1b,Age:-24000}
execute positioned ~60 ~1 ~9 run babyneeds feed
# --- 5 CABALLO LLAMA
fill ~1 ~0 ~17 ~17 ~8 ~34 air
fill ~1 ~-3 ~17 ~17 ~-2 ~34 dirt
fill ~1 ~-1 ~17 ~17 ~-1 ~34 grass_block
fill ~2 ~0 ~19 ~16 ~0 ~33 oak_fence
fill ~3 ~0 ~20 ~15 ~0 ~32 air
setblock ~9 ~1 ~19 air
setblock ~9 ~0 ~19 oak_fence_gate[facing=south]
setblock ~7 ~0 ~18 oak_sign[rotation=8]{front_text:{messages:['{"text": "5 CABALLO LLAMA"}','{"text": "potrillo mama"}','{"text": "yegua, escupe"}','{"text": ""}']}}
summon horse ~6 ~0 ~26 {Tags:["bntest"],PersistenceRequired:1b,InLove:600,Tame:1b,Tags:["bntest","bnowned"]}
summon horse ~7 ~0 ~26 {Tags:["bntest"],PersistenceRequired:1b,InLove:600,Tame:1b,Tags:["bntest","bnowned"]}
summon llama ~11 ~0 ~26 {Tags:["bntest"],PersistenceRequired:1b,InLove:600,Tame:1b,Tags:["bntest","bnowned"]}
summon llama ~12 ~0 ~26 {Tags:["bntest"],PersistenceRequired:1b,InLove:600,Tame:1b,Tags:["bntest","bnowned"]}
execute positioned ~9 ~1 ~26 run babyneeds feed
# --- 6 CONEJO
fill ~18 ~0 ~17 ~34 ~8 ~34 air
fill ~18 ~-3 ~17 ~34 ~-2 ~34 dirt
fill ~18 ~-1 ~17 ~34 ~-1 ~34 grass_block
fill ~19 ~0 ~19 ~33 ~0 ~33 oak_fence
fill ~20 ~0 ~20 ~32 ~0 ~32 air
setblock ~26 ~1 ~19 air
setblock ~26 ~0 ~19 oak_fence_gate[facing=south]
setblock ~24 ~0 ~18 oak_sign[rotation=8]{front_text:{messages:['{"text": "6 CONEJO"}','{"text": "camada 2-5"}','{"text": "coneja huye"}','{"text": ""}']}}
summon rabbit ~25 ~0 ~26 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
summon rabbit ~26 ~0 ~26 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
execute positioned ~26 ~1 ~26 run babyneeds feed
# --- 7 CAMELLO
fill ~35 ~0 ~17 ~51 ~8 ~34 air
fill ~35 ~-3 ~17 ~51 ~-2 ~34 dirt
fill ~35 ~-1 ~17 ~51 ~-1 ~34 grass_block
fill ~37 ~-1 ~20 ~49 ~-1 ~32 sand
fill ~36 ~0 ~19 ~50 ~0 ~33 oak_fence
fill ~37 ~0 ~20 ~49 ~0 ~32 air
setblock ~43 ~1 ~19 air
setblock ~43 ~0 ~19 oak_fence_gate[facing=south]
setblock ~41 ~0 ~18 oak_sign[rotation=8]{front_text:{messages:['{"text": "7 CAMELLO"}','{"text": "arbusto seco"}','{"text": "punta de cactus"}','{"text": ""}']}}
setblock ~38 ~0 ~21 dead_bush
setblock ~38 ~0 ~25 dead_bush
setblock ~40 ~0 ~30 dead_bush
setblock ~47 ~0 ~21 dead_bush
setblock ~48 ~0 ~28 dead_bush
fill ~46 ~0 ~24 ~46 ~2 ~24 cactus
fill ~46 ~0 ~30 ~46 ~1 ~30 cactus
fill ~39 ~0 ~28 ~39 ~0 ~28 cactus
fill ~42 ~0 ~31 ~42 ~1 ~31 cactus
summon camel ~42 ~0 ~25 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
summon camel ~44 ~0 ~25 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
execute positioned ~43 ~1 ~26 run babyneeds feed
# --- 8 LOBO GATO
fill ~52 ~0 ~17 ~68 ~8 ~34 air
fill ~52 ~-3 ~17 ~68 ~-2 ~34 dirt
fill ~52 ~-1 ~17 ~68 ~-1 ~34 grass_block
fill ~53 ~0 ~19 ~67 ~0 ~33 oak_fence
fill ~54 ~0 ~20 ~66 ~0 ~32 air
setblock ~60 ~1 ~19 air
setblock ~60 ~0 ~19 oak_fence_gate[facing=south]
setblock ~58 ~0 ~18 oak_sign[rotation=8]{front_text:{messages:['{"text": "8 LOBO GATO"}','{"text": "cachorro mama"}','{"text": "caza y carne"}','{"text": ""}']}}
summon wolf ~57 ~0 ~26 {Tags:["bntest"],PersistenceRequired:1b,InLove:600,Sitting:0b,Tags:["bntest","bnowned"]}
summon wolf ~58 ~0 ~26 {Tags:["bntest"],PersistenceRequired:1b,InLove:600,Sitting:0b,Tags:["bntest","bnowned"]}
summon cat ~62 ~0 ~26 {Tags:["bntest"],PersistenceRequired:1b,InLove:600,Sitting:0b,Tags:["bntest","bnowned"]}
summon cat ~63 ~0 ~26 {Tags:["bntest"],PersistenceRequired:1b,InLove:600,Sitting:0b,Tags:["bntest","bnowned"]}
summon rabbit ~60 ~0 ~31 {Tags:["bntest"],PersistenceRequired:1b}
summon rabbit ~61 ~0 ~31 {Tags:["bntest"],PersistenceRequired:1b}
execute positioned ~60 ~1 ~26 run babyneeds feed
# --- 9 AJOLOTE TORTUGA
fill ~1 ~0 ~34 ~17 ~8 ~51 air
fill ~1 ~-3 ~34 ~17 ~-2 ~51 dirt
fill ~1 ~-1 ~34 ~17 ~-1 ~51 grass_block
fill ~3 ~-1 ~37 ~15 ~-1 ~49 sand
fill ~2 ~0 ~36 ~16 ~0 ~50 oak_fence
fill ~3 ~0 ~37 ~15 ~0 ~49 air
setblock ~9 ~1 ~36 air
setblock ~9 ~0 ~36 oak_fence_gate[facing=south]
setblock ~7 ~0 ~35 oak_sign[rotation=8]{front_text:{messages:['{"text": "9 AJOLOTE TORTUGA"}','{"text": "pasto marino"}','{"text": "escama, balde"}','{"text": ""}']}}
fill ~5 ~-3 ~39 ~13 ~-3 ~47 sand
fill ~5 ~-2 ~39 ~13 ~-1 ~47 water
fill ~5 ~-2 ~43 ~13 ~-2 ~47 seagrass replace water
summon axolotl ~8 ~-2 ~41 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
summon axolotl ~9 ~-2 ~41 {Tags:["bntest"],PersistenceRequired:1b,InLove:600}
summon cod ~7 ~-2 ~45 {Tags:["bntest"],PersistenceRequired:1b}
summon cod ~8 ~-2 ~45 {Tags:["bntest"],PersistenceRequired:1b}
summon cod ~9 ~-2 ~45 {Tags:["bntest"],PersistenceRequired:1b}
summon turtle ~3 ~0 ~38 {Tags:["bntest"],PersistenceRequired:1b}
summon turtle ~3 ~0 ~48 {Tags:["bntest"],PersistenceRequired:1b}
summon turtle ~11 ~-2 ~45 {Tags:["bntest"],PersistenceRequired:1b,Age:-24000}
summon turtle ~12 ~-2 ~46 {Tags:["bntest"],PersistenceRequired:1b,Age:-24000}
execute positioned ~9 ~1 ~43 run babyneeds feed
# --- 10 HAMBRE
fill ~18 ~0 ~34 ~34 ~8 ~51 air
fill ~18 ~-3 ~34 ~34 ~-2 ~51 dirt
fill ~18 ~-1 ~34 ~34 ~-1 ~51 grass_block
fill ~19 ~0 ~36 ~33 ~0 ~50 oak_fence
fill ~20 ~0 ~37 ~32 ~0 ~49 air
setblock ~26 ~1 ~36 air
setblock ~26 ~0 ~36 oak_fence_gate[facing=south]
setblock ~24 ~0 ~35 oak_sign[rotation=8]{front_text:{messages:['{"text": "10 HAMBRE"}','{"text": "/babyneeds drain"}','{"text": "parado adentro"}','{"text": ""}']}}
summon cow ~24 ~0 ~43 {Tags:["bntest"],PersistenceRequired:1b}
summon sheep ~26 ~0 ~43 {Tags:["bntest"],PersistenceRequired:1b}
summon pig ~28 ~0 ~43 {Tags:["bntest"],PersistenceRequired:1b}
execute positioned ~26 ~1 ~43 run babyneeds feed
# --- 11 POSES HITBOX
fill ~35 ~0 ~34 ~51 ~8 ~51 air
fill ~35 ~-3 ~34 ~51 ~-2 ~51 dirt
fill ~35 ~-1 ~34 ~51 ~-1 ~51 grass_block
fill ~36 ~0 ~36 ~50 ~1 ~50 oak_fence
fill ~37 ~0 ~37 ~49 ~1 ~49 air
setblock ~43 ~1 ~36 air
setblock ~43 ~0 ~36 oak_fence_gate[facing=south]
setblock ~41 ~0 ~35 oak_sign[rotation=8]{front_text:{messages:['{"text": "11 POSES HITBOX"}','{"text": "bedded / pawing"}','{"text": "F3+B en terneros"}','{"text": ""}']}}
fill ~37 ~-1 ~37 ~40 ~-1 ~49 glass
fill ~41 ~-1 ~37 ~44 ~-1 ~49 smooth_stone
fill ~41 ~0 ~37 ~44 ~0 ~49 smooth_stone_slab
summon cow ~38 ~0 ~41 {Tags:["bntest"],PersistenceRequired:1b}
summon sheep ~38 ~0 ~45 {Tags:["bntest"],PersistenceRequired:1b}
summon goat ~42 ~1 ~41 {Tags:["bntest"],PersistenceRequired:1b}
summon cow ~47 ~0 ~40 {Tags:["bntest"],PersistenceRequired:1b,Age:-24000}
summon sheep ~47 ~0 ~44 {Tags:["bntest"],PersistenceRequired:1b,Age:-24000}
summon goat ~47 ~0 ~47 {Tags:["bntest"],PersistenceRequired:1b,Age:-24000}
execute positioned ~43 ~1 ~43 run babyneeds feed
# --- 12 HUERFANOS
fill ~52 ~0 ~34 ~68 ~8 ~51 air
fill ~52 ~-3 ~34 ~68 ~-2 ~51 dirt
fill ~52 ~-1 ~34 ~68 ~-1 ~51 grass_block
fill ~53 ~0 ~36 ~67 ~0 ~50 oak_fence
fill ~54 ~0 ~37 ~66 ~0 ~49 air
setblock ~60 ~1 ~36 air
setblock ~60 ~0 ~36 oak_fence_gate[facing=south]
setblock ~58 ~0 ~35 oak_sign[rotation=8]{front_text:{messages:['{"text": "12 HUERFANOS"}','{"text": "adopcion 50%"}','{"text": "o cabezazo"}','{"text": ""}']}}
summon cow ~57 ~0 ~43 {Tags:["bntest"],PersistenceRequired:1b}
summon sheep ~57 ~0 ~46 {Tags:["bntest"],PersistenceRequired:1b}
summon cow ~64 ~0 ~43 {Tags:["bntest"],PersistenceRequired:1b,Age:-24000}
summon sheep ~64 ~0 ~46 {Tags:["bntest"],PersistenceRequired:1b,Age:-24000}
execute positioned ~60 ~1 ~43 run babyneeds feed
execute as @e[tag=bnowned] run data modify entity @s Owner set from entity @p UUID
tellraw @s {"text":"Arena BabyNeeds lista. /function bntest:kit para los items.","color":"green"}
# A camel steps up 1.5 blocks, which is a fence: its pen gets a second rail.
fill ~36 ~1 ~19 ~50 ~1 ~19 oak_fence
fill ~36 ~1 ~33 ~50 ~1 ~33 oak_fence
fill ~36 ~1 ~19 ~36 ~1 ~33 oak_fence
fill ~50 ~1 ~19 ~50 ~1 ~33 oak_fence
