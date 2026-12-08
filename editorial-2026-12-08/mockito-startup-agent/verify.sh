#!/bin/sh
set -eu

here=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
maven=${MAVEN_BIN:-mvn}
logs="$here/target/mockmaker-proof"
mkdir -p "$logs"

"$maven" -B -f "$here/pom.xml" "$@" test > "$logs/standard.log" 2>&1
grep -Fq 'TEST_JVM startupMockitoAgent=true dynamicLoadingDisabled=false' "$logs/standard.log"
grep -Fq 'Tests run: 2, Failures: 0, Errors: 0' "$logs/standard.log"
printf '%s\n' '標準起動: 2件成功'

if "$maven" -B -f "$here/pom.xml" "$@" -Prepro-without-agent test > "$logs/reproduction.log" 2>&1; then
    printf '%s\n' '失敗を想定したテストが成功しました。reproduction.log を確認してください。' >&2
    exit 1
fi
grep -Fq 'TEST_JVM startupMockitoAgent=false dynamicLoadingDisabled=true' "$logs/reproduction.log"
grep -Fq 'Tests run: 2, Failures: 0, Errors: 1' "$logs/reproduction.log"
grep -Fq 'Could not initialize plugin: interface org.mockito.plugins.MockMaker' "$logs/reproduction.log"
grep -Fq 'Could not self-attach to current VM' "$logs/reproduction.log"
printf '%s\n' '再現: 本物の実装を使う1件は成功し、モック生成時の1件でエラー'

"$maven" -B -f "$here/pom.xml" "$@" -Dtest.jvm.checkFlags=-XX:-EnableDynamicAgentLoading test > "$logs/recovery.log" 2>&1
grep -Fq 'TEST_JVM startupMockitoAgent=true dynamicLoadingDisabled=true' "$logs/recovery.log"
grep -Fq 'Tests run: 2, Failures: 0, Errors: 0' "$logs/recovery.log"
printf '%s\n' '復旧: 動的読み込みを禁止したまま、起動時指定で2件成功'
