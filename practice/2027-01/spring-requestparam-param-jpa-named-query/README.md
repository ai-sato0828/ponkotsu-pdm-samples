# Spring Bootの@RequestParamと@Paramの違い｜ControllerとJPAで名前を合わせる場所

JDK 17、Maven 3.9系、Spring Boot 3.5.16（Spring Framework 6.2.19）で構成した実習です。解凍後にこのREADMEとpom.xmlがあるディレクトリで `mvn test` を実行してください。`mvn -version` で使用中のJavaを確認できます。初回の依存ライブラリやMavenプラグインの取得にはネットワークが必要です。実習の処理はローカルで完結します。

## 注文の検索と引数名の照合

Spring Data JPA 3.5.13、Hibernate ORM 6.6.53.Final、H2 2.3.232で動作を確認します。OrderLookupTestでテスト用のインメモリH2だけを指定しています。Webサーバーを起動せずMockMvcを使います。

- 注文はA12の42、B90の43です。code=A12は200で[42]、code=X00は200で[]を返します。
- customerCode=A12の指定と入力なしの2件は、必須のcodeがなく400です。
- テスト用のlab.mismatch.BrokenQueriesは@Paramの引数名だけを意図的に変更しています。別のコンテキストで、初期化DEFAULTでの起動成功とorderIds呼び出し時のQueryParameterExceptionを検証します。

5件ともテスト自体は成功します。最後の1件だけを確認する場合は `mvn "-Dtest=OrderLookupTest#mismatchedQueryFailsWhenInvoked" test` を使います。テーブルは実習の起動・終了時に生成と破棄を行います。接続先を実DBへ変更しないでください。実際のログインや注文の権限、ほかのJPA実装の挙動は対象外です。
