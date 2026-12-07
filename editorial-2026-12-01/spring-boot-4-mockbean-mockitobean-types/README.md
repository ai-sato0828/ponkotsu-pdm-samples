# Spring Boot 4でクラス宣言の複数モックを移行するサンプル

Spring Boot 3.5.16の `@MockBean({StockGateway.class, DeliveryGateway.class})` と、Spring Boot 4.0.10の `@MockitoBean(types = {StockGateway.class, DeliveryGateway.class})` で同じ業務サービス・同じ2テストを実行します。JDK 17以上とMaven 3.9系を使います。初回はMavenの依存取得が必要です。テスト自体は外部サービスやDBに接続しません。

```sh
mvn -f boot3/pom.xml test
mvn -f boot4/pom.xml test
bash verify.sh
```

最後のコマンドは両成功例に加え、Boot 4のテストを一時フォルダーに複製して意図したコンパイルエラー3件（旧import、引数の配列をそのまま渡す、単一型を位置引数で渡す）を確認します。成功例のファイルは書き換えません。依存がキャッシュ済みなら `bash verify.sh -o` で実行できます。Mavenを直接指定する場合は環境変数 `MVN` に実行ファイルを指定します。

- `common/src/main/java/example/pdm/` にテスト対象、2つの依存インターフェース、実Beanの設定が入っています。3つのディレクトリの位置関係を保って実行してください。
- `boot3/src/test/java/example/pdm/DeliveryQuoteServiceTest.java` と `boot4/src/test/java/example/pdm/DeliveryQuoteServiceTest.java` は、注釈とそのimport以外が同じです。
- SKU `MUG-001` を2個送ります。在庫モックが3個なら郵便番号 `100-0001` の送料モック450円が返り、在庫・送料の両方を呼んだことを確認します。在庫が1個なら見積りなしになり、送料計算は呼ばれません。
- 実Beanは在庫10個・送料880円を返すサンプル内の実装です。各テストはこの値と異なるモック値を指定します。2つのモックはいずれもインターフェースなので、サンプルではエージェントの自己アタッチが不要なMockitoのsubclass mock makerを使用します。
