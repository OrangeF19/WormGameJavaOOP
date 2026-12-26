#!/usr/bin/env bash
# Compiles and starts the game (JavaFX by default, console with --console).
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
source "$SCRIPT_DIR/common.sh"
cd "$SCRIPT_DIR/.."

resolve_jdk
classpath_sep
ensure_javafx
JFX_CP="$(jfx_classpath)"

mkdir -p build/classes
find src/main/java -name '*.java' > build/main-sources.txt
"$JDK_BIN/javac" --release 21 -cp "$JFX_CP" -d build/classes @build/main-sources.txt
if [ -d src/main/resources ]; then
  cp -r src/main/resources/. build/classes/
fi

exec "$JDK_BIN/java" -cp "build/classes${SEP}${JFX_CP}" com.wurm.Main "$@"
