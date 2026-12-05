tp @s 57 -60 24
gamemode survival @s
damage @s 1 minecraft:generic by @e[type=rabbit,x=53,y=-62,z=19,dx=14,dy=6,dz=14,limit=1,sort=random]
gamemode creative @s
tellraw @a "[T1 lobo] empieza: un conejo golpeo al dueno"
schedule function bntest:t_wolf_r 300t
