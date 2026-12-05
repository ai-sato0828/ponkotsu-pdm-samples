# SQLiteで注文一覧のJOINを試す

注文一覧は「注文1件につき1行。明細がない注文も残す」という仕様です。SQLiteのメモリー上に作る練習用データだけを読み書きするので、外部データベースやパッケージの追加は不要です。

## すぐ試す

ZIPを展開したら、端末で `sql-order-join` フォルダーに移動します。SQLite CLIを開き、次のコマンドを同じセッションで実行してください。`:memory:` を使うため、終了すると練習用テーブルは消えます。既存のデータベースには `01-setup.sql` を読み込まないでください。

```text
$ sqlite3 :memory:
sqlite> .headers on
sqlite> .mode column
sqlite> .nullvalue NULL
sqlite> .read 01-setup.sql
sqlite> .read 02-inner-join.sql
sqlite> .read 03-count-diagnosis.sql
sqlite> .read 04-order-list.sql
sqlite> .quit
```

CLIがなく、Python 3の標準 `sqlite3` が使える場合は、同じ3つのSQLの実行結果をテストで確認できます。外部モジュールは使いません。

```sh
python3 verify.py
```

## 何を比べるか

| ファイル | 確かめること |
| --- | --- |
| `01-setup.sql` | 注文101に数量2×500円と数量1×600円、注文102に数量1×1,000円の明細を作る。注文103に明細は作らない |
| `02-inner-join.sql` | 明細一覧では注文101が2行、注文102が1行。明細のない注文103は出ない |
| `03-count-diagnosis.sql` | 注文103の結合後の行は1行でも、明細は0件。合計の補正前は `NULL`、補正後は `0` |
| `04-order-list.sql` | 注文1件につき1行にまとめ、明細件数と合計金額を表示する |
| `verify.py` | 3つのクエリについて、列名と全行を照合する |

`04-order-list.sql` の結果は次のとおりです。

| order_id | item_count | total_yen |
| ---: | ---: | ---: |
| 101 | 2 | 1600 |
| 102 | 1 | 1000 |
| 103 | 0 | 0 |

`item_count` は明細の行数です。注文101の商品の数量は2＋1で3個ですが、明細は2件と数えます。
