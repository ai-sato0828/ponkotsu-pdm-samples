#!/usr/bin/env bash
set -euo pipefail

fail() {
    printf 'FAIL: %s\n' "$*" >&2
    exit 1
}

root=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
case $# in
    0)
        [[ -x /usr/libexec/java_home ]] || fail 'Specify the two JDK homes.'
        new_jdk=$(/usr/libexec/java_home -F -v 17)
        old_jdk=$(/usr/libexec/java_home -F -v 13)
        ;;
    2)
        new_jdk=$1
        old_jdk=$2
        ;;
    *)
        fail "Usage: $0 [NEW_JDK_HOME OLD_JDK_HOME]"
        ;;
esac

for tool in java javac javap jar; do
    [[ -x "$new_jdk/bin/$tool" ]] || fail "No executable: $new_jdk/bin/$tool"
done
for tool in java javac; do
    [[ -x "$old_jdk/bin/$tool" ]] || fail "No executable: $old_jdk/bin/$tool"
done

feature_of() {
    "$1/bin/java" -version 2>&1 | sed -n '1s/.*version "\([0-9][0-9]*\).*/\1/p'
}

new_feature=$(feature_of "$new_jdk")
old_feature=$(feature_of "$old_jdk")
[[ "$new_feature" =~ ^[0-9]+$ && "$old_feature" =~ ^[0-9]+$ ]] \
    || fail 'Could not read a Java feature version.'
# The known major-version mapping used here is for Java 13 through Java 25.
(( old_feature >= 13 && new_feature <= 25 && new_feature > old_feature )) \
    || fail 'Expected 13 <= OLD_JAVA < NEW_JAVA <= 25.'
new_major=$((44 + new_feature))
old_major=$((44 + old_feature))
printf 'JDK new feature=%d major=%d; old feature=%d major=%d\n' \
    "$new_feature" "$new_major" "$old_feature" "$old_major"

work=$(mktemp -d "$root/.verify.XXXXXX")
trap 'rm -rf -- "$work"' EXIT
mkdir -p "$work/app" "$work/export-new" "$work/export-compatible" "$work/old-compile"

app_class=example.report.OrdersReportApp
export_class=example.export.CsvExporter
app_src="$root/src/app/example/report/OrdersReportApp.java"
export_src="$root/src/export/example/export/CsvExporter.java"
new_jar="$work/export-new.jar"
compatible_jar="$work/export-compatible.jar"

"$new_jdk/bin/javac" --release "$new_feature" -d "$work/export-new" "$export_src"
"$new_jdk/bin/jar" --create --file "$new_jar" -C "$work/export-new" .
"$new_jdk/bin/javac" --release "$old_feature" -classpath "$new_jar" -d "$work/app" "$app_src"

report_major() {
    local source=$1 class_id=$2 expected=$3 shown
    shown=$("$new_jdk/bin/javap" -verbose -classpath "$source" "$class_id" \
        | awk '/major version:/ { print $3 }')
    [[ "$shown" == "$expected" ]] || fail "$class_id: expected major=$expected, got $shown"
    printf 'javap %s %s: major version: %s\n' "${source##*/}" "$class_id" "$shown"
}

report_major "$work/app" "$app_class" "$old_major"
report_major "$new_jar" "$export_class" "$new_major"

expect_output() {
    local label=$1 expected=$2 actual
    shift 2
    if ! actual=$("$@" 2>&1); then
        fail "$label: $actual"
    fi
    [[ "$actual" == "$expected" ]] || fail "$label: unexpected output: $actual"
    printf 'PASS %s\n%s\n' "$label" "$actual"
}

csv=$'order_id\nA101\nA102\nA103'
expect_output 'old JVM, original JAR, normal route' 'orders=3' \
    "$old_jdk/bin/java" -classpath "$work/app:$new_jar" "$app_class"

if failure=$("$old_jdk/bin/java" -classpath "$work/app:$new_jar" "$app_class" --export 2>&1); then
    fail 'old JVM export unexpectedly succeeded'
fi
[[ "$failure" == *'UnsupportedClassVersionError: example/export/CsvExporter'* \
    && "$failure" == *"class file version $new_major.0"* \
    && "$failure" == *"up to $old_major.0"* ]] || fail "$failure"
printf 'PASS old JVM, original JAR, export rejects dependency\n%s\n' "${failure%%$'\n'*}"

expect_output 'new JVM, original JAR, export' "$csv" \
    "$new_jdk/bin/java" -classpath "$work/app:$new_jar" "$app_class" --export

"$new_jdk/bin/javac" --release "$old_feature" -d "$work/export-compatible" "$export_src"
"$new_jdk/bin/jar" --create --file "$compatible_jar" -C "$work/export-compatible" .
report_major "$compatible_jar" "$export_class" "$old_major"
expect_output 'old JVM, compatible JAR, export' "$csv" \
    "$old_jdk/bin/java" -classpath "$work/app:$compatible_jar" "$app_class" --export

if failure=$("$old_jdk/bin/javac" -J-Duser.language=en --release "$new_feature" \
            -d "$work/old-compile" "$export_src" 2>&1); then
    fail "old javac unexpectedly accepted --release $new_feature"
fi
[[ "$failure" == *"release version $new_feature not supported"* ]] || fail "$failure"
printf 'PASS old javac, compile-time target rejection\n%s\n' "${failure%%$'\n'*}"

if failure=$("$old_jdk/bin/java" -classpath "$work/app" "$app_class" --export 2>&1); then
    fail 'export without JAR unexpectedly succeeded'
fi
[[ "$failure" == *'NoClassDefFoundError: example/export/CsvExporter'* \
    && "$failure" == *'ClassNotFoundException: example.export.CsvExporter'* ]] || fail "$failure"
printf 'PASS old JVM, absent JAR, different exception\n%s\n' "${failure%%$'\n'*}"
printf '%s\n' "$failure" | grep -F 'Caused by: java.lang.ClassNotFoundException:'
printf '%s\n' 'PASS: 6 cases + 3 javap checks'
