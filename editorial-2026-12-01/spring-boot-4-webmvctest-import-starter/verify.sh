#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"
mvn=("${MVN:-mvn}")
if [[ "${MAVEN_OFFLINE:-0}" == 1 ]]; then mvn+=(-o); fi
mvn+=(-B -ntp)
"${mvn[@]}" -f boot3/pom.xml test
if [[ "${1:-}" == --boot3-only ]]; then exit 0; fi
"${mvn[@]}" -f boot4/pom.xml test

work=$(mktemp -d)
trap 'rm -rf -- "$work"' EXIT
for case_name in old-import missing-starter; do
    mkdir -p "$work/$case_name"
    cp boot4/pom.xml "$work/$case_name/"
    cp -R boot4/src "$work/$case_name/"
done
test_code=src/test/java/example/pdm/OrderQuoteHttpTest.java
sed 's/org.springframework.boot.webmvc.test.autoconfigure/org.springframework.boot.test.autoconfigure.web.servlet/'     "boot4/$test_code" > "$work/old-import/$test_code"
sed 's/spring-boot-starter-webmvc-test/spring-boot-starter-test/'     boot4/pom.xml > "$work/missing-starter/pom.xml"

for case_name in old-import missing-starter; do
    log="$work/$case_name.log"
    if "${mvn[@]}" -f "$work/$case_name/pom.xml" test-compile > "$log" 2>&1; then
        echo "$case_name: expected compilation failure" >&2
        exit 1
    fi
    case "$case_name" in
        old-import) package=org.springframework.boot.test.autoconfigure.web.servlet ;;
        missing-starter) package=org.springframework.boot.webmvc.test.autoconfigure ;;
    esac
    if ! grep -E -m 1 "package $package does not exist|パッケージ$package[[:space:]]*は存在しません" "$log"; then
        cat "$log" >&2
        exit 1
    fi
    echo "$case_name: verified"
done
