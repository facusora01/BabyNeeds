kill @e[tag=handcalf]
fill 34 -61 70 46 -61 80 grass_block
summon cow 40 -60 76 {Tags:["handcalf"],NoAI:1b,Age:-24000,Rotation:[90f,0f]}
execute positioned 40 -60 76 run babyneeds stage weanling
execute as @e[tag=handcalf] run data modify entity @s ForgeData.BabyNeeds.Nutrition set value 10.0d
tp @s 40.0 -60 74.3 -6 38
item replace entity @s weapon.mainhand with wheat 64
tellraw @a "[T8 mano] ternero destetado con hambre, listo para clic derecho"
