# Spring Bootで環境変数が空文字だとデフォルト値はどうなる？

Java 17とMavenを使います。Spring Boot 3.5.16の依存関係を指定しています。
初回に依存関係が未取得なら、Mavenが取得できる環境で実行してください。キャッシュがある場合は `./verify.sh -o` でオフライン実行できます。

```sh
./verify.sh
```

同一JARのstdoutを4環境で比較。補正のJUnit4件を実行。

- 実行設定 `pom.xml`
- 実装 `src/main/java/example/EnvApplication.java`
- 検証 `src/test/java/example/EnvApplicationTest.java`
- ビルドと実行の入口 `verify.sh`

合成データを使用し、外部システムへデータの送信・保存は行いません。
