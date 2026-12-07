#!/bin/sh
set -eu

base=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
mode=${1:-passing}
if [ "$#" -gt 0 ]; then shift; fi

case "$mode" in
    passing)
        cd "$base"
        exec mvn "$@" test
        ;;
    non-static) test_class=ShippingFeeNonStaticTest ;;
    per-class) test_class=ShippingFeePerClassTest ;;
    external-non-static) test_class=ShippingFeeExternalNonStaticTest ;;
    external-static) test_class=ShippingFeeExternalStaticTest ;;
    *)
        printf '%s\n' 'Usage: sh verify.sh {passing|non-static|per-class|external-non-static|external-static} [Maven options]' >&2
        exit 2
        ;;
esac

work=$(mktemp -d "${TMPDIR:-/tmp}/methodsource.XXXXXXXX")
trap 'rm -rf -- "$work"' EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

cp -R "$base/pom.xml" "$base/src" "$work/"
cp "$base/repro/$test_class.java" "$work/src/test/java/example/shipping/"

cd "$work"
mvn "$@" -Dtest="$test_class" test
