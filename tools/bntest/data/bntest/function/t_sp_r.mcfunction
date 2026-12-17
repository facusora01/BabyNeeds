tellraw @a ["[T7 zorro] vida del husk (20 al empezar): ",{"nbt":"Health","entity":"@e[tag=husk,limit=1]"}]
execute unless entity @e[tag=husk] run tellraw @a "[T7 zorro] husk MUERTO"
tellraw @a ["[T7 osa] nutricion ",{"nbt":"ForgeData.BabyNeeds.Nutrition","entity":"@e[tag=pb_mom,limit=1]"}]
execute if entity @e[type=item,nbt={Item:{id:"minecraft:cod"}}] run tellraw @a "[T7 osa] bacalao SIGUE en el piso"
execute unless entity @e[type=item,nbt={Item:{id:"minecraft:cod"}}] run tellraw @a "[T7 osa] bacalao COMIDO"
tellraw @a ["[T7 panda] nutricion ",{"nbt":"ForgeData.BabyNeeds.Nutrition","entity":"@e[tag=panda,limit=1]"}]
execute if block 130 -60 4 bamboo if block 136 -60 4 bamboo if block 130 -60 10 bamboo if block 136 -60 10 bamboo run tellraw @a "[T7 panda] las 4 bases de bambu siguen"
execute unless block 130 -59 4 bamboo run tellraw @a "[T7 panda] cana 130,4 cortada"
execute unless block 136 -59 4 bamboo run tellraw @a "[T7 panda] cana 136,4 cortada"
execute unless block 130 -59 10 bamboo run tellraw @a "[T7 panda] cana 130,10 cortada"
execute unless block 136 -59 10 bamboo run tellraw @a "[T7 panda] cana 136,10 cortada"
tellraw @a ["[T7 rana] nutricion ",{"nbt":"ForgeData.BabyNeeds.Nutrition","entity":"@e[tag=frog,limit=1]"}]
execute unless entity @e[tag=slime] run tellraw @a "[T7 rana] slime COMIDO"
execute if entity @e[tag=slime] run tellraw @a "[T7 rana] slime SIGUE"
