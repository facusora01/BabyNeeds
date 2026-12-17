# Rana sin slimes: tiene que comer bichos del piso con la lengua (SnapGoal). x 100..112, z 14..40.
kill @e[type=frog]
kill @e[type=slime]
kill @e[type=magma_cube]
fill 101 -60 15 111 -58 39 air
fill 101 -61 15 111 -61 39 grass_block
fill 100 -60 14 112 -57 40 glass hollow
fill 101 -60 15 111 -60 39 air
summon frog 106 -60 27 {Tags:["bntest","frog"],PersistenceRequired:1b}
execute as @e[tag=frog] run data modify entity @s ForgeData.BabyNeeds.Nutrition set value 20.0d
