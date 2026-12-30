# Boolean が null なら判断をどう変えるか

JDK 17 と Maven 3.9 系で、展開した `pom.xml` のある場所から次を実行します。

```sh
mvn clean test
```

- `ConsentRegistrationTest` の6件は、同意が未回答、拒否、同意のときに登録と通知をどう扱うか確認します。
- `BooleanInputTest` の9件は、条件式と代入での例外、true以外と明示的なfalse、フィールドの初期値、Streamの評価、SQLの既定値、未移行と更新の判定を調べます。SQLは `src/test/resources/feature-flags.sql` をH2 2.3.232のメモリDBで実行します。外部DBは使いません。

例外を自分で見る場合は、次のコマンドを1行ずつ試してください。どちらも意図的に `NullPointerException` になります。

```sh
java src/main/java/BooleanUnboxingDemo.java
java src/main/java/BooleanUnboxingDemo.java assign
```

最初はif条件、次は代入で止まります。テストではどちらも `assertThrows` で確かめます。`TRUE / FALSE / NULL` を読み直すJDBCの実習、PATCHの実習、Mapと三項演算子の実習は記事中の別プロジェクトで扱います。
