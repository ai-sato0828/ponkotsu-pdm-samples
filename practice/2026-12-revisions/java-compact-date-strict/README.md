# 8桁の日付を形式と実在日で分けて検証する

[対応記事](https://syachiku-uz.info/java-localdate-parse-datetimeparseexception/)

JDK 17とMaven 3.9系を使用します。ZIPを展開し、`pom.xml` があるフォルダーで `mvn test` を実行します。初回は依存ライブラリの取得に通信が必要です。配布時の期待結果は9件成功です。業務のDBや外部サービスは使いません。

`src/main/java/CompactDate.java` は記事の半角8桁用の全文です。`src/test/java/CompactDateTest.java` で結果を比べます。スラッシュ形式の実習は元記事の別のZIPです。

- `20260228` と `20240229` は成功します。
- `20260230` は形式を通りますが、実在しないので `DateTimeParseException` です。
- ハイフン、全角数字、桁不足、空文字、null は `IllegalArgumentException` です。
- STRICTの指定を外す比較では、SMARTが2月30日を月末に直すことを確認します。
