#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"
mvn=("${MVN:-mvn}")
if [[ "${MAVEN_OFFLINE:-0}" == 1 ]]; then mvn+=(-o); fi
mvn+=(-B -ntp)
"${mvn[@]}" test
