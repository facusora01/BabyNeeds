execute store result score #h1 bn if entity @e[type=chicken,x=53,y=-62,z=2,dx=14,dy=6,dz=14]
tellraw @a ["[T4 gallina] a los 10 s: gallinas ",{"score":{"name":"#h1","objective":"bn"}},", Brood de la pareja ",{"nbt":"ForgeData.BabyNeeds.Brood","entity":"@e[tag=pair]"},", InLove ",{"nbt":"InLove","entity":"@e[tag=pair]"}]
