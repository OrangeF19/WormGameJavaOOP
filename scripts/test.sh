#!/usr/bin/env bash
# Compiles and runs all JUnit 5 tests. Downloads JUnit and JavaFX on first use.
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
source "$SCRIPT_DIR/common.sh"
cd "$SCRIPT_DIR/.."

resolve_jdk
classpath_sep
ensure_javafx
ensure_junit
JFX_CP="$(jfx_classpath)"

rm -rf build/classes build/test-classes
mkdir -p build/classes build/test-classes

find src/main/java -name '*.java' > build/main-sources.txt
find src/test/java -name '*.java' > build/test-sources.txt

"$JDK_BIN/javac" --release 21 -cp "$JFX_CP" -d build/classes @build/main-sources.txt
if [ -d src/main/resources ]; then
  cp -r src/main/resources/. build/classes/
fi
"$JDK_BIN/javac" --release 21 -cp "build/classes${SEP}${JUNIT_JAR}" \
  -d build/test-classes @build/test-sources.txt

"$JDK_BIN/java" -jar "$JUNIT_JAR" execute \
  -cp "build/classes${SEP}build/test-classes" \
  --scan-class-path --details=summary --disable-banner
