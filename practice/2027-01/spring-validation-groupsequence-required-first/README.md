# Spring Bootのバリデーションに順番を付ける｜@GroupSequenceで必須エラーを先に出す

配送先の氏名と郵便番号を同じフォームで検証します。空文字をそのまま受け取り、すべて検証する場合と、必須に違反したら形式を調べない場合を比べます。

## 手元で試す

JDK 17、Maven 3.9系を用意してください。Spring Boot 3.5.16 の依存関係を使います。初回のみ、ライブラリの取得にインターネット接続が必要です。ZIPを展開したら、このREADMEと `pom.xml` があるフォルダで実行します。

```sh
mvn test
```

4入力と2経路の8ケースです。まず `DeliveryValidationTest.java` の氏名が空で郵便番号が `12A` の2行を比べます。`/all` の指摘は2件、`/ordered` は1件の想定です。

検証結果は `target/surefire-reports` にも出力されます。失敗を再現するケースでは、失敗の種類や応答が想定どおりならテストが通ります。

## 読むファイル

- `src/main/java/info/syachiku/samples/DeliveryForm.java`
- `src/main/java/info/syachiku/samples/DeliveryController.java`
- `src/test/java/info/syachiku/samples/DeliveryValidationTest.java`

## 対象範囲

フォーム送信後のエラーを見比べるため、両経路ともHTTP 200で項目名とコードを返します。保存処理やエラー文の表示順序は対象外です。

対応記事　Spring Bootのバリデーションに順番を付ける｜@GroupSequenceで必須エラーを先に出す（ポンコツPdMの開発メモ）。公開後のパスは `/spring-validation-groupsequence-required-first/` です。
