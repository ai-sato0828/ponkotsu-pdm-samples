# Spring Bootで Could not resolve placeholder が出る場合の切り分け

注文処理の宛先を必須の設定 `demo.orders.receiver` から読みます。値と宛先は架空です。JDK 17とMaven 3.9系で、展開先の `pom.xml` があるディレクトリから実行します。

```sh
mvn test
```

依存を取得済みなら `mvn -o test` でも実行できます。起動するのはテスト内の非Web Spring Bootコンテキストです。HTTPサーバー、外部DB・API、認証情報は使いません。

| テストの条件 | 確認する結果 |
| --- | --- |
| 必須の `receiver.properties` がない | Bean作成前に `ConfigDataResourceNotFoundException` |
| `optional:` 付きでファイルがない | `orderReceiver` の生成で `PlaceholderResolutionException` |
| ファイルはあるがキーが `demo.order.receiver`（単数形） | 同じ `PlaceholderResolutionException` |
| ファイルに `demo.orders.receiver=batch-A` がある | Beanが `batch-A` を受け取る |

`ReceiverConfiguration.java` に `@Value` を置き、`ReceiverConfigurationTest.java` が条件を変えます。テストごとに一時ディレクトリを作り、`application.properties` と必要な場合だけ `receiver.properties` を生成します。利用者の既存の設定ファイルを書き換えません。

各行の `RESULT` はテストの出力です。出る順番には依存しません。あとから値を調べやすくするためのデバッグ出力ではなく、例外型と期待値を検証した結果です。起動時のテスト設定から環境変数・JVMシステムプロパティを取り除くのは、手元の変数が結果を変えないようにするためで、本番アプリに加える変更ではありません。

この例が扱うのは、ファイルの欠落とキーの欠落です。キーが存在して値が空文字の場合や、DB・HTTPの接続失敗は扱いません。
