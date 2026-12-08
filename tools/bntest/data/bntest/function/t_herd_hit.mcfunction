function bntest:t_herd_log
execute as @p at @s run damage @e[tag=herd,limit=1,sort=nearest] 1 minecraft:player_attack by @s
tellraw @a "[T5 manada] GOLPE a la vaca mas cercana"
schedule function bntest:t_herd_log 60t append
schedule function bntest:t_herd_log 160t append
schedule function bntest:t_herd_log 300t append
schedule function bntest:t_herd_log 500t append
schedule function bntest:t_herd_log 800t append
