# Spring Data JPAのページング後に絞ると、一覧と総件数がずれる

受注画面の「有効な注文だけ」を開いたのに、1ページ目が空で「次へ」が出るケースを再現します。同じ4行、同じ並び順、同じページサイズで、絞り込みを行う場所だけを変えます。

## 実行する

JDK 17とMaven 3.9系を使います。ZIPを展開し、`pom.xml` があるディレクトリで次を実行します。テストで使うデータベースはメモリ上のH2です。Webサーバー、外部DB、外部APIは使いません。

```sh
mvn test
```

依存を取得済みの環境では `mvn -o test` でも実行できます。オフラインでの初回依存取得はできません。

## 注文と期待結果

注文IDの昇順で、ID 1・2は `CANCELED`、ID 3・4は `OPEN` です。画面の1ページ目を `page=0`、2ページ目を `page=1` と数え、`size=2` とします。

| 検索の仕方 | ページ | 画面に出るID | `totalElements` | `totalPages` | `hasNext` |
| --- | ---: | --- | ---: | ---: | --- |
| `findAll` で取得後に `filter` | 0 | `[]` | 4 | 2 | `true` |
| `findAll` で取得後に `filter` | 1 | `[3, 4]` | 4 | 2 | `false` |
| `findByStatus(OPEN, pageable)` | 0 | `[3, 4]` | 2 | 1 | `false` |

取得後の `filter` で変わるのは、そのページの中身だけです。1ページ目では、すでに取り出したID 1・2を落としても、その後ろのID 3・4が補充されません。`PageImpl` に全注文の総件数を渡すと、4件の一覧としてページ数や「次へ」が判定されます。

修正後は一覧に出す注文の条件を `findByStatus` に渡します。データベースが `OPEN` の行に絞ってからページを取得するので、同じ `Pageable` を使っても1ページ目にID 3・4が来ます。`Pageable` を作る順番や `PageImpl` の数字を手で編集する話ではありません。

## コードの読みどころ

| ファイル | 確認する箇所 |
| --- | --- |
| `OrderQueries.java` | `filterAfterPaging` と `findOpenOrders` の差。`Pageable` は変えていません。 |
| `OrderRepository.java` | 一覧の絞り込みを `findByStatus` の検索条件にします。 |
| `OrderPaginationTest.java` | 一覧のIDと総件数、総ページ数、「次へ」の有無をセットで確かめます。 |

テスト出力の `RESULT` 行には一覧の値、`SQL` 行にはHibernateが発行した検索文が出ます。データの登録に使ったSQLは比較に含めていません。修正後の `size=2` では一覧SQLと `COUNT` の両方に `where … .status=?` が入ります。`?` は値 `OPEN` を渡す場所です。

## 境界も確かめる

- 取消済みしかない場合、修正後の1ページ目は空、`totalElements=0`、`totalPages=0`、`hasNext=false` です。「1ページ目だけ空で、次に有効注文が残る」とは違います。
- 同じ2件を `size=3` の1ページ目で取ると、ページが埋まらないため、今回のSpring Data JPAは `COUNT` を発行せずに総件数2を求めます。修正の基準は `COUNT` が常に見えることではなく、一覧と総件数で同じ絞り込み条件を使うことです。

このサンプルは1テーブルのシンプルな条件に限ります。JOINによる行の重複、独自の `countQuery`、並行更新、本番DBでの性能は検証していません。
