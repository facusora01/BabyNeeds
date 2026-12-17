# Two small pens with plants around, far from the green screen, for the gallery shots.
# Run it standing near 300 -60 300 (s_nurse teleports there first) so the chunks are loaded.
kill @e[type=!player,x=280,y=-64,z=280,dx=50,dy=20,dz=50]
fill 280 -60 280 330 -50 330 air
fill 280 -61 280 330 -61 330 grass_block
place feature minecraft:patch_grass 290 -60 290
place feature minecraft:patch_grass 300 -60 296
place feature minecraft:patch_grass 312 -60 292
place feature minecraft:patch_grass 320 -60 300
place feature minecraft:patch_grass 296 -60 310
place feature minecraft:flower_plain 304 -60 290
place feature minecraft:flower_plain 316 -60 296
place feature minecraft:oak 292 -60 286
place feature minecraft:oak 318 -60 285
place feature minecraft:birch 306 -60 283
# cow pen west, pig pen east
fill 292 -60 293 300 -60 301 oak_fence
fill 293 -60 294 299 -60 300 air
fill 306 -60 293 314 -60 301 oak_fence
fill 307 -60 294 313 -60 300 air
fill 307 -61 294 313 -61 300 dirt
summon cow 295 -60 297 {PersistenceRequired:1b,InLove:600}
summon cow 297 -60 297 {PersistenceRequired:1b,InLove:600}
summon pig 309 -60 297 {PersistenceRequired:1b,InLove:600}
summon pig 311 -60 297 {PersistenceRequired:1b,InLove:600}
execute positioned 296 -60 297 run babyneeds feed
execute positioned 310 -60 297 run babyneeds feed
kill @e[type=item,x=280,y=-64,z=280,dx=50,dy=20,dz=50]
