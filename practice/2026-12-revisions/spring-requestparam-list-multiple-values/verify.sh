#!/bin/sh
set -eu
cd "$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
maven=${MAVEN:-mvn}
"$maven" --batch-mode --no-transfer-progress "$@" test
