# Spring BootのMultipartFileが空になる｜ファイル未送信と0バイトの違い

Java 17とMavenを使います。Spring Boot 3.5.16の依存関係を指定しています。
初回に依存関係が未取得なら、Mavenが取得できる環境で実行してください。キャッシュがある場合は `./verify.sh -o` でオフライン実行できます。

```sh
./verify.sh
```

欠落・キー違い・空本文・空ファイル名・非空と旧挙動をJUnit6件で実行。

- 実行設定 `pom.xml`
- 実装 `src/main/java/example/ImportController.java`
- 検証 `src/test/java/example/ImportControllerTest.java`
- ビルドと実行の入口 `verify.sh`

合成データを使用し、外部システムへデータの送信・保存は行いません。
