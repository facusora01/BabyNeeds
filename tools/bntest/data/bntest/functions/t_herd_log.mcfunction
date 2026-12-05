tellraw @a ["[T5 manada] jugador ",{"nbt":"Pos","entity":"@p"}," vacas ",{"nbt":"Pos","entity":"@e[tag=herd]"}," AfraidUntil ",{"nbt":"ForgeData.BabyNeeds.AfraidUntil","entity":"@e[tag=herd]"}]
execute store result score #near bn at @p if entity @e[tag=herd,distance=..3.5]
tellraw @a ["[T5 manada] vacas a menos de 3.5 bloques del jugador: ",{"score":{"name":"#near","objective":"bn"}}]
