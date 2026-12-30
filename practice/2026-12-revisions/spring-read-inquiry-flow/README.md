# 既存コードの読み方を問い合わせ一覧の検索で確かめる

[対応記事](https://syachiku-uz.info/how-to-read-existing-code-one-feature/)

JDK 17とMaven 3.9系を使用します。ZIPを展開し、`pom.xml` があるフォルダーで `mvn test` を実行します。初回は依存ライブラリの取得に通信が必要です。配布時の期待結果は4件成功です。業務のDBや外部サービスは使いません。

## statusがどこまで届くか

1. `src/test/java/InquiryFlowTest.java` の `accepted` から始めます。`GET /api/inquiries` に `status=受付済み` を渡します。MockMvcを使うため、サーバーの起動は不要です。
2. `src/main/java` の `InquiryController.list`、`InquiryService.list`、`InquiryRepository.findByStatus` をたどります。
3. `src/main/resources/find.sql` の `?` に条件が入り、`ORDER BY id` で1、3の順になります。`src/test/resources/accepted.json` が期待する応答です。
4. `completed` は0件でも200と空配列です。`missingStatus` は必須の条件を渡さないので400です。
5. `inProgress` では、別の状態を渡したときにID 2だけを返すことも確認します。

データはテストごとに新しく作るメモリー上のH2を使います。画面・利用者認証・ページ送りは実装していません。
