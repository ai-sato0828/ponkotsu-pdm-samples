# JUnit 5の `@MethodSource` で送料の境界値を検証する

必要な環境はJDK 17とMaven 3.9系です。JUnitは5.12.2を固定します。`pom.xml` のあるディレクトリーで実行します。外部サービス、データベース、Webサーバーは使いません。初回にMavenが依存を取得する場合があります。取得済みなら `-o` も使えます。

| 会員 | 注文小計 | 期待する送料 |
| --- | ---: | ---: |
| REGULAR | 9,999円 | 500円 |
| REGULAR | 10,000円 | 0円 |
| PREMIUM | 4,999円 | 500円 |
| PREMIUM | 5,000円 | 0円 |

## 修正版

```sh
mvn test
```

`ShippingFeeTest.java` の `static Stream<Arguments> cases()` が列挙した4件を実行します。送料の実装は `ShippingFee.java` です。

## 失敗と修正を比べる

```sh
sh verify.sh non-static
sh verify.sh per-class
sh verify.sh external-non-static
sh verify.sh external-static
```

| 実行モード | 変えた条件 | 期待する結果 |
| --- | --- | --- |
| `non-static` | 既定のライフサイクルで同一クラスの供給メソッドをインスタンスメソッドにする | JUnitが供給メソッドを拒否し、送料の各テストケースは開始されず、Mavenは非ゼロ終了 |
| `per-class` | 同一クラスのインスタンスメソッドを `@TestInstance(PER_CLASS)` で使用 | 4件成功 |
| `external-non-static` | `PER_CLASS` のテストから、別クラスのインスタンスメソッドを指定 | JUnitが別クラスの供給メソッドを拒否し、Mavenは非ゼロ終了 |
| `external-static` | 別クラスの供給メソッドに `static` を付ける | 4件成功 |

失敗例は `repro/` にあり、通常の `mvn test` には入りません。スクリプトは指定した1ファイルを一時コピーに置き、Mavenの終了コードをそのまま返します。各比較は同じ4組の入力と期待値を使用します。`PER_CLASS` にするとテストインスタンスをクラス単位で共有するため、単に入力を列挙するだけなら同一クラスの `static` メソッドを使うほうが変更を絞れます。
