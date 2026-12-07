#!/usr/bin/env bash
set -euo pipefail

source_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
work=$(mktemp -d "${TMPDIR:-/tmp}/jpa-slice-check.XXXXXX")
trap 'rm -rf -- "$work"' EXIT
export MAVEN_OPTS="${MAVEN_OPTS:-} -Duser.language=en -Duser.country=US"
mvn_exec="${MVN:-mvn}"

cp -R "$source_dir/shared" "$work/"
for module in boot3 boot4; do
    mkdir -p "$work/$module"
    cp -R "$source_dir/$module/src" "$work/$module/"
    cp "$source_dir/$module/pom.xml" "$work/$module/"
done
test_file=src/test/java/example/pdm/jpa/PurchaseOrderRepositoryTest.java

old_import=org.springframework.boot.test.autoconfigure.orm.jpa
new_import=org.springframework.boot.data.jpa.test.autoconfigure
old_starter=spring-boot-starter-test
new_starter=spring-boot-starter-data-jpa-test

mkdir -p "$work/boot4-old-import/$(dirname -- "$test_file")"
cp "$work/boot4/pom.xml" "$work/boot4-old-import/pom.xml"
cp "$work/boot3/$test_file" "$work/boot4-old-import/$test_file"
sed 's|import org\.springframework\.boot\.test\.autoconfigure\.orm\.jpa\.DataJpaTest;|import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;|' \
    "$work/boot3/$test_file" |
    cmp - "$work/boot4/$test_file"

mkdir -p "$work/boot4-generic-starter/$(dirname -- "$test_file")"
sed "s|<artifactId>$new_starter</artifactId>|<artifactId>$old_starter</artifactId>|" \
    "$work/boot4/pom.xml" > "$work/boot4-generic-starter/pom.xml"
cp "$work/boot4/$test_file" "$work/boot4-generic-starter/$test_file"

keep_log() {
    if [[ -n "${LOG_DIR:-}" ]]; then
        mkdir -p -- "$LOG_DIR"
        cp -- "$1" "$LOG_DIR/"
    fi
}

positive() {
    local module=$1 log
    shift
    log="$work/$module.log"
    if ! "$mvn_exec" -B -ntp -Dstyle.color=never "$@" -f "$work/$module/pom.xml" test > "$log" 2>&1; then
        keep_log "$log"
        cat "$log" >&2
        return 1
    fi
    keep_log "$log"
    grep -F 'Tests run: 2, Failures: 0, Errors: 0, Skipped: 0' "$log" | tail -n 1
    grep -F 'BUILD SUCCESS' "$log" | tail -n 1
}

negative() {
    local module=$1 expected_package=$2 log
    shift 2
    log="$work/$module.log"
    if "$mvn_exec" -B -ntp -Dstyle.color=never "$@" -f "$work/$module/pom.xml" test-compile > "$log" 2>&1; then
        keep_log "$log"
        printf 'Unexpected test compilation success: %s\n' "$module" >&2
        return 1
    fi
    keep_log "$log"
    if ! grep -qF ':testCompile (default-testCompile)' "$log" ||
       ! grep -qF "package $expected_package does not exist" "$log" ||
       ! grep -Eq 'symbol:[[:space:]]+class DataJpaTest' "$log"; then
        cat "$log" >&2
        printf 'Failure did not match the planned missing test annotation: %s\n' "$module" >&2
        return 1
    fi
    grep -Fm 1 "package $expected_package does not exist" "$log" | sed 's|.*/PurchaseOrderRepositoryTest.java|[ERROR] PurchaseOrderRepositoryTest.java|'
    grep -Em 1 'symbol:[[:space:]]+class DataJpaTest' "$log"
    printf '%s\n' 'Expected testCompile failure verified.'
}

printf '%s\n' '--- 1. Boot 3.5.16: old import and generic test starter ---'
positive boot3 "$@"
printf '\n%s\n' '--- 2. Boot 4.0.10: old import with the JPA test starter ---'
negative boot4-old-import "$old_import" "$@"
printf '\n%s\n' '--- 3. Boot 4.0.10: new import but generic test starter only ---'
negative boot4-generic-starter "$new_import" "$@"
printf '\n%s\n' '--- 4. Boot 4.0.10: new import and JPA test starter ---'
positive boot4 "$@"
