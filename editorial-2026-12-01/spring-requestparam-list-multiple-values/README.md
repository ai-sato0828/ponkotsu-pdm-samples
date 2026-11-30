# Springの@RequestParam Listで複数の値を受け取る｜繰り返し・カンマ区切り・400

Java 17とMavenを使います。Spring Boot 3.5.16の依存関係を指定しています。
初回に依存関係が未取得なら、Mavenが取得できる環境で実行してください。キャッシュがある場合は `./verify.sh -o` でオフライン実行できます。

```sh
./verify.sh
```

Spring MVCの既定変換を使い、旧LongとList、混在形式、欠落・空欄をJUnit6件で実行。

- 実行設定 `pom.xml`
- 実装 `src/main/java/example/BatchLookupController.java`
- 検証 `src/test/java/example/BatchLookupControllerTest.java`
- ビルドと実行の入口 `verify.sh`

合成データを使用し、外部システムへデータの送信・保存は行いません。
