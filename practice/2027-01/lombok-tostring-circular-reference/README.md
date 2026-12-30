# Lombokの循環参照とログ項目

## 実行方法

JDK 17とMaven 3.9系を用意します。Lombok 1.18.36とJUnit Jupiter 5.12.2を使います。初回は依存関係やプラグインの取得にネット接続が必要になることがあります。テスト自体は外部サービスを使いません。

1. このフォルダーの `pom.xml` と同じ階層で `mvn -version` を実行し、使われるJavaのバージョンを確認します。
2. `mvn test` で実行します。結果の詳細は `target/surefire-reports/` に出力されます。
3. `src/main/java/example/OrderLog.java` と `src/test/java/example/OrderLogTest.java` を開き、次の条件と期待値を見比べてください。

## 4件のテストで見る点

- 片方向の注文42→明細7は `order=null` で終わります。
- `CycleProbe` だけが意図的な故障例です。明細から注文に戻すと `StackOverflowError` が起きます。このケースは別のJVM（`-Xss512k`）で動かし、終了値0とエラー名の両方を検証します。15秒で終了しなければテストを失敗させて停止します。ローカルで子プロセスを開始できる環境が必要です。
- `@ToString.Exclude` で明細から注文へ戻る参照だけを外すと、架空のメモ `sample-note` が残ります。
- `onlyExplicitlyIncluded` の例は親子をつないだまま、注文はIDと0件・1件の明細数、明細はIDだけを表示します。

故障例はテスト専用です。業務コードでエラーを捕まえて続行しないでください。ログライブラリやORMは使わず、Lombok 1.18.36で生成されたメソッドを直接検証します。設定を独自変更している場合は出力書式に影響することがあります。
