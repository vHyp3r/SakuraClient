#!/usr/bin/env bash
# Builds every project with plain javac and runs the self test.
# No network needed. Use ./gradlew when you add the Minecraft dependency.
set -euo pipefail
cd "$(dirname "$0")"

JAVAC="${JAVAC:-javac}"
JAVA="${JAVA:-java}"
OUT="out"

rm -rf "$OUT"
mkdir -p "$OUT"
find core modules-legit modules-ghost modules-anarchy-bedrock modules-anarchy-java \
     modules-modern-bedrock modules-modern-java selftest \
     -name '*.java' > "$OUT/sources.txt"
# platform-java needs the Minecraft/Fabric classpath (Fabric Loom); it builds with ./gradlew build.
# platform-bedrock is a shape too; it is not compiled here until a host is available.

echo "compiling $(wc -l < "$OUT/sources.txt") files"
"$JAVAC" -encoding UTF-8 -Xlint:all -Xlint:-serial -d "$OUT" "@$OUT/sources.txt"

echo "running self test"
"$JAVA" -cp "$OUT" io.sakura.subseries.selftest.SelfTest

if [ "${1:-}" = "console" ]; then
  shift || true
  exec "$JAVA" -cp "$OUT" io.sakura.subseries.selftest.DevConsole "${1:-JAVA}"
fi
