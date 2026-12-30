# Springの@RequestParam Listで複数の値を受け取る

対応記事　https://syachiku-uz.info/spring-requestparam-list-multiple-values/

JDK 17、Maven 3.9系、Spring Boot 3.5.16の管理するSpring MVCを使用します。初回は依存ライブラリを取得できる環境を用意します。展開後、`pom.xml` のある場所で次を実行します。

```sh
mvn test
```

JUnitのテスト13件で、失敗・エラー・スキップはいずれも0件が期待結果です。Unix系では `sh verify.sh` でも実行できます。

- 実装 `src/main/java/example/BatchLookupController.java`
- テスト `src/test/java/example/BatchLookupControllerTest.java`
- `/before/orders` は単数のLongを使う例です。同名のidに10と20を指定すると、この設定では10だけが残ります。
- `/orders` はListで受けます。idで2件、id[]で2件のときはそれぞれ両方を受け取れますが、idとid[]を混ぜるとid側だけ残ります。id[0]とid[1]だけなら400です。
- `/checked/orders` はidの同名指定で1件以上を送る例です。空リスト、null要素、角括弧付きキー、カンマ入り値を400にします。0以下の値、重複、最大件数、閲覧権限や実在の判定は扱いません。

MockMvcのstandaloneSetupで変換結果と応答を確認します。実ブラウザーでのURLエンコードやプロキシ、DB、認可の検証は含みません。
