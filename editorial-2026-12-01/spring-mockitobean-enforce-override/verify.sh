#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"
mvn=("${MVN:-mvn}")
if [[ "${MAVEN_OFFLINE:-0}" == 1 ]]; then mvn+=(-o); fi
mvn+=(-B -ntp)
"${mvn[@]}" test
log=$(mktemp)
trap 'rm -f -- "$log"' EXIT
if "${mvn[@]}" -Dtest=StrictTypoSpec test >"$log" 2>&1; then
    echo "The strict case should fail during Spring context creation" >&2
    exit 1
fi
if ! grep -E -m 1 "Unable to override bean.*shipingRates|no bean with name.*shipingRates" "$log"; then
    cat "$log" >&2
    exit 1
fi
