execute as @e[tag=cam] run data modify entity @s ForgeData.BabyNeeds.Nutrition set value 30.0d
tellraw @a ["[T6 camello] nutricion inicial ",{"nbt":"ForgeData.BabyNeeds.Nutrition","entity":"@e[tag=cam]"}]
