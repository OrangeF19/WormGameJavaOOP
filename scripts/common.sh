#!/usr/bin/env bash
# Shared helpers for the build/run/test scripts.

JFX_VERSION="21.0.13"
JFX_DIR=".tools/javafx"
JUNIT_VERSION="1.10.2"
JUNIT_JAR=".tools/junit-platform-console-standalone-${JUNIT_VERSION}.jar"

resolve_jdk() {
  if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
    JDK_BIN="$JAVA_HOME/bin"
  elif command -v javac >/dev/null 2>&1; then
    JDK_BIN="$(dirname "$(command -v javac)")"
  else
    echo "ERROR: JDK 17+ not found. Set JAVA_HOME or add javac/java to PATH." >&2
    exit 1
  fi
}

classpath_sep() {
  case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*) SEP=';' ;;
    *) SEP=':' ;;
  esac
}

ensure_javafx() {
  mkdir -p "$JFX_DIR"
  for module in javafx-base javafx-graphics javafx-controls javafx-media; do
    local jar="$JFX_DIR/${module}-${JFX_VERSION}-win.jar"
    if [ ! -f "$jar" ]; then
      curl -sL -o "$jar" \
        "https://repo1.maven.org/maven2/org/openjfx/${module}/${JFX_VERSION}/${module}-${JFX_VERSION}-win.jar"
    fi
  done
}

jfx_classpath() {
  echo "$JFX_DIR"/*.jar | tr ' ' "$SEP"
}

ensure_junit() {
  if [ ! -f "$JUNIT_JAR" ]; then
    mkdir -p .tools
    curl -sL -o "$JUNIT_JAR" \
      "https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/${JUNIT_VERSION}/junit-platform-console-standalone-${JUNIT_VERSION}.jar"
  fi
}
