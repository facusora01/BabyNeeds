tag @e[type=fox,tag=!bntest] add foxcub
tellraw @a ["[T7 osezno] madre ",{"nbt":"ForgeData.BabyNeeds.Mother","entity":"@e[tag=pb_cub,limit=1]"}," osa ",{"nbt":"UUID","entity":"@e[tag=pb_mom,limit=1]"}," leche ",{"nbt":"ForgeData.BabyNeeds.Milk","entity":"@e[tag=pb_mom,limit=1]"}]
execute if entity @e[tag=foxcub] run tellraw @a ["[T7 zorro] cachorro con madre ",{"nbt":"ForgeData.BabyNeeds.Mother","entity":"@e[tag=foxcub,limit=1]"}," fox_a ",{"nbt":"UUID","entity":"@e[tag=fox_a,limit=1]"}," fox_b ",{"nbt":"UUID","entity":"@e[tag=fox_b,limit=1]"}]
execute unless entity @e[tag=foxcub] run tellraw @a "[T7 zorro] NO nacio cachorro"
execute as @e[tag=foxcub,limit=1] at @s run tp @e[tag=husk] ~1 ~ ~
damage @e[tag=foxcub,limit=1] 1 minecraft:mob_attack by @e[tag=husk,limit=1]
execute as @e[tag=panda] run data modify entity @s ForgeData.BabyNeeds.Nutrition set value 30.0d
execute as @e[tag=pb_mom] run data modify entity @s ForgeData.BabyNeeds.Nutrition set value 30.0d
execute as @e[tag=frog] run data modify entity @s ForgeData.BabyNeeds.Nutrition set value 30.0d
execute as @e[tag=pb_mom] at @s run summon item ~2 ~ ~ {Item:{id:"minecraft:cod",Count:1b}}
summon slime 106 -60 27 {Size:0,Tags:["bntest","slime"],PersistenceRequired:1b}
tellraw @a "[T7] golpe al cachorro de zorro, osa y panda y rana con nutricion 30, bacalao al lado de la osa"
