#!/usr/bin/env bash
# Copyright (c) 2026 Light (Alessandro Maule). Tutti i diritti riservati. Software proprietario.
# Uso: ./build.sh [build|test|clean]   (solo JDK: javac + jar)
set -Eeuo pipefail
cd "$(dirname "$0")"
cmd="${1:-build}"
case "$cmd" in
  clean) rm -rf out ;;
  build)
    rm -rf out/classes && mkdir -p out/classes
    mapfile -t MAIN_SRC < <(find src/main/java -name '*.java')
    javac --release 25 -Xlint:all -Werror -d out/classes "${MAIN_SRC[@]}"
    cp rules/default.rules out/classes/default.rules
    jar --create --file out/sentinella.jar --main-class sentinella.Main -C out/classes .
    echo "creato out/sentinella.jar" ;;
  test)
    rm -rf out/test && mkdir -p out/test
    mapfile -t TEST_SRC < <(find src/main/java src/test/java -name '*.java')
    javac --release 25 -Xlint:all -Werror -d out/test "${TEST_SRC[@]}"
    cp rules/default.rules out/test/default.rules
    java -cp out/test sentinella.Tests ;;
  *) echo "uso: $0 [build|test|clean]" >&2; exit 2 ;;
esac
