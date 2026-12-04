# Spring Bootのテストでapplication-test.propertiesが読まれない｜@ActiveProfilesと設定の優先順

配布用の最小再現です。Java 17とMavenを使います。初回はMaven Centralへの接続が必要です。コード中の注文・出荷・設定は架空です。

## 実行

```bash
bash verify.sh
```

このスクリプトは、比較条件を揃えるため、Mavenを起動するときだけ親プロセスから引き継いだ `SPRING_APPLICATION_JSON` を外します。通常のテスト起動で解決値が異なる場合は、JSONの中に `demo.import.limit` が含まれているか確認してください。

Maven実行ファイルを指定する場合は `MVN=/path/to/mvn bash verify.sh`。依存が揃っている場合は `MAVEN_OFFLINE=1 bash verify.sh` で、オフラインでも実行できます。

## 検証結果

環境変数なしで3件、99ありで2件の計5件が成功。解決値100・5・99・5とプロファイルを検証。

## 構成

`pom.xml` の依存とテストコードを同梱しています。
