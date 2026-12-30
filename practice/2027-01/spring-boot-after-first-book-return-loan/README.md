# Spring Boot入門書の次に何を作る？貸出アプリに返却機能を追加する実践課題

貸出番号42の返却で本7の在庫を2冊から3冊に戻します。書籍のサンプルを使わず、返却の仕様を小さな独立した課題にしました。

## 手元で試す

JDK 17、Maven 3.9系を用意してください。Spring Boot 3.5.16 の依存関係を使います。初回のみ、ライブラリの取得にインターネット接続が必要です。ZIPを展開したら、このREADMEと `pom.xml` があるフォルダで実行します。

```sh
mvn test
```

4テスト。最初に `ReturnTest.java` の期待値を読み、成功204、同じ返却の再送409、対象なし404、上限到達によるロールバックの順に追います。`mvn -Dtest=ReturnTest#stockFailureRollsBackReturn test` で最後のケースだけを選べます。

検証結果は `target/surefire-reports` にも出力されます。失敗を再現するケースでは、失敗の種類や応答が想定どおりならテストが通ります。

## 読むファイル

- `src/main/java/info/syachiku/samples/LoanController.java`
- `src/main/java/info/syachiku/samples/ReturnService.java`
- `src/test/java/info/syachiku/samples/ReturnTest.java`

## 対象範囲

HTTPはMockMvc、DBはテストごとの初期化を行う組み込みH2です。返却を途中で失敗させるケースはSpring経由のServiceを直接呼び出します。同時実行・認証・永続的な書庫管理・画面は対象外です。

対応記事　Spring Boot入門書の次に何を作る？貸出アプリに返却機能を追加する実践課題（ポンコツPdMの開発メモ）。公開後のパスは `/spring-boot-after-first-book-return-loan/` です。
