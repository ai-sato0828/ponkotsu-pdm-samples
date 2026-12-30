# ファイルとJDBCの取得、例外、解放を試す

[対応記事](https://syachiku-uz.info/java-try-with-resources-close/)

JDK 17とMaven 3.9系を使用します。ZIPを展開し、`pom.xml` があるフォルダーで `mvn test` を実行します。初回は依存ライブラリの取得に通信が必要です。配布時の期待結果は9件成功です。業務のDBや外部サービスは使いません。

`src/main/java/ResourceExamples.java` と `TemporaryDirectory.java` にファイルの例、`JdbcLookup.java` に検索の例があります。`src/test/java/ResourceExamplesTest.java` はJUnitの一時フォルダーとテストごとのインメモリーH2で動きます。仕事のファイルやDBは使いません。

- `readAll` は閉じる前に行をListにします。`wrong` は閉じたStreamを返すので、使う側の `toList()` で失敗します。
- 空の一時フォルダーは、この例が作ったものだけを閉じるときに消します。ファイルが残っている場合は失敗します。
- JDBCの戻り値はResultSetから取り出した文字列です。接続を閉じた後も利用できます。

取得失敗や抑制例外を調べる `ResourceScenarios` の6件は、記事の別のZIPです。
