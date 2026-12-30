# 除外一覧のNULLと候補のNULLを区別する

JDK 17、Maven 3.9系、JUnit Jupiter 5.12.2、H2 2.3.232を使います。このフォルダで `mvn test` を実行します。初回は依存関係の取得が必要です。各テストで `jdbc:h2:mem:` に接続して専用の表を作り、終了時に破棄します。外部DBや実際の業務データは不要です。

`src/main/resources` の4つのSQLを `src/main/java/example/CandidateQuery.java` で読み、`src/test/java/example/CandidateQueryTest.java` で行IDと真偽値を検証します。テストは5件です。

候補は行1が顧客番号10、行2が20、行3は未採番です。

| 除外する番号 | not-in.sql | filtered-list.sql | not-exists.sql | known-only.sql |
|---|---|---|---|---|
| 10とNULL | なし | 2 | 2,3 | 2 |
| 10だけ | 2 | 2 | 2,3 | 2 |
| NULLだけ | なし | 1,2,3 | 1,2,3 | 1,2 |
| 空の表 | 1,2,3 | 1,2,3 | 1,2,3 | 1,2 |

`seeFalseAndUnknownBeforeFiltering` では最初の条件で行1がFALSE、行2と3がUNKNOWNになることを検証します。候補の未採番も除くなら `known-only.sql` を使います。除外表の未採番は比較から外してよい、という架空の業務条件です。0件になるSQLも再現用なので全件成功します。

他のDB製品に対する検証、複数列の比較、実行計画の比較は行いません。
