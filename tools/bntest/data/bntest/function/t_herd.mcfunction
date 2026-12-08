kill @e[tag=herd]
fill 0 -61 62 40 -61 95 grass_block
fill 0 -60 62 40 -55 95 air
summon cow 18 -60 80 {Tags:["herd"]}
summon cow 20 -60 80 {Tags:["herd"]}
summon cow 22 -60 80 {Tags:["herd"]}
summon cow 20 -60 82 {Tags:["herd"]}
tp @s 20 -60 72 facing 20 -60 80
item replace entity @s weapon.mainhand with wheat 64
tellraw @a "[T5 manada] cuatro vacas, el jugador con trigo; golpe en 8 s"
schedule function bntest:t_herd_hit 160t
