# usage: carry.sh <prev version> <version>
# Builds feat/multiloader-<version> from the multi-loader branch of <prev version>, then replays
# the Forge-only changes between the two version branches (src/) onto the split layout.
P=$1; V=$2
cd "$(git -C "$(dirname "$0")" rev-parse --show-toplevel)" && git checkout -q $V && git pull -q && git checkout -q -b feat/multiloader-$V || exit 1
git rm -rq build.gradle src && git checkout feat/multiloader-$P -- buildSrc common fabric forge neoforge settings.gradle gradle/wrapper
# Forge-module props from the version branch, multi-loader block from the previous ML branch.
git show feat/multiloader-$P:gradle.properties | sed -n '/^## Multi-loader/,$p' > /tmp/ml.props
git diff --binary --no-renames $P $V -- src \
 | sed -E 's#(a|b)/src/main/java/com/babyneeds/(BabyNeedsClient|MurkyWaterRendering)\.java#\1/forge/src/main/java/com/babyneeds/forge/\2.java#g;
           s#(a|b)/src/main/(resources|templates)/META-INF/mods\.toml#\1/forge/src/main/resources/META-INF/mods.toml#g;
           s#(a|b)/src/#\1/common/src/#g' > /tmp/carry.patch
git apply -3 --index /tmp/carry.patch 2>&1 | grep -vE "^Applied patch|^Falling back|^Checking|cleanly" 
echo "--- carry done; ML props block in /tmp/ml.props"
