# Spring Bootの例外が別のHandlerに拾われる｜ControllerAdviceの優先順

Java 17とMavenを使います。Spring Boot 3.5.16の依存関係を指定しています。
初回に依存関係が未取得なら、Mavenが取得できる環境で実行してください。キャッシュがある場合は `./verify.sh -o` でオフライン実行できます。

```sh
./verify.sh
```

専用@Orderと共通Orderedの値を切り替え、404と500をJUnit3件で実行。

- 実行設定 `pom.xml`
- 実装 `src/main/java/example/OrderErrorHandlers.java`
- 検証 `src/test/java/example/OrderErrorHandlersTest.java`
- ビルドと実行の入口 `verify.sh`

合成データを使用し、外部システムへデータの送信・保存は行いません。
