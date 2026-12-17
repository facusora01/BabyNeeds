# usage: sptest.sh <world>  (server must be running)
S="$(cd "$(dirname "$0")" && pwd)"; cd "$S"
python rcon.py "forceload add 100 0 140 40" "reload" "function bntest:t_sp" >/dev/null
sleep 40
python rcon.py "data get entity @e[tag=pb_cub,limit=1] ForgeData.BabyNeeds.Mother" "data get entity @e[tag=pb_mom,limit=1] UUID" "data get entity @e[tag=pb_mom,limit=1] ForgeData.BabyNeeds.Milk" "execute if entity @e[tag=foxcub]" "data get entity @e[tag=husk,limit=1] Health"
sleep 60
python rcon.py "data get entity @e[tag=husk,limit=1] Health" "data get entity @e[tag=pb_mom,limit=1] ForgeData.BabyNeeds.Nutrition" "execute if entity @e[type=item,nbt={Item:{id:\"minecraft:cod\"}}]" "data get entity @e[tag=panda,limit=1] ForgeData.BabyNeeds.Nutrition" "execute if block 130 -60 4 bamboo" "execute if block 136 -60 4 bamboo" "execute if block 130 -59 4 bamboo" "execute if block 136 -59 4 bamboo" "execute if block 130 -59 10 bamboo" "execute if block 136 -59 10 bamboo"
python rcon.py "function bntest:t_frog" >/dev/null
sleep 120
python rcon.py "data get entity @e[tag=frog,limit=1] ForgeData.BabyNeeds.Nutrition"
