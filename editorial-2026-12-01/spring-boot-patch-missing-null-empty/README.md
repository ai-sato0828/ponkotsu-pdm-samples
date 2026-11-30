# Spring BootのPATCHで送っていない値まで消える｜未送信・null・空文字の区別

Java 17とMavenを使います。Spring Boot 3.5.16の依存関係を指定しています。
初回に依存関係が未取得なら、Mavenが取得できる環境で実行してください。キャッシュがある場合は `./verify.sh -o` でオフライン実行できます。

```sh
./verify.sh
```

修正前後のPATCHと後続GET、400の副作用なしをJUnit6件で実行。

- 実行設定 `pom.xml`
- 実装 `src/main/java/example/PatchMemoController.java`
- 検証 `src/test/java/example/PatchMemoControllerTest.java`
- ビルドと実行の入口 `verify.sh`

合成データを使用し、外部システムへデータの送信・保存は行いません。
