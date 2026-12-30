# 検索の失敗と正常な0件を区別する

## 実行方法

JDK 17とMaven 3.9系を用意します。JUnit Jupiter 5.12.2を使います。初回は依存関係やプラグインの取得にネット接続が必要になることがあります。テスト自体は外部サービスを使いません。

1. このフォルダーの `pom.xml` と同じ階層で `mvn -version` を実行し、使われるJavaのバージョンを確認します。
2. `mvn test` で実行します。結果の詳細は `target/surefire-reports/` に出力されます。
3. `src/main/java/example/InquiryPanel.java` と `src/test/java/example/InquiryPanelTest.java` を開き、次の条件と期待値を見比べてください。

## 6件で調べること

- 同じ `SearchUnavailable` を原因として、`get` は `ExecutionException`、`join` は `CompletionException` を投げます。
- 比較用の `zeroOnFailure` では元の失敗はそのままですが、新しい処理だけは正常な0になり、画面には「0件」と出ます。
- 修正後の `label` は正常な0と3に「件」を付け、検索失敗には「取得できません」を表示します。
- 想定外の `IllegalStateException` を原因に持つ失敗は呼び出し元へ伝えます。
- 直接キャンセルした処理は `CancellationException` を投げます。比較用の処理を通すと0になってしまいます。
- `thenApply` 内の検索失敗も原因を参照できます。

すでに結果が決まった処理や、テスト内でキャンセルする処理を使います。通信、別スレッドでの待ち時間、割り込み、タイムアウトは再現していません。
