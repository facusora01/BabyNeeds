fill 35 -60 18 51 -60 34 air replace dead_bush
fill 31 -61 14 55 -61 38 sand replace grass_block
fill 31 -61 14 55 -61 38 sand replace babyneeds:grazed_dirt
fill 31 -61 14 55 -61 38 sand replace dirt
fill 39 -60 28 39 -60 28 air
fill 36 -59 19 50 -59 19 oak_fence
fill 36 -59 33 50 -59 33 oak_fence
fill 36 -59 19 36 -59 33 oak_fence
fill 50 -59 19 50 -59 33 oak_fence
kill @e[type=camel]
summon camel 40 -60 25 {Tags:["bntest","cam"],PersistenceRequired:1b}
summon camel 43 -60 28 {Tags:["bntest","cam"],PersistenceRequired:1b}
schedule function bntest:t_camel_hungry 20t
tellraw @a "[T6 camello] empieza: sin arbustos ni pasto, dos camellos con nutricion 30"
schedule function bntest:t_camel_r 1200t
