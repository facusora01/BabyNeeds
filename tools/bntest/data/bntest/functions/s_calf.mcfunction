# Stand the two grown cows of the s_pen cow pen still (NoAI) so the calf comes to its mother to nurse.
scoreboard objectives add bnage dummy
execute as @e[type=cow,x=292,y=-61,z=293,dx=9,dy=4,dz=9] store result score @s bnage run data get entity @s Age
tp @e[type=cow,x=292,y=-61,z=293,dx=9,dy=4,dz=9,scores={bnage=0..},limit=1,sort=nearest] 294.5 -60 297.5 -90 0
tp @e[type=cow,x=292,y=-61,z=293,dx=9,dy=4,dz=9,scores={bnage=0..},limit=1,sort=furthest] 298.5 -60 296.5 90 0
execute as @e[type=cow,x=292,y=-61,z=293,dx=9,dy=4,dz=9,scores={bnage=0..}] run data merge entity @s {NoAI:1b}
# Fill the udders, then make only the calf hungry (drained away from the cows, so drain misses them).
execute positioned 296.5 -60 297.5 run babyneeds feed
execute as @e[type=cow,x=292,y=-61,z=293,dx=9,dy=4,dz=9] store result score @s bnage run data get entity @s Age
tp @e[type=cow,x=292,y=-61,z=293,dx=9,dy=4,dz=9,scores={bnage=..-1}] 296.5 -60 325.5
execute positioned 296.5 -60 325.5 run babyneeds drain
tp @e[type=cow,x=290,y=-61,z=320,dx=12,dy=4,dz=12] 296.5 -60 299.5
