# Spring Bootでリダイレクト後のメッセージが消える｜addAttributeとaddFlashAttributeの違い

同じ注文画面へリダイレクトする3通りの書き方を比べます。GET側は表示に使うModelの値をそのまま応答します。

## 手元で試す

JDK 17、Maven 3.9系を用意してください。Spring Boot 3.5.16 の依存関係を使います。初回のみ、ライブラリの取得にインターネット接続が必要です。ZIPを展開したら、このREADMEと `pom.xml` があるフォルダで実行します。

```sh
mvn test
```

5テストです。`/flash` の後に同じセッションで注文42を2回取得し、1回目だけ saved が届くことを確かめます。

検証結果は `target/surefire-reports` にも出力されます。失敗を再現するケースでは、失敗の種類や応答が想定どおりならテストが通ります。

## 読むファイル

- `src/main/java/info/syachiku/samples/NoticeController.java`
- `src/test/java/info/syachiku/samples/NoticeTest.java`

## 対象範囲

MockMvcで確認するため実際の注文変更や画面描画はありません。リダイレクト先との一致、通常の画面表示、1回限りの通知を扱い、同じ宛先への同時リクエストは扱いません。

対応記事　Spring Bootでリダイレクト後のメッセージが消える｜addAttributeとaddFlashAttributeの違い（ポンコツPdMの開発メモ）。公開後のパスは `/spring-redirect-flash-attribute-missing/` です。
