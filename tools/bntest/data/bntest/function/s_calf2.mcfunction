# Calf hungry again and set right beside its mother's flank, so it latches at once.
execute positioned 296.5 -60 297.5 run babyneeds feed
execute as @e[type=cow,x=292,y=-61,z=293,dx=9,dy=4,dz=9] store result score @s bnage run data get entity @s Age
tp @e[type=cow,x=292,y=-61,z=293,dx=9,dy=4,dz=9,scores={bnage=..-1}] 296.5 -60 325.5
execute positioned 296.5 -60 325.5 run babyneeds drain
tp @e[type=cow,x=290,y=-61,z=320,dx=12,dy=4,dz=12] 300.0 -60 297.6 100 0
