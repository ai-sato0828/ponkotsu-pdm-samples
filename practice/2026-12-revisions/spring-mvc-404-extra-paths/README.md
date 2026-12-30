# Controllerの登録とURLの違いから404を切り分ける

[対応記事](https://syachiku-uz.info/spring-boot-404-not-found-controller/)

JDK 17とMaven 3.9系を使用します。ZIPを展開し、`pom.xml` があるフォルダーで `mvn test` を実行します。初回は依存ライブラリの取得に通信が必要です。配布時の期待結果は4件成功です。業務のDBや外部サービスは使いません。

`src/test/java/MappingTest.java` の4件をMockMvcで実行します。記事前半のUserControllerと分けた、画面用Controllerの練習です。実サーバーと画面テンプレートは使いません。

- `/admin/orders/detail/7` に対し `order/detail` というビュー名と注文7を返します。`/order/detail` へ直接送ると404です。
- `plain.ReportController` は普通のクラスとして渡してもMVCのハンドラにはなりません。`annotated.ReportController` は `@Controller` があるので `/reports` を受けます。

ここでは登録された候補を明示的に渡し、アノテーションの差を比較します。実アプリのコンポーネントスキャンは範囲外です。
