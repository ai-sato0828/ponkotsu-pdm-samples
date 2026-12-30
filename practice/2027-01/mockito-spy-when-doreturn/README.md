# spyの設定中にラベルが消える理由

JDK 17、Maven 3.9系、JUnit Jupiter 5.12.2、Mockito 5.17.0、Byte Buddy 1.17.8を使います。初回は依存関係を取得できる環境で、このフォルダから `mvn test` を実行します。テスト時の外部接続はありません。

`src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker` で `mock-maker-subclass` を指定した実習です。この方式ではfinalのクラスやメソッドをモックにできません。既存プロジェクト側のMockitoの設定は変更せず、このフォルダだけで実行してください。

## 5件のテスト

`src/main/java/example/LabelPool.java` にある `take` は、在庫を一つ消費するか、空なら例外を投げます。`src/test/java/example/LabelPoolTest.java` では次の挙動を確認します。

- 空のspyでは `when` の準備中に `IllegalStateException` が発生。実装に入った回数は1回です。
- ラベル1枚のspyでは `when` で設定できても残り0枚です。その後はTESTが返ります。
- `doReturn` を使うと、同じ引数での呼び出し後も1枚残り、実装に入った回数は0回です。
- EASTに対する設定はWESTに適用されず、未登録のWESTでは例外になります。
- 通常のmockで未設定のWESTへ渡した結果はnullです。

例外も期待値として検証するため全件成功します。`doReturnKeepsTheLabelUntilARealCall` の設定を `when` に変えたら、実際の呼び出し回数の検証で失敗します。確認後は元に戻します。ラベルはメモリ内の文字列で印刷や永続化は行いません。
