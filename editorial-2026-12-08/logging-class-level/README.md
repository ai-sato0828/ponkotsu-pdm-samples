# Spring Bootの環境変数でクラスのDEBUGログが出ない

Spring Boot 3.5.16、JDK 17、Maven 3.9系を使います。アプリはログを出して終了します。Webサーバー、DB、外部APIは起動・接続しません。

ソースの2クラスは同じ `example.logging` パッケージにあります。注文監査の `OrderAudit` と、比較用の稼働確認 `HealthAudit` がそれぞれ独立したDEBUGログを出します。 `example.logging.orderaudit` は、小文字へ変換された別Loggerの状態を比べるためだけに使います。3つ目のLoggerからはログを出しません。

## 5条件をまとめて確認

ZIPを展開し、`pom.xml` のあるフォルダーへ移動してください。

```sh
sh verify.sh
```

初回は必要なMaven依存を取得します。手元に依存がそろっている場合は `sh verify.sh -o` でネット接続なしに検証できます。 `mvn` や `java` を別の場所から使う場合は `MAVEN_BIN` や `JAVA_BIN` にパスを指定できます。

| 設定 | OrderAuditのDEBUG | HealthAuditのDEBUG | 小文字LoggerのDEBUG有効 |
| --- | --- | --- | --- |
| 基準（指定なし） | 出ない | 出ない | false |
| application.propertiesで対象クラス指定 | 出る | 出ない | false |
| クラス名相当の `LOGGING_LEVEL_...` | 出ない | 出ない | true |
| パッケージ名の `LOGGING_LEVEL_...` | 出る | 出る | true |
| `SPRING_APPLICATION_JSON` で対象クラス指定 | 出る | 出ない | false |

全条件が合うと `PASS: 5 configurations checked (including baseline).` が出ます。確認用の `PROBE orderDebug=... healthDebug=... lowercaseOrderDebug=...` と、実際に出た `PROBE_ORDER_DEBUG`／`PROBE_HEALTH_DEBUG` を確認します。ケース別の生ログは `target/probe-logs/` に保存します。各起動は空の作業ディレクトリーと引き継いだログ設定がない環境を使い、propertiesの場合だけ設定ファイルを配置します。Mavenの `BUILD SUCCESS` はJARの作成、最後の `PASS` は起動と出力の確認を意味します。

## 各ケースの設定

propertiesを使う場合は、起動時の作業ディレクトリーへ同梱の `examples/class-properties/application.properties` をコピーします。中身は次の1行です。

```properties
logging.level.example.logging.OrderAudit=DEBUG
```

環境変数を指定する3ケースでは、そのpropertiesファイルがない別々の作業ディレクトリーから起動してください。次は、JARの絶対パスを `jar` に入れた状態で、ログ設定を比較する起動コマンドです。

```sh
LOGGING_LEVEL_EXAMPLE_LOGGING_ORDERAUDIT=DEBUG java -jar "$jar"
LOGGING_LEVEL_EXAMPLE_LOGGING=DEBUG java -jar "$jar"
SPRING_APPLICATION_JSON='{"logging":{"level":{"example.logging.OrderAudit":"DEBUG"}}}' java -jar "$jar"
```

通常の環境変数は名前が小文字として扱われるため、`example.logging.orderaudit` と `example.logging.OrderAudit` は一致しません。パッケージ指定は2クラスに効き、JSONで完全なLogger名を保つ場合は対象クラスだけに効きます。比較ではルートLoggerをDEBUGに変更していません。

[Spring Boot 3.5公式のLog Levels](https://docs.spring.io/spring-boot/3.5/reference/features/logging.html#features.logging.log-levels)
