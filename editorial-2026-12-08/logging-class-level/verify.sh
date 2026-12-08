#!/bin/sh
set -eu
cd "$(dirname "$0")"

maven=${MAVEN_BIN:-mvn}
if [ -n "${JAVA_BIN:-}" ]; then
    java_bin=$JAVA_BIN
elif [ -n "${JAVA_HOME:-}" ]; then
    java_bin=$JAVA_HOME/bin/java
else
    java_bin=$(command -v java)
fi

"$maven" -B "$@" package
root=$(pwd)
jar=$root/target/logging-class-level-1.0.0.jar
log_dir=$root/target/probe-logs
mkdir -p "$log_dir"
work=$(mktemp -d "${TMPDIR:-/tmp}/logging-class-level.XXXXXX")
trap 'rm -rf "$work"' EXIT

run_case() {
    name=$1
    shift
    printf '\nCASE %s\n' "$name"
    (
        cd "$work/$name"
        env -i PATH="$PATH" "$@" "$java_bin" -jar "$jar" \
            --spring.main.web-application-type=none --spring.main.banner-mode=off \
            --spring.main.log-startup-info=false
    ) >"$log_dir/$name.log" 2>&1
}

assert_debug() {
    file=$1
    marker=$2
    wanted=$3
    if grep -Fq "$marker" "$file"; then
        [ "$wanted" = true ] || { printf '%s was unexpectedly present\n' "$marker" >&2; exit 1; }
        grep -F "$marker" "$file"
    else
        [ "$wanted" = false ] || { printf '%s was unexpectedly missing\n' "$marker" >&2; exit 1; }
    fi
}

check_case() {
    log=$log_dir/$1.log
    order=$2
    health=$3
    lower=$4
    grep -Fx "PROBE orderDebug=$order healthDebug=$health lowercaseOrderDebug=$lower" "$log"
    assert_debug "$log" PROBE_ORDER_DEBUG "$order"
    assert_debug "$log" PROBE_HEALTH_DEBUG "$health"
}

mkdir -p "$work/baseline" "$work/class-properties" "$work/class-env" "$work/package-env" "$work/class-json"
cp "$root/examples/class-properties/application.properties" "$work/class-properties/application.properties"

run_case baseline
check_case baseline false false false
run_case class-properties
check_case class-properties true false false
run_case class-env LOGGING_LEVEL_EXAMPLE_LOGGING_ORDERAUDIT=DEBUG
check_case class-env false false true
run_case package-env LOGGING_LEVEL_EXAMPLE_LOGGING=DEBUG
check_case package-env true true true
run_case class-json 'SPRING_APPLICATION_JSON={"logging":{"level":{"example.logging.OrderAudit":"DEBUG"}}}'
check_case class-json true false false

printf '\nPASS: 5 configurations checked (including baseline).\n'
