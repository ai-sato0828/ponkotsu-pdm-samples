# BigDecimalの割り算、端数、丸める位置を比較する

[対応記事](https://syachiku-uz.info/java-bigdecimal-divide-arithmeticexception/)

JDK 17とMaven 3.9系を使用します。ZIPを展開し、`pom.xml` があるフォルダーで `mvn test` を実行します。初回は依存ライブラリの取得に通信が必要です。配布時の期待結果は6件成功です。業務のDBや外部サービスは使いません。

記事冒頭の1÷3、1÷8、scale、MathContextと端数処理の比較を `src/test/java/DivisionExamplesTest.java` にまとめました。`src/main/java/TaxCalculator.java` は、正の金額に率を掛け、1円未満を切り捨てるというこの練習の仕様です。

1. `exactOrNot` と `scale` で、同じ1÷3でも例外が出る場合と0.33になる場合を比較します。
2. `precision` の4は有効数字です。1234÷7の結果は176.3です。
3. `whenToRound` は19円の商品2点に8%を掛けた場合です。明細ごとに切り捨てれば1円＋1円で2円、合計してからなら38円×8%で3円です。どちらを採用するかは対象の仕様によります。

進捗率を計算する `RateCalculator` の5件は、記事内の別のZIPです。
