#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
repo_root="${MAVEN_REPOSITORY:-$HOME/.m2/repository}"
csv="$repo_root/org/apache/commons/commons-csv/1.14.1/commons-csv-1.14.1.jar"
io="$repo_root/commons-io/commons-io/2.20.0/commons-io-2.20.0.jar"
codec="$repo_root/commons-codec/commons-codec/1.19.0/commons-codec-1.19.0.jar"
for dependency in "$csv" "$io" "$codec"; do
    if [[ ! -r "$dependency" ]]; then
        printf '依存が見つかりません。mvn dependency:resolve を実行してください。\n%s\n' "$dependency" >&2
        exit 2
    fi
done
classpath="$csv:$io:$codec"
javac -encoding UTF-8 -Xlint:all -Werror --release 17 -cp "$classpath" -d "$classes" Utf8BomHeaderSample.java
java -Dfile.encoding=UTF-8 -cp "$classes:$classpath" Utf8BomHeaderSample
