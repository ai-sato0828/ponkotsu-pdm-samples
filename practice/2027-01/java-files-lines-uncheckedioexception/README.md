# Files.linesを開く・読む・閉じる

## 実行方法

JDK 17とMaven 3.9系を用意します。JUnit Jupiter 5.12.2を使います。初回は依存関係やプラグインの取得にネット接続が必要になることがあります。テスト自体は外部サービスを使いません。

1. このフォルダーの `pom.xml` と同じ階層で `mvn -version` を実行し、使われるJavaのバージョンを確認します。
2. `mvn test` で実行します。結果の詳細は `target/surefire-reports/` に出力されます。
3. `src/main/java/example/ProductLines.java` と `src/test/java/example/ProductLinesTest.java` を開き、次の条件と期待値を見比べてください。

## 検証する5件

1. 存在しないファイルはこのローカル環境で `NoSuchFileException` になります。
2. Shift_JISの `A1` と `あ` を含む2行をUTF-8で読むと、ストリームは返りますが、`toList` で `UncheckedIOException` が出ます。原因は `MalformedInputException` です。
3. 文字コードを合わせて読み終えた直後、`onClose` はまだ動かず、tryを抜けると動きます。
4. `readAndClose` は失敗時も閉じます。呼び出し元の `IOException` から `UncheckedIOException` と変換失敗をたどれます。
5. 比較用の `closedTooSoon` から返ったストリームは既に閉じており、`toList` が失敗します。`read` で正しい文字コードを指定すれば2行が読めます。

JUnitの一時フォルダーで実行します。Shift_JIS対応のJDK 17を使用してください。文字コードの自動推定やCSV解析は行いません。全行をリストに保持できる小さなファイルが対象です。
