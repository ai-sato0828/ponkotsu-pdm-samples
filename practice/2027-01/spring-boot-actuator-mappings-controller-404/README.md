# Spring BootでControllerのURL一覧を確認する｜Actuatorのmappingsで404を切り分ける

JDK 17、Maven 3.9系、Spring Boot 3.5.16（Spring Framework 6.2.19）で構成した実習です。解凍後にこのREADMEとpom.xmlがあるディレクトリで `mvn test` を実行してください。`mvn -version` で使用中のJavaを確認できます。初回の依存ライブラリやMavenプラグインの取得にはネットワークが必要です。実習の処理はローカルで完結します。

## 実行する4件

StockMappingsTestはMOCK環境でのみ動作します。Actuatorはtestスコープです。実サーバー、外部の管理エンドポイント、実際の在庫は使いません。テストの設定を業務アプリへ転記する必要はありません。

- Controllerを登録しない場合、在庫照会の一覧は0件、GET /api/stock/A12 は404です。
- 登録する場合は1件あります。GET /stock/A12 は404、POST /api/stock/A12 は405です。
- GET /api/stock/A12 は200で、StockController.quantityがA12=7を返します。

最初の3件は意図したHTTPエラーを期待するテストです。いずれもテスト自体は合格します。MockMvcのテストでコンテナ側のDispatcherServletが未初期化の場合に備え、テスト開始時にMockServletConfigで初期化します。一覧全体が空のまま未登録と判定しないこともチェックします。

実習では商品コードを文字列に付けて固定の数量を返します。認証、WebFlux、リバースプロキシ、コンテキストパス、実際のHTTP通信は検証対象外です。
