execute if block 46 -58 24 cactus run tellraw @a "[T6 camello] cactus de 3: punta INTACTA"
execute unless block 46 -58 24 cactus run tellraw @a "[T6 camello] cactus de 3: punta COMIDA"
execute if block 46 -59 30 cactus run tellraw @a "[T6 camello] cactus de 2 (46,30): punta INTACTA"
execute unless block 46 -59 30 cactus run tellraw @a "[T6 camello] cactus de 2 (46,30): punta COMIDA"
execute if block 42 -59 31 cactus run tellraw @a "[T6 camello] cactus de 2 (42,31): punta INTACTA"
execute unless block 42 -59 31 cactus run tellraw @a "[T6 camello] cactus de 2 (42,31): punta COMIDA"
tellraw @a ["[T6 camello] nutricion: ",{"nbt":"ForgeData.BabyNeeds.Nutrition","entity":"@e[tag=cam]"}," pos ",{"nbt":"Pos","entity":"@e[tag=cam]"}]
