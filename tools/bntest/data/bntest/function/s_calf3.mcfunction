# Calf held still (NoAI) under its mother's belly, head to her udder, for the nursing shot.
execute as @e[type=cow,x=292,y=-61,z=293,dx=9,dy=4,dz=9] store result score @s bnage run data get entity @s Age
tp @e[type=cow,x=292,y=-61,z=293,dx=9,dy=4,dz=9,scores={bnage=..-1}] 298.55 -60 297.15 -90 0
execute as @e[type=cow,x=292,y=-61,z=293,dx=9,dy=4,dz=9,scores={bnage=..-1}] run data merge entity @s {NoAI:1b,Rotation:[-90f,15f]}
