# usage: lc.sh <loader> <world> <shotdir>   server + client joined to it, pose/mud/water scene, screenshots
L=$1; W=$2; O=$3
S="$(cd "$(dirname "$0")" && pwd)"
R="$(git -C "$S" rev-parse --show-toplevel)"
export JAVA_HOME="$(cygpath -w ~/.gradle/jdks/eclipse_adoptium-21-amd64-windows.2)"
[ -n "$JDK" ] && export JAVA_HOME="$JDK"
cd "$R/run" && rm -rf "$W-lc" && cp -r "$W" "$W-lc" && rm -rf "$W-lc/datapacks/bntest" && cp -r "$R/tools/bntest" "$W-lc/datapacks/bntest" && sed -i "s/^level-name=.*/level-name=$W-lc/" server.properties
cd "$R" && cp $L/build.gradle "$S/lc-build.bak"
case $L in
 forge) python - <<'PY'
p='forge/build.gradle'; s=open(p).read(); s=s.replace("args '--username=Developer'","args '--username=Dev', '--quickPlayMultiplayer', 'localhost:25565'",1); open(p,'w').write(s)
PY
 ;;
 neoforge) python - <<'PY'
p='neoforge/build.gradle'; s=open(p).read(); s=s.replace("            client()\n","            client()\n            programArguments.addAll '--quickPlayMultiplayer', 'localhost:25565', '--username', 'Dev'\n",1); open(p,'w').write(s)
PY
 ;;
 fabric) python - <<'PY'
p='fabric/build.gradle'; s=open(p).read(); s=s.replace("            client()\n","            client()\n            programArgs '--quickPlayMultiplayer', 'localhost:25565', '--username', 'Dev'\n",1); open(p,'w').write(s)
PY
 ;;
esac
(./gradlew :$L:runServer > "$S/lc-srv-$L.log" 2>&1 &)
for i in $(seq 1 400); do grep -q "Done (" "$S/lc-srv-$L.log" && break; sleep 1; done
(./gradlew :$L:runClient > "$S/lc-cli-$L.log" 2>&1 &)
sleep 20; cp "$S/lc-build.bak" $L/build.gradle
cd "$S"
for i in $(seq 1 200); do python rcon.py list 2>/dev/null | grep -q "Dev" && break; grep -qE "Crash Report|BUILD FAILED|MixinApplyError|InvalidInjectionException" lc-cli-$L.log && { echo "CLIENT FAILED"; grep -E "MixinApplyError|InvalidInjection|Caused by|Exception" lc-cli-$L.log | head -8; break; }; sleep 2; done
python rcon.py list | cut -c1-80
KEY=ForgeData; [ "$L" = neoforge ] && KEY=NeoForgeData
if python rcon.py list | grep -q Dev; then
sleep 25
python rcon.py "op Dev" "execute as Dev at Dev run function bntest:s_ref" >/dev/null; sleep 4
python rcon.py "execute as Dev at Dev run function bntest:s_paw" "execute positioned 104.5 -60 5.5 run babyneeds pose lying" "summon pig 128.5 -60 5.5 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[-90f,0f]}" "fill 120 -61 10 128 -61 14 water" "fill 122 -62 11 126 -62 13 mud" >/dev/null; sleep 2
python rcon.py "execute positioned 128.5 -60 5.5 run babyneeds pose sitting" "summon pig 124.5 -60 18.5 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Rotation:[-90f,0f],Tags:[\"mudpig\"]}" >/dev/null; sleep 2
python rcon.py "data modify entity @e[tag=mudpig,limit=1] $KEY.BabyNeeds.Muddiness set value 1.0d" "tp Dev 110.5 -59.5 11 180 15" >/dev/null; sleep 5; python shot2.py $O/a.png
python rcon.py "tp Dev 127.5 -58 21.5 135 30" >/dev/null; sleep 4; python shot2.py $O/b.png
fi
echo "client log errors: $(grep -ciE 'exception|/ERROR' lc-cli-$L.log)"
python rcon.py "kick Dev" stop >/dev/null; sleep 12
powershell -NoProfile -Command "Get-CimInstance Win32_Process -Filter \"Name='java.exe'\" | Where-Object { \$_.CommandLine -match 'quickPlayMultiplayer|devlaunch|loom-cache.launch.cfg' -and \$_.CommandLine -notmatch 'GradleDaemon|gradle-wrapper' } | ForEach-Object { Stop-Process -Id \$_.ProcessId -Force }"
cd "$R/run" && sed -i "s/^level-name=.*/level-name=world-server/" server.properties && rm -rf "$W-lc"
