#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
BUILD_DIR="build/test-classes"
rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR"
mapfile -t SOURCES < <(find src test -name '*.java' -type f | sort)
javac --release 21 -Xlint:all -d "$BUILD_DIR" "${SOURCES[@]}"
echo
echo '===== Acceptance scenarios ====='
java -cp "$BUILD_DIR" ui.Main --acceptance
echo
echo '===== Comprehensive scenarios ====='
java -cp "$BUILD_DIR" ui.ComprehensiveScenarioRunner
