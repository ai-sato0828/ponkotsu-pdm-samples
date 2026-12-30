# 注文CSVの変換で原因例外と発生行を追う

[対応記事](https://syachiku-uz.info/java-stacktrace-caused-by/)

JDK 17とMaven 3.9系を使用します。ZIPを展開し、`pom.xml` があるフォルダーで `mvn test` を実行します。初回は依存ライブラリの取得に通信が必要です。配布時の期待結果は3件成功です。業務のDBや外部サービスは使いません。

`src/main/java/ImportService.java` の `importRow` は、1項目として受け取った金額を整数にします。CSVの分割や業務データの取込は行いません。

1. `mvn test` が成功した後に `java -cp target/classes ImportService` を実行すると例外の例が出ます。あえて `1,200` を整数変換しているので、このコマンドは異常終了します。
2. 外側は18行目で作った例外です。`Caused by` に続く、原因に近い自作クラスの24行目と、そこを呼ぶ16行目をたどってください。
3. `java -cp target/classes ImportService 1200` なら成功し、1200と出ます。
4. `mvn test` は異常終了も期待した挙動として検査します。`convertWithContext` は金額変換の段階で包む別例です。
