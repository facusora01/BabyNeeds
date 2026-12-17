# Fondo verde liso para sacar referencias de perfil (galeria, Codixel). Origen fijo en x=100.
gamerule doDaylightCycle false
time set 6000
weather clear
kill @e[type=!player,x=96,y=-64,z=-4,dx=40,dy=20,dz=32]
kill @e[type=item,x=96,y=-64,z=-4,dx=40,dy=20,dz=32]
fill 96 -61 -3 134 -61 24 lime_concrete
fill 96 -60 -3 134 -46 -3 lime_concrete
fill 96 -60 -2 134 -46 24 air
summon cow 104.5 -60 5.5 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[-90f,0f],Tags:["bnref"]}
summon cow 110.5 -60 5.5 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Age:-24000,Rotation:[-90f,0f],Tags:["bnref"]}
summon cow 116.5 -60 5.5 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[-90f,0f],Tags:["bnref"]}
gamemode spectator @s
tp @s 110.5 -60.9 20.5 180 0
