# List<Integer> の remove に値と添字を渡す

[JavaのList.remove(1)で値ではなく添字が消える理由｜Integerを削除する方法](https://syachiku-uz.info/java-list-remove-integer-index/) のテストを手元で動かすための練習です。

## 動かす

1. JDK 17 と Maven 3.9 系を用意し、`mvn -v` で使用中の Java を確かめます。初回は依存ライブラリの取得にネット接続が必要です。
2. ZIP を展開し、`list-remove/pom.xml` のあるフォルダーで `mvn test` を実行します。
3. `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0` と `BUILD SUCCESS` を確認します。

## テストの見方

`src/test/java/ListRemoveTest.java` を開きます。[1, 2, 3] に対し、本文3件で値1の削除、対象なし、添字の範囲外を検証します。追加の1件では int の 1 を渡し、戻り値が 2、残りが [1, 3] になることを確認します。

## 1か所変えて失敗を確かめる

最後のテストの remove(1) を remove(0) にして実行します。削除された要素は 1 に変わります。戻り値 2 を期待する検査が失敗したら元に戻してください。修正後はもう一度 `mvn test` で全件成功することを確認します。
