# Tercera tanda: oso polar, zorro, panda y rana, en x 100..140.
time set 14000
kill @e[type=polar_bear]
kill @e[type=fox]
kill @e[type=panda]
kill @e[type=frog]
kill @e[type=husk]
kill @e[type=slime]
kill @e[type=item]
fill 100 -60 0 140 -56 40 air
fill 100 -61 0 140 -61 40 grass_block
fill 100 -60 0 140 -58 0 glass
fill 100 -57 14 112 -57 40 glass
fill 100 -60 40 140 -58 40 glass
fill 100 -60 0 100 -58 40 glass
fill 140 -60 0 140 -58 40 glass
fill 112 -60 0 112 -58 40 glass
fill 126 -60 0 126 -58 40 glass
fill 100 -60 14 140 -58 14 glass
# Oso polar: una osa y un osezno, como al generarse el mundo.
summon polar_bear 104 -60 5 {Tags:["bntest","pb_mom"],PersistenceRequired:1b}
summon polar_bear 108 -60 9 {Age:-24000,Tags:["bntest","pb_cub"],PersistenceRequired:1b}
# Zorro: pareja en celo, y un husk quieto para lastimar al cachorro.
summon fox 116 -60 5 {Tags:["bntest","fox_a"],PersistenceRequired:1b,InLove:600}
summon fox 118 -60 5 {Tags:["bntest","fox_b"],PersistenceRequired:1b,InLove:600}
summon husk 122 -60 10 {Tags:["bntest","husk"],NoAI:1b,PersistenceRequired:1b,Health:20f}
# Panda: con hambre, entre cuatro canas de bambu de 4.
summon panda 133 -60 7 {Tags:["bntest","panda"],PersistenceRequired:1b,MainGene:"normal",HiddenGene:"normal"}
fill 130 -60 4 130 -57 4 bamboo
fill 136 -60 4 136 -57 4 bamboo
fill 130 -60 10 130 -57 10 bamboo
fill 136 -60 10 136 -57 10 bamboo
# Rana: charco y techo de vidrio (salta las paredes). El slime llega con t_sp_hit; la rana tarda un par de minutos en cazar.
fill 103 -61 18 109 -61 24 water
summon frog 105 -60 26 {Tags:["bntest","frog"],PersistenceRequired:1b}
schedule function bntest:t_sp_hit 600t
schedule function bntest:t_sp_r 1800t
tellraw @a "[T7 especies] empieza"
