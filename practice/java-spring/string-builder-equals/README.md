# StringBuilder の参照と文字列の内容を比べる

[JavaのStringBuilderでequalsがfalseになる理由｜文字列の内容を比較する方法](https://syachiku-uz.info/java-stringbuilder-equals-false/) のテストを手元で動かすための練習です。

## 動かす

1. JDK 17 と Maven 3.9 系を用意し、`mvn -v` で使用中の Java を確かめます。初回は依存ライブラリの取得にネット接続が必要です。
2. ZIP を展開し、`string-builder-equals/pom.xml` のあるフォルダーで `mvn test` を実行します。
3. `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` と `BUILD SUCCESS` を確認します。

## テストの見方

`src/test/java/StringBuilderEqualityTest.java` を開きます。本文2件で別々に作った Java の比較、追加1件で同じオブジェクトと、変更前に取り出した文字列を比較します。

## 1か所変えて失敗を確かめる

2件目の expected.contentEquals(actual) を expected.equals(actual) に変更します。文字が一致しても型が違い、2件目で false になります。確認後に戻してください。修正後はもう一度 `mvn test` で全件成功することを確認します。
