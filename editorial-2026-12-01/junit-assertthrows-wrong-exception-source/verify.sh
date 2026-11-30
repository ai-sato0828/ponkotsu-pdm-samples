#!/bin/sh
set -eu
cd "$(dirname "$0")"
exec "${MAVEN_BIN:-mvn}" -B test
