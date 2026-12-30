# Stream.peekの観察用テスト

JDK 17 と Maven 3.9 系を用意し、pom.xml のある場所で `mvn test` を実行します。初回は依存ライブラリを取得します。DBと外部サービスは使いません。

テスト全体は [PeekExamplesTest.java](src/test/java/lesson/PeekExamplesTest.java) にあります。終端操作を呼ばない例から、変換、短絡、保存、状態変更、ログ、消費後の再利用までを個別に動かします。Order と記録先はテスト内のメモリーだけに置きます。

- `noTerminal` では done だけ、`collectBoth` では A と B が別々の行に出ます。`-Dtest=PeekExamplesTest#noTerminal` などで1件ずつ実行すると見分けられます。
- `limitTen` では入力12個から最初の10個を取ります。観察のために通過した値と結果を分けて記録します。
- `saveWithPeek` と `saveExplicitly` の入力は未処理の1と3、処理済みの2です。保存を必ず行う必要がある場合は後者のように対象を絞ってから保存します。`whenOnlyOneIsRequested` で終端操作を変えたときの違いも比較できます。
- `countConsumesStream` は2回目の消費で例外になることを検証します。例外が出るとテストに成功します。

JDK 17 の逐次実行で何が起きたかを観察する例です。peek が呼ばれる回数を他の処理系や並列ストリームの契約として扱わないでください。
