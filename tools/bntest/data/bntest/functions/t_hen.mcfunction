tag @e[tag=pair] remove pair
execute positioned 58 -60 9 run tag @e[type=chicken,nbt={Age:0},limit=2,sort=nearest,distance=..8] add pair
tp @e[tag=pair] 58 -60 9
execute as @e[tag=pair] run data merge entity @s {InLove:600}
execute store result score #h0 bn if entity @e[type=chicken,x=53,y=-62,z=2,dx=14,dy=6,dz=14]
tellraw @a ["[T4 gallina] empieza, gallinas en corral: ",{"score":{"name":"#h0","objective":"bn"}}]
schedule function bntest:t_hen_r1 200t
schedule function bntest:t_hen_r2 1000t
