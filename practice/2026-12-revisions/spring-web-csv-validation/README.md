# ControllerとServiceの分担

FormからCommandへ渡す値、形式チェックとメール重複の業務判断、HTMLの項目エラーとJSONの409、保存処理の呼出有無を確認します。

対応記事：[FormとDTOを分ける判断](https://syachiku-uz.info/spring-form-dto-difference/)・[ControllerとServiceの分担](https://syachiku-uz.info/spring-validation-controller-service/)。

JDK 17とMaven 3.9系を用意し、このフォルダーで実行します。

```sh
mvn test
```

## どこまで入力が進むか

- `RegistrationFlowTest` の7件が、Webから受け取った値、保存の呼び出し、エラー時の応答を調べます。
- `BatchValidationBoundaryTest` の4件が、同じ空欄と不正なアドレスをJSON・Service直接呼出し・CSV入力検証経由で比べ、正しい1行で保存が1回かを確認します。

CSVの4件だけを試すには `mvn -Dtest=BatchValidationBoundaryTest test` を実行します。テストはCSVを読み取った後の1行から始めます。名前とメールの違反が残る行で `UserService` を直接呼ぶと、モックの保存処理まで進みます。`registerCsv` を通すと、その前に入力エラーになります。

全11件です。Repositoryはモックです。実データベースへの保存や同時登録は別の実習で扱います。
