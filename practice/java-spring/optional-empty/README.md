# Optional が空のとき、呼び出し側に何が届くか

[Optional.getでNoSuchElementExceptionになる原因｜安全な値の取り出し方](https://syachiku-uz.info/java-optional-get-nosuchelementexception/) のテストを手元で動かすための練習です。

## 動かす

1. JDK 17 と Maven 3.9 系を用意し、`mvn -v` で使用中の Java を確かめます。初回は依存ライブラリの取得にネット接続が必要です。
2. ZIP を展開し、`optional-empty/pom.xml` のあるフォルダーで `mvn test` を実行します。
3. `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` と `BUILD SUCCESS` を確認します。

## テストの見方

`src/test/java/UserServiceTest.java` を開きます。本文と同じ U999 の例で例外の型と利用者IDを検査します。追加2件は U001 の成功、空の値に get() を呼んだ場合です。メモリー上のモックだけを使い、DB接続やメール送信は行いません。

## 1か所変えて失敗を確かめる

UserService.getUser の orElseThrow の行を .get(); に変えます。U999 のテストが期待する UserNotFoundException の代わりに NoSuchElementException が出ます。確認後に元に戻します。修正後はもう一度 `mvn test` で全件成功することを確認します。
