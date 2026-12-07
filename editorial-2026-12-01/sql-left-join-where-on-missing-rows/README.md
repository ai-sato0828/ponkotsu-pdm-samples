# 出荷0件の倉庫を残す LEFT JOIN の実習

対象日の出荷が0件でも、稼働中の倉庫を日次レポートに表示します。「対象日と出荷済み」は出荷行の条件、「稼働中」は一覧に残す倉庫の条件です。対象日の基準は既に決められている前提で、実習の日付列は ISO 8601 の日付文字列だけを使います。実際の日時列やタイムゾーンの扱いは含みません。

## まずテストを実行する

Python 3.9 以降で実行します。標準の `sqlite3` が提供されていれば依存の追加は不要です。

```sh
python3 verify.py
```

各テストがその場でメモリー内の SQLite データベースを作るため、既存データベースへの接続や更新は発生しません。`fixture.sql` を実際のデータベースで読み込まないでください。

## SQLを一つずつ実行する

SQLite のコマンドラインが利用できる場合は、同じフォルダーで `sqlite3 :memory:` を起動し、同じセッションで次を実行します。

```text
.headers on
.mode column
.read fixture.sql
.parameter init
.parameter set :report_date "'2026-12-07'"
.read 01-right-filter-in-where.sql
.read 02-or-is-null-in-where.sql
.read 03-right-filter-in-on.sql
.read 04-inner-join.sql
```

| SQL | `warehouse_id, shipped_count` |
| --- | --- |
| `01-right-filter-in-where.sql` | `(101, 2)` |
| `02-or-is-null-in-where.sql` | `(101, 2)`, `(102, 0)` |
| `03-right-filter-in-on.sql` | `(101, 2)`, `(102, 0)`, `(103, 0)` |
| `04-inner-join.sql` | `(101, 2)` |

102には出荷レコード自体がありません。103には前日に出荷済みと当日に取消済みのレコードがあり、どちらも当日の出荷には該当しません。両者の違いは `OR s.id IS NULL` だけでは救えない行を特定するのに使います。104は当日の出荷が1件あっても休止中なので、どの結果にも含めません。最後の `INNER JOIN` は、当日に出荷のある稼働中倉庫だけを表示したい場合の別仕様です。

修正版の `COUNT(s.id)` を `COUNT(*)` に変えると、出荷0件の102・103が各1件と数えられます。`WHERE w.active = 1` を `ON` に移すと、休止中の104まで0件として残ります。付属テストは、この二つの相違と、対象日を12月6日にすると103だけが1件になることも確認します。
