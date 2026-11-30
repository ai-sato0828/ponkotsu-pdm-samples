#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
classpath="."
javac -encoding UTF-8 -Xlint:all -Werror --release 17 -cp "$classpath" -d "$classes" ParseWholeAmountSample.java
java -Dfile.encoding=UTF-8 -cp "$classes:$classpath" ParseWholeAmountSample
