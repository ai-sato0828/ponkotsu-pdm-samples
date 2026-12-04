#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"
mvn=("${MVN:-mvn}")
if [[ "${MAVEN_OFFLINE:-0}" == 1 ]]; then mvn+=(-o); fi
mvn+=(-B -ntp)
env -u SPRING_APPLICATION_JSON -u DEMO_IMPORT_LIMIT -u SPRING_PROFILES_ACTIVE "${mvn[@]}" test
env -u SPRING_APPLICATION_JSON -u SPRING_PROFILES_ACTIVE DEMO_IMPORT_LIMIT=99 "${mvn[@]}" \
    -Dtest=ProfileImportLimitTest,PinnedImportLimitTest test
