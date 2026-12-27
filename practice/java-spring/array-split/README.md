# カンマ区切りの末尾の空欄まで比べる

[Java配列のequalsがfalseになる原因｜Arrays.equalsとassertArrayEqualsで直す](https://syachiku-uz.info/java-array-equals-arrays-equals/) のテストを手元で動かすための練習です。配列比較の14件と許容誤差の補足4件は含みません。

## 動かす

1. JDK 17 と Maven 3.9 系を用意し、`mvn -v` で使用中の Java を確かめます。初回は依存ライブラリの取得にネット接続が必要です。
2. ZIP を展開し、`array-split/pom.xml` のあるフォルダーで `mvn test` を実行します。
3. `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` と `BUILD SUCCESS` を確認します。

## テストの見方

`src/test/java/SplitColumnsTest.java` を開きます。本文の A,B,C と追加の A,B, を比較します。ダブルクォートやデータ内のカンマのない単純な行が対象です。一般のCSVパーサーの代わりには使えません。

## 1か所変えて失敗を確かめる

両方の split から第2引数 -1 を外すと、先頭のテストは通り、末尾の空欄を調べる追加テストだけが落ちます。2列へ減ったことを確認し、元の3列に戻します。修正後はもう一度 `mvn test` で全件成功することを確認します。
