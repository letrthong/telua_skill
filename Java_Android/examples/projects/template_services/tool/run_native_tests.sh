#!/usr/bin/env bash
#
# run_native_tests.sh — run template_services unit tests on the host JVM.
#
# No AOSP tree, emulator or device required: compiles the pure-Java core, the
# platform mocks and the unit tests with javac, then executes them via
# JUnitCore. Mockito-based tests are included only when all Mockito runtime
# dependencies (byte-buddy, byte-buddy-agent, objenesis) are available.
#
# Usage:
#   tool/run_native_tests.sh            # compile + run
#   tool/run_native_tests.sh --clean    # remove build output
#
# Jar discovery precedence: 1) env var  2) well-known local paths  3) ~/.m2
#   JUNIT_JAR, HAMCREST_JAR, MOCKITO_JAR, BYTEBUDDY_JAR, BYTEBUDDY_AGENT_JAR, OBJENESIS_JAR
#
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
MODULE_DIR="$(dirname "$SCRIPT_DIR")"
OUT_DIR="$MODULE_DIR/tool/out"
CLASSES_DIR="$OUT_DIR/classes"

info() { printf '[native-test] %s\n' "$*"; }
warn() { printf '[native-test] WARNING: %s\n' "$*"; }
die()  { printf '[native-test] ERROR: %s\n' "$*" >&2; exit 1; }

command -v javac >/dev/null 2>&1 || die "javac not found — install a JDK (11+)."

if [[ "${1:-}" == "--clean" ]]; then
  rm -rf "$OUT_DIR"
  info "cleaned $OUT_DIR"
  exit 0
fi

# --- helpers -------------------------------------------------------------------
first_existing() {
  local candidate
  for candidate in "$@"; do
    if [[ -f "$candidate" ]]; then
      printf '%s\n' "$candidate"
      return 0
    fi
  done
  return 1
}

# resolve_jar VAR_NAME GLOB fallback_dir...
# precedence: existing env value -> find under fallback dirs
resolve_jar() {
  local var="$1" glob="$2"; shift 2
  local val="${!var:-}"
  if [[ -n "$val" ]]; then
    [[ -f "$val" ]] || die "$var points to a missing file: $val"
    printf '%s\n' "$val"
    return 0
  fi
  local dir hit
  for dir in "$@"; do
    if [[ -d "$dir" ]]; then
      hit="$(find "$dir" -maxdepth 6 -name "$glob" -print -quit 2>/dev/null || true)"
      if [[ -n "$hit" ]]; then
        printf '%s\n' "$hit"
        return 0
      fi
    fi
  done
  return 1
}

# --- required jars ---------------------------------------------------------------
JUNIT_JAR="$(resolve_jar JUNIT_JAR 'junit-4*.jar' \
  /tmp/svs_5501596/src/libs "$HOME/.m2/repository" /usr/share/java)" \
  || die "junit jar not found — export JUNIT_JAR=/path/to/junit-4.13.2.jar"

HAMCREST_JAR="$(resolve_jar HAMCREST_JAR 'hamcrest*.jar' \
  /media/RAID0_4x14_A/yqg81hc/AOSP/out/soong/.intermediates/external/hamcrest/hamcrest-core \
  "$HOME/.m2/repository" /usr/share/java)" \
  || die "hamcrest jar not found — export HAMCREST_JAR=/path/to/hamcrest-core-1.3.jar"

info "junit    : $JUNIT_JAR"
info "hamcrest : $HAMCREST_JAR"

# --- optional mockito stack -------------------------------------------------------
MOCKITO_CP=""
MOCKITO_JAR="$(resolve_jar MOCKITO_JAR 'mockito-core-*.jar' \
  /tmp/svs_5501596/tests/swut/prebuilts/mockito /tmp/svs_5501596/src/libs "$HOME/.m2/repository")" || true
BYTEBUDDY_JAR="$(resolve_jar BYTEBUDDY_JAR 'byte-buddy-*.jar' "$HOME/.m2/repository")" || true
BYTEBUDDY_AGENT_JAR="$(resolve_jar BYTEBUDDY_AGENT_JAR 'byte-buddy-agent-*.jar' "$HOME/.m2/repository")" || true
OBJENESIS_JAR="$(resolve_jar OBJENESIS_JAR 'objenesis-*.jar' "$HOME/.m2/repository")" || true

if [[ -n "$MOCKITO_JAR" && -n "$BYTEBUDDY_JAR" && -n "$BYTEBUDDY_AGENT_JAR" && -n "$OBJENESIS_JAR" ]]; then
  MOCKITO_CP=":$MOCKITO_JAR:$BYTEBUDDY_JAR:$BYTEBUDDY_AGENT_JAR:$OBJENESIS_JAR"
  info "mockito  : $MOCKITO_JAR (Mockito tests enabled)"
else
  warn "mockito runtime deps incomplete — Mockito-based tests will be skipped."
  warn "provide MOCKITO_JAR, BYTEBUDDY_JAR, BYTEBUDDY_AGENT_JAR, OBJENESIS_JAR to enable them."
fi

# --- compile ----------------------------------------------------------------------
rm -rf "$CLASSES_DIR"
mkdir -p "$CLASSES_DIR"

mapfile -t CORE_SRCS < <(
  find "$MODULE_DIR/src" \
       "$MODULE_DIR/platform_mocks" \
       "$MODULE_DIR/tool/native" \
       -name '*.java' | sort
)
[[ ${#CORE_SRCS[@]} -gt 0 ]] || die "no core sources found"

info "compiling core + platform_mocks (${#CORE_SRCS[@]} files)..."
javac -encoding UTF-8 -d "$CLASSES_DIR" "${CORE_SRCS[@]}"

# NOTE: test sources live under impl/ but declare package com.example.service.core
TEST_SRCS=("$MODULE_DIR/tests/src/com/example/service/core/impl/FakeVehicleHalClientInheritanceTest.java")
TEST_CLASSES=(com.example.service.core.FakeVehicleHalClientInheritanceTest)

if [[ -n "$MOCKITO_CP" ]]; then
  TEST_SRCS+=("$MODULE_DIR/tests/src/com/example/service/core/impl/VehicleControlManagerTest.java")
  TEST_CLASSES+=(com.example.service.core.VehicleControlManagerTest)
fi

info "compiling tests (${#TEST_SRCS[@]} files)..."
javac -encoding UTF-8 -d "$CLASSES_DIR" \
  -cp "$CLASSES_DIR:$JUNIT_JAR:$HAMCREST_JAR$MOCKITO_CP" \
  "${TEST_SRCS[@]}"

# --- run ----------------------------------------------------------------------------
info "running ${#TEST_CLASSES[@]} test class(es)..."
java -cp "$CLASSES_DIR:$JUNIT_JAR:$HAMCREST_JAR$MOCKITO_CP" \
  org.junit.runner.JUnitCore "${TEST_CLASSES[@]}"

info "ALL TESTS PASSED"
