# Map.put の戻り値を読み違えないための補足実習

JDK 17 と Maven 3.9 系で `mvn test` を実行します。初回は依存ライブラリを取得します。[MapOperationsTest.java](src/test/java/lesson/MapOperationsTest.java) だけで各ケースを追えます。各テストは独立し、ファイルやDBには書き込みません。

- Xの初回登録で int への変換に失敗しても、Map に 1 が残る様子は `mvn -Dtest=MapOperationsTest#primitiveReturn test` で確認します。`boxedReturn` と比較してください。
- Aが未登録なのか、以前から null を入れていたのかは操作の前に調べます。`nullResultAndPresence` では putIfAbsent と computeIfAbsent の違いを検査します。
- `duplicateKeepsTheFirstUser` は最初の登録を優先します。値に null を許す場合は別の仕様が必要です。
- `replaceExistingOnly`、`countByStatus`、`mergeRejectsNullInput`、`immutableMapRejectsPut` で既存キーの変更、集計、更新を拒否するMapを確認します。

記事の基本4件（MapPutReturnValueTest）とは独立した補足用です。
