# Spring BootでBean名が衝突するときの再現

配送方法は通常便500円、速達便900円。Javaのメソッド名が異なっても、2つの `@Bean` が同じ名前 `standardShippingFee` を登録しようとするとSpring Bootは起動できません。登録名を分けてから、単一の `ShippingFee` を受け取る見積もりに `@Qualifier("expressShippingFee")` で速達便を指定します。

## 実行方法

JDK 17とMaven 3.9系で、`pom.xml` があるフォルダーから実行します。Spring Bootは3.5.16です。初回の依存が未取得ならMavenの取得が必要ですが、テスト自体はHTTPサーバー、外部API、DBに接続しません。

```sh
mvn test
```

依存を取得済みなら `mvn -o test` でも実行できます。失敗例は起動例外の種類と中身をJUnitのテストが検証するため、5件すべてが成功すればMavenは `BUILD SUCCESS` になります。

| 状態 | 確認すること |
| --- | --- |
| 2つの `@Bean` が `standardShippingFee` を登録 | `BeanDefinitionOverrideException`。競合したBean名と、既存・新規のファクトリーメソッドを読む |
| 同名のままで `@Qualifier` を付ける | 同じ登録例外。注入先だけ直しても登録は通らない |
| 名前を `standardShippingFee` と `expressShippingFee` に分け、型だけで注入 | `UnsatisfiedDependencyException` の最も具体的な原因が `NoUniqueBeanDefinitionException`。候補が2つ |
| 異なる名前を使い、注入側の `@Qualifier` で速達便を指定 | 2つとも登録され、見積もりは900円。通常便500円も残る |
| 実験で同名の定義の上書きを許可 | 1件しか残らない。同じサンプルで構成の順を逆にして、保持される送料が変わることも確認 |

上書きの実験は、衝突を見えなくして起動させることと、両方の配送方法を保持したまま修正することが違うと示すためのものです。登録順に依存した運用や、アプリ全体の設定で上書きを許可する修正は、この例では勧めません。

- 実装・構成の全文 `src/main/java/info/syachiku/beanconflict/ShippingConfigurations.java`
- テストの全文 `src/test/java/info/syachiku/beanconflict/ShippingConfigurationsTest.java`
