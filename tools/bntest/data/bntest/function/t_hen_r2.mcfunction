execute store result score #h2 bn if entity @e[type=chicken,x=53,y=-62,z=2,dx=14,dy=6,dz=14]
tellraw @a ["[T4 gallina] a los 50 s: gallinas ",{"score":{"name":"#h2","objective":"bn"}},", Brood ",{"nbt":"ForgeData.BabyNeeds.Brood","entity":"@e[tag=pair]"}]
