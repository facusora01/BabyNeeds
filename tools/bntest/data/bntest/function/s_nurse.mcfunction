# Corral para las capturas de galeria: vacas y chanchos en celo, alimentados, sobre pasto.
gamerule doDaylightCycle false
gamerule doMobSpawning false
time set 3000
weather clear
kill @e[type=!player,x=96,y=-64,z=36,dx=40,dy=20,dz=30]
kill @e[type=item,x=96,y=-64,z=36,dx=40,dy=20,dz=30]
fill 96 -61 36 134 -61 66 grass_block
fill 96 -60 36 134 -50 66 air
fill 100 -60 40 130 -60 62 oak_fence
fill 101 -60 41 129 -60 61 air
summon cow 106 -60 50 {PersistenceRequired:1b,InLove:600,Tags:["bnshot"]}
summon cow 107 -60 50 {PersistenceRequired:1b,InLove:600,Tags:["bnshot"]}
summon pig 122 -60 50 {PersistenceRequired:1b,InLove:600,Tags:["bnshot"]}
summon pig 123 -60 50 {PersistenceRequired:1b,InLove:600,Tags:["bnshot"]}
execute positioned 106 -60 50 run babyneeds feed
execute positioned 122 -60 50 run babyneeds feed
gamemode spectator @s
tp @s 115 -55 70 180 20
