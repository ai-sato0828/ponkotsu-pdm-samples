# JdbcTemplateで窓口の有無と備考の有無を区別する

JDK 17、Maven 3.9系、Spring Boot 3.5.16、Spring JDBC 6.2.19、H2 2.3.232、JUnit Jupiter 5.12.2を使います。このフォルダで `mvn test` を実行してください。初回は依存関係の取得が必要です。インメモリのH2にだけ接続し、`@JdbcTest` のトランザクションでテスト用の行をロールバックします。

`src/main/java/example/DeskLookup.java` の3通りの取り出し方を `src/test/java/example/DeskLookupTest.java` で比べます。次の4条件と件数の集計の計5件です。

| コード | SELECTの行数 | requiredNoteColumn | findDesk |
|---|---|---|---|
| SOUTH | 0 | EmptyResultDataAccessException | Optional.empty |
| NORTH | 1 | null | ID 2、備考nullの窓口 |
| EAST | 1 | 2階 | ID 1、備考2階の窓口 |
| WEST | 2 | IncorrectResultSizeDataAccessException | 同じ例外 |

単一の列を `Optional.ofNullable` に渡しても0件の例外は消えません。`GROUP BY` のない `count(*)` はSOUTHで0、WESTで2を1行で返します。例外も検証するため全件成功が期待値です。

比較用に同一コードの2行を登録しています。実際の一意制約、他製品、同時更新、Web応答は検証対象外です。`DataAccessUtils.optionalResult` にはSpring Framework 6.1以降が必要です。
