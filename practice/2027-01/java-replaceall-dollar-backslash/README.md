# replaceAllの置換文字列に含まれる記号

## 実行方法

JDK 17とMaven 3.9系を用意します。JUnit Jupiter 5.12.2を使います。初回は依存関係やプラグインの取得にネット接続が必要になることがあります。テスト自体は外部サービスを使いません。

1. このフォルダーの `pom.xml` と同じ階層で `mvn -version` を実行し、使われるJavaのバージョンを確認します。
2. `mvn test` で実行します。結果の詳細は `target/surefire-reports/` に出力されます。
3. `src/main/java/example/LabelTemplate.java` と `src/test/java/example/LabelTemplateTest.java` を開き、次の条件と期待値を見比べてください。

## 検証する7件

- 通常の500円では比較用の `raw` も修正後も同じです。
- 価格 `$5` で `IndexOutOfBoundsException` を確認します。実行したJDK 17のメッセージ `No group 5` も照合しているため、異なる実装で文言が変わる可能性があります。
- `$` だけなら `IllegalArgumentException` が起きます。
- 実行時の `C:\work\out` は `raw` で `C:workout` になり、二つの修正例では元の文字を保ちます。
- 空白あり・なしの3か所に `$5\box` を指定し、固定の文字列で探す場合は2か所、正規表現で探す場合は3か所が変わります。
- グループ名の表示と入力値の `$1` を組み合わせると `LABEL=$1` です。
- 一致箇所がなければ `raw` でも `$5` による例外は発生しません。

`FLEXIBLE` は改行も含む空白を許します。この実習ではプレーンテキストの差し込みだけを扱い、HTMLやSQLなど別の出力先に合わせる変換は扱いません。
