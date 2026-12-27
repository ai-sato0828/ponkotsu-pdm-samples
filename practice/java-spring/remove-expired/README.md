# 連続する期限切れの注文を削除する

[JavaでConcurrentModificationExceptionになる原因｜Listをループ中に削除する方法](https://syachiku-uz.info/java-concurrentmodificationexception-list-remove/) のテストを手元で動かすための練習です。記事冒頭の走査中に削除する実験とは別の練習です。

## 動かす

1. JDK 17 と Maven 3.9 系を用意し、`mvn -v` で使用中の Java を確かめます。初回は依存ライブラリの取得にネット接続が必要です。
2. ZIP を展開し、`remove-expired/pom.xml` のあるフォルダーで `mvn test` を実行します。
3. `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0` と `BUILD SUCCESS` を確認します。

## テストの見方

`src/test/java/ExpiredOrderTest.java` を開きます。本文の1件と、末尾、全件、該当なし、空リスト、先頭1件の計6件。テスト用に、識別子と期限切れフラグだけを持つ注文を用意しています。日付の計算やシステム時刻は対象外です。

## 1か所変えて失敗を確かめる

最初のケースの removeIf を orders.remove(0); に置き換えます。2件目の期限切れが残り、期待する [3] に対して [2, 3] になります。動作を確認したら元に戻します。修正後はもう一度 `mvn test` で全件成功することを確認します。
