#!/bin/sh
# Use absolute paths for the two JDK homes. Both JDK bin directories are required.
set -eu
if [ "$#" -ne 2 ]; then
    printf 'usage: sh %s /full/path/to/jdk17 /full/path/to/jdk25\n' "$0" >&2
    exit 2
fi
jdk17=$1
jdk25=$2
lab=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
out=$(mktemp -d "${TMPDIR:-/tmp}/java25-io-output.XXXXXX")
trap 'rm -rf "$out"' EXIT
# Keep Japanese stdout in UTF-8.
export LC_ALL=C.UTF-8
cd "$lab"

printf '%s\n' '--- JDK 17 ---'
"$jdk17/bin/java" -version
"$jdk17/bin/javac" -version
printf '\n%s\n' '--- JDK 25 ---'
"$jdk25/bin/java" -version
"$jdk25/bin/javac" -version

ok() {
    name=$1
    shift
    printf '\n%s\n' "[$name]"
    "$@"
    printf '%s\n' 'status=0 as expected'
}

failed() {
    name=$1
    pattern=$2
    shift 2
    printf '\n%s\n' "[$name]"
    if "$@" >"$out/error.log" 2>&1; then
        printf '%s\n' 'unexpected success' >&2
        exit 1
    fi
    cat "$out/error.log"
    grep -Eq "$pattern" "$out/error.log"
    printf '%s\n' 'failed as expected'
}

named_output() {
    class_out=$1
    name=$2
    java_home=$3
    shift 3
    mkdir "$class_out"
    "$java_home/bin/javac" -J-Duser.language=en -J-Duser.country=US -encoding UTF-8 -d "$class_out" "$@" "$name.java"
    result=$("$java_home/bin/java" -Dfile.encoding=UTF-8 -cp "$class_out" "$name")
    printf 'println=%s\n' "$result"
    test "$result" = '見積計算を始めます'
}

compact_output() {
    name=$1
    result=$("$jdk25/bin/java" "$name.java")
    printf 'println=%s\n' "$result"
    test "$result" = '見積計算を始めます'
}

c17() { "$jdk17/bin/javac" -J-Duser.language=en -J-Duser.country=US -encoding UTF-8 "$@"; }
c25() { "$jdk25/bin/javac" -J-Duser.language=en -J-Duser.country=US -encoding UTF-8 "$@"; }

ok 'JDK 25, NamedIo, no explicit import' named_output "$out/25-io" NamedIo "$jdk25"
failed 'JDK 17, NamedIo' 'cannot find symbol' c17 -d "$out" NamedIo.java
failed 'JDK 25, NamedIo, --release 17' 'cannot find symbol' c25 --release 17 -d "$out" NamedIo.java
failed 'JDK 25, NamedIo, --release 21' 'cannot find symbol' c25 --release 21 -d "$out" NamedIo.java
ok 'JDK 17, NamedSystem' named_output "$out/17-system" NamedSystem "$jdk17"
ok 'JDK 25, NamedSystem, --release 17' named_output "$out/25-release17-system" NamedSystem "$jdk25" --release 17
ok 'JDK 25, compact source-file mode' compact_output CompactIo
failed 'JDK 17, CompactIo' 'class, interface, enum, or record expected' c17 -d "$out" CompactIo.java
failed 'JDK 17, CompactSystem, output change alone insufficient' 'class, interface, enum, or record expected' c17 -d "$out" CompactSystem.java
failed 'JDK 25, CompactSystem, --release 17' 'use -source 25 or higher|not supported in -source 17' c25 --release 17 -d "$out" CompactSystem.java
failed 'JDK 17 runtime, previously compiled JDK 25 class' 'UnsupportedClassVersionError' "$jdk17/bin/java" -cp "$out/25-io" NamedIo
printf '\n%s\n' 'All expected outcomes matched.'
