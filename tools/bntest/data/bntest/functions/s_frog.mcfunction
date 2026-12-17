# Escena para ver la lengua de la rana: corral chico de pasto, rana con hambre, camara de costado.
time set 6000
weather clear
kill @e[type=frog]
fill 200 -60 0 206 -56 6 air
fill 200 -61 0 206 -61 6 grass_block
fill 190 -60 -10 216 -55 16 air replace glass
fill 201 -60 1 205 -58 5 barrier hollow
fill 202 -60 2 204 -58 4 air
fill 201 -57 1 205 -57 5 barrier
summon frog 203 -60 3 {Tags:["bntest","frog"],PersistenceRequired:1b,variant:"minecraft:temperate"}
execute as @e[tag=frog] run data modify entity @s ForgeData.BabyNeeds.Nutrition set value 10.0d
gamemode spectator Developer
tp Developer 203.5 -59.4 6.3 180 20
