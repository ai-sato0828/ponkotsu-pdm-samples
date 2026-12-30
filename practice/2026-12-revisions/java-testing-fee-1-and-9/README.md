# 送料500円のテストが通っても、送料無料の条件が正しいとは限らない

## 仕様

小計は整数の円で、0円以上100万円以下です。範囲外なら `IllegalArgumentException` を投げます。小計が10,000円以上なら送料は0円、それ以外は500円です。`ShippingFee.calculate` が返す金額は送料のみです。

## 1. まず1件、次に9件を動かす

JDK 17 と Maven 3.9系を用意します。JUnit Jupiter は5.12.2です。配布ZIPを展開し、`pom.xml` があるフォルダーで実行してください。初回はMavenが依存ファイルを取得するため、通信が必要です。

```text
mvn -Dtest=SingleShippingFeeTest test
mvn -Dtest=ShippingFeeTest test
mvn test
```

- `src/test/java/SingleShippingFeeTest.java` は小計6,000円の1件です。送料500円を期待します。
- `src/test/java/ShippingFeeTest.java` は9件です。送料が変わる境界の9,999円・10,000円・10,001円、小計の下限の前後（−1、0、1円）、上限の前後（999,999円、100万円、1,000,001円）を確認します。
- 最後のコマンドは両方で10件です。`Tests run: 10, Failures: 0, Errors: 0, Skipped: 0` を確認します。

## 2. 仕様を変えずに、誤りを1つ入れる

`src/main/java/ShippingFee.java` で `subtotal >= 10_000` を `subtotal > 10_000` に替えて手順1のコマンドを試します。6,000円は成功します。全10件のうち、10,000円を渡した1件だけが期待0円、実際500円で失敗します。「以上」には10,000円も含むので、期待値を変えず本体を `>=` に戻してください。`mvn test` が再び10件とも成功したら次へ進みます。

## 3. 仕様が「8,000円以上は送料無料」に変わる場合

ここからは練習です。配布時の10件に次の3件を足します。`ShippingFeeTest.java` の最後の閉じかっこの直前に追加してください。`SingleShippingFeeTest.java` には追加しません。

```java
    @Test
    void 小計7999円の送料は500円() {
        assertEquals(500, shippingFee.calculate(7_999));
    }

    @Test
    void 小計8000円の送料は0円() {
        assertEquals(0, shippingFee.calculate(8_000));
    }

    @Test
    void 小計8001円の送料は0円() {
        assertEquals(0, shippingFee.calculate(8_001));
    }
```

1. まだ本体を変えずに `mvn test` を実行します。13件のうち8,000円と8,001円だけが期待0円、実際500円で失敗します。
2. 旧境界の9,999円も無料になるので、既存のテスト名を `小計9999円の送料は0円` に、期待値を0に変更します。
3. 本体の条件を `subtotal >= 8_000` に変更します。`mvn test` で13件すべてが成功します。入力範囲の約束と6,000円の送料は変わりません。

最初の状態に戻すには、元のZIPを別の空のフォルダーに展開してください。
