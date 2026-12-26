#!/usr/bin/env bash
# Builds a standalone Windows executable (app-image) at dist/WormGame/WormGame.exe.
# Requirements: JDK 17+ (with javac, jar and jpackage). Maven is not required.
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
source "$SCRIPT_DIR/common.sh"
cd "$SCRIPT_DIR/.."

resolve_jdk
classpath_sep
ensure_javafx
JFX_CP="$(jfx_classpath)"

rm -rf build dist
mkdir -p build/classes build/jar

find src/main/java -name '*.java' > build/main-sources.txt
"$JDK_BIN/javac" --release 21 -cp "$JFX_CP" -d build/classes @build/main-sources.txt
if [ -d src/main/resources ]; then
  cp -r src/main/resources/. build/classes/
fi
"$JDK_BIN/jar" --create --file build/jar/WormGameJavaOOP.jar \
  --main-class com.wurm.Main -C build/classes .

# Bundle the JavaFX jars next to the app jar so jpackage puts them on the classpath.
cp "$JFX_DIR"/*.jar build/jar/

"$JDK_BIN/jpackage" \
  --type app-image \
  --name WormGame \
  --app-version 1.0.0 \
  --input build/jar \
  --main-jar WormGameJavaOOP.jar \
  --main-class com.wurm.Main \
  --dest dist

echo "Built: dist/WormGame/WormGame.exe"
