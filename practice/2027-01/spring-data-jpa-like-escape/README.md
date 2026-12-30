# 記号をそのまま含む商品コードを部分一致で探す

JDK 17・Maven 3.9系・Spring Boot 3.5.16・Spring Data JPA 3.5.13・Hibernate ORM 6.6.53.Final・H2 2.3.232・JUnit Jupiter 5.12.2を使います。このフォルダから `mvn test` を実行してください。初回は依存関係の取得が必要です。`@DataJpaTest` でインメモリのH2を使い、テストごとにロールバックします。外部DBは不要です。

`src/main/java/example/ProductRepository.java` に、入力をそのまま前後の%で囲む例、メソッド名のContains、ESCAPEを指定したJPQLを用意しました。`ProductSearch.java` は明示的に記号を処理してからパラメーターを渡します。`src/test/java/example/ProductRepositoryTest.java` で6件を実行します。

- %の検索は未処理のLIKEがID 1〜7、文字として検索すると3と5です。
- _の検索は未処理のLIKEがID 1〜6、文字として検索すると1です。
- A_01は未処理のLIKEがID 1〜4、文字として検索すると1です。
- !は4と5、!%は5、X0は2、ZZは0件です。Containsと明示的に処理した検索で比べます。
- 空文字列をContainsに渡すとID 1〜7が返ります。ここではProductSearchを通すとnullと空文字列を拒否します。空白だけの入力を拒否する処理は入れていません。

未処理の例も再現するため全件成功が期待値です。実習は文字列の部分一致が対象で、認可、照合順序、DB製品ごとの追加の記号や実行計画は扱いません。
