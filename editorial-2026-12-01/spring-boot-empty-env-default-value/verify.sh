#!/bin/sh
set -eu
cd "$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
maven=${MAVEN:-mvn}
java_cmd=${JAVA:-java}
"$maven" --batch-mode --no-transfer-progress "$@" package
jar="target/env-empty-1.0.0.jar"
check() {
  label=$1
  expected=$2
  shift 2
  output=$("$@")
  actual=$(printf '%s\n' "$output" | awk '/^RESULT /{print}')
  if [ "$actual" != "$expected" ]; then
    printf '%s
' "$label: expected $expected; got $actual" >&2
    exit 1
  fi
  printf '%s %s
' "$label" "$actual"
}
check unset 'RESULT present=false injected=<default> normalized=<default>' env -u DEMO_WAREHOUSE "$java_cmd" -jar "$jar"
check empty 'RESULT present=true injected=<> normalized=<default>' env DEMO_WAREHOUSE= "$java_cmd" -jar "$jar"
check value 'RESULT present=true injected=<east> normalized=<east>' env DEMO_WAREHOUSE=east "$java_cmd" -jar "$jar"
check whitespace 'RESULT present=true injected=<  > normalized=<default>' env DEMO_WAREHOUSE='  ' "$java_cmd" -jar "$jar"
