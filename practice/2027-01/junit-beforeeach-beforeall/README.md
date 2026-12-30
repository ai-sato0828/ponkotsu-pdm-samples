# JUnit Jupiterの前処理を数える

JDK 17・Maven 3.9系・JUnit Jupiter 5.12.2で、このフォルダから `mvn test` を実行します。初回は依存関係の取得が必要です。7件とも実データや外部サービスを使いません。

## 何を観察するか

- `src/main/java/example/PickList.java` は作業用リストを作り、取り出したラベルを消します。
- `src/test/java/example/PickListTest.java` はテストごとにインスタンスを作ります。引数が3種類で `PER_METHOD all=1 each=3` を出力します。
- `src/test/java/example/SharedInstanceTest.java` は同じインスタンスを使います。引数3種類と、同じ参照の再代入を検証する通常テスト1件で `PER_CLASS all=1 each=4` です。
- どちらもテスト前には3件、1個取ると残り2件です。同じ作業表を別変数に代入しても3件には戻りません。この違いも検証しているので、配布状態では全件成功します。

`SharedInstanceTest` の `work = new PickList(labels);` を `loadLabels` の最後に移すと、2件目以降が以前の作業を引き継ぎます。確認したら `prepareWork` に戻してください。

カウンターは標準の逐次実行で観察する教材用です。テストを絞ると出力回数は変わります。動的テスト、並列実行、SpringのコンテナやDBの初期化は扱いません。
