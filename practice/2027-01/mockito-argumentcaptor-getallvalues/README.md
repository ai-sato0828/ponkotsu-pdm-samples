# 複数回渡した引数と呼び出し時点の値を比べる

JDK 17、Maven 3.9系、JUnit Jupiter 5.12.2、Mockito 5.17.0、Byte Buddy 1.17.8を使います。初回は依存関係を取得できる環境で、このフォルダから `mvn test` を実行します。テスト時の外部接続はありません。

`src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker` で `mock-maker-subclass` を指定した実習です。この方式ではfinalのクラスやメソッドをモックにできません。既存プロジェクト側のMockitoの設定は変更せず、このフォルダだけで実行してください。

`src/main/java/example/ExportDispatcher.java` に、同じJobの部署を書き換える `reuse` と、毎回別のJobを作る `dispatch` を用意しました。`src/test/java/example/ExportDispatcherTest.java` で6件のテストを実行します。

- SALES、OPSの順に渡すと、どちらの実装も `getValue()` は最後のOPSです。
- `reuse` の `getAllValues()` は同じオブジェクトを2回含み、後で部署を読むとOPS、OPSです。`doAnswer` 内で文字列を記録すればSALES、OPSです。
- `dispatch` では異なるオブジェクトを渡し、SALES、OPSです。ただし検証後に最初のJobを書き換えると、今度はHR、OPSに見えます。
- OPSが2件必要な場合は同じ部署の依頼を別々に渡します。空の一覧なら呼び出しはありません。

同じ参照が記録される例も期待結果として検証しています。試しに `newJobPerSubmissionPreservesTheTwoDepartments` で `dispatch` を `reuse` に置き換えると、同一性の検証で失敗します。確認後は元に戻します。実際のジョブ処理、ファイル生成、非同期処理の完了順は対象外です。
