# 作業票に4桁の番号と進捗率を印字する

## 実行方法

JDK 17とMaven 3.9系を用意します。JUnit Jupiter 5.12.2を使います。初回は依存関係やプラグインの取得にネット接続が必要になることがあります。テスト自体は外部サービスを使いません。

1. このフォルダーの `pom.xml` と同じ階層で `mvn -version` を実行し、使われるJavaのバージョンを確認します。
2. `mvn test` で実行します。結果の詳細は `target/surefire-reports/` に出力されます。
3. `src/main/java/example/ProgressSlip.java` と `src/test/java/example/ProgressSlipTest.java` を開き、次の条件と期待値を見比べてください。

## テスト7件の内容

- `missingRate` では `MissingFormatArgumentException` の指定子が `%d` と分かります。
- `textRate` では `IllegalFormatConversionException` から `d` と `String.class` が得られます。
- `singlePercent` では `UnknownFormatConversionException` が出ます。`print(7, 75)` なら「作業 0007 進捗 75%」です。
- `%04d` で7は0007、10000は10000、−1は−001です。幅は上限ではありません。
- 番号1・進捗0と、番号9999・進捗100は印字できます。
- 番号0・10000は作業番号の範囲外です。
- 進捗率−1・101は進捗率の範囲外です。

故障例は先頭の3メソッドです。作業番号と進捗率の範囲はこの帳票用の取り決めです。`Locale.ROOT` で文字列を比較し、物理プリンター、用紙の配置、フォントの見た目の幅は検証しません。
