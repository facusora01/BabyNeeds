execute as @e[type=axolotl] if data entity @s ForgeData.BabyNeeds.Mother run tag @s add axbaby
tellraw @a ["[T7 ajolote] crias con madre: ",{"nbt":"UUID","entity":"@e[tag=axbaby]"}]
tp @e[type=axolotl,tag=bntest] 5.5 -61.5 39.5
tp @e[tag=axbaby] 12.5 -61.5 46.5
function bntest:t_axo_log
schedule function bntest:t_axo_log 10t append
schedule function bntest:t_axo_log 20t append
schedule function bntest:t_axo_log 30t append
schedule function bntest:t_axo_log 40t append
schedule function bntest:t_axo_log 50t append
schedule function bntest:t_axo_log 60t append
schedule function bntest:t_axo_log 80t append
schedule function bntest:t_axo_log 100t append
