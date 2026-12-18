# usage: lt.sh <loader> <world>   runs t_sp + t_frog on a copy of run/<world> with that loader's server
L=$1; W=$2
S="$(cd "$(dirname "$0")" && pwd)"
R="$(git -C "$S" rev-parse --show-toplevel)"
export JAVA_HOME="$(cygpath -w ~/.gradle/jdks/eclipse_adoptium-21-amd64-windows.2)"
[ -n "$JDK" ] && export JAVA_HOME="$JDK"
cd "$R/run" && rm -rf "$W-lt" && cp -r "$W" "$W-lt" && rm -rf "$W-lt/datapacks/bntest" && cp -r "$R/tools/bntest" "$W-lt/datapacks/bntest" && sed -i "s/^level-name=.*/level-name=$W-lt/" server.properties
cd "$R" && (./gradlew :$L:runServer > "$S/lt-$L.log" 2>&1 &)
for i in $(seq 1 400); do grep -qE "Done \(" "$S/lt-$L.log" && break; grep -qE "BUILD FAILED|Crash Report|MixinApplyError|InvalidInjectionException|InjectionError" "$S/lt-$L.log" && { echo "SERVER FAILED"; grep -E "Exception|Error|FAILED" "$S/lt-$L.log" | head -15; break; }; sleep 1; done
grep -q "Done (" "$S/lt-$L.log" || exit 1
KEY=ForgeData; [ "$L" = neoforge ] && KEY=NeoForgeData
cd "$S" && python rcon.py "data get entity @e[tag=pb_cub,limit=1] $KEY.BabyNeeds.Stage" | cut -c1-160
sed "s/ForgeData\./$KEY./g" sptest.sh > "sptest-$L.sh"; bash "sptest-$L.sh" 2>&1 | grep -v "^$" | sed 's/has the following entity data//' | cut -c1-170
echo "log errors: $(grep -ciE 'exception|/ERROR' "$S/lt-$L.log")"; grep -iE 'exception' "$S/lt-$L.log" | head -3
python rcon.py stop >/dev/null; sleep 12
cd "$R/run" && sed -i "s/^level-name=.*/level-name=world-server/" server.properties && rm -rf "$W-lt"
