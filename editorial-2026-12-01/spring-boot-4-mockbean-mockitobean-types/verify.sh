#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")"
export MAVEN_OPTS="${MAVEN_OPTS:-} -Duser.language=en -Duser.country=US"
mvn_exec="${MVN:-mvn}"
for module in boot3 boot4; do
  printf '\n--- %s: positive test ---\n' "$module"
  "$mvn_exec" -B "$@" -f "$module/pom.xml" test
done

work="$(mktemp -d)"
trap 'rm -rf -- "$work"' EXIT
test_file=src/test/java/example/pdm/DeliveryQuoteServiceTest.java
cp -R common "$work/common"
for case in old-import annotation-name-only single-class; do
  module="$work/$case"
  mkdir -p "$module/$(dirname "$test_file")"
  cp boot4/pom.xml "$module/pom.xml"
  case "$case" in
    old-import)
      cp "boot3/$test_file" "$module/$test_file"
      error='package org\.springframework\.boot\.test\.mock\.mockito does not exist'
      ;;
    annotation-name-only)
      sed 's/@MockitoBean(types = {/@MockitoBean({/' "boot4/$test_file" > "$module/$test_file"
      error='annotation value not of an allowable type'
      ;;
    single-class)
      sed 's/@MockitoBean(types = {StockGateway.class, DeliveryGateway.class})/@MockitoBean(StockGateway.class)/' \
        "boot4/$test_file" > "$module/$test_file"
      error='incompatible types.*Class.*cannot be converted to.*String'
      ;;
  esac
  log="$work/$case.log"
  printf '\n--- %s: expected compile error ---\n' "$case"
  if "$mvn_exec" -B "$@" -f "$module/pom.xml" test-compile > "$log" 2>&1; then
    cat "$log"
    printf 'Unexpected compile success: %s\n' "$case" >&2
    exit 1
  fi
  if ! grep -Em 1 "$error" "$log"; then
    cat "$log"
    printf 'Expected compiler error was not found: %s\n' "$case" >&2
    exit 1
  fi
  printf '%s: verified\n' "$case"
done
