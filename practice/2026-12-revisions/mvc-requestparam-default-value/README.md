# keyword を空にしたときだけ 200 になる理由

JDK 17、Maven 3.9系、Spring Boot 3.5.16 の実習です。展開したフォルダーの pom.xml が見える場所で `mvn test` を実行します。初回は依存ライブラリの取得が必要です。MockMvc を使うためサーバーの起動や外部DBは不要です。

- [SearchController.java](src/main/java/lesson/SearchController.java) の `/api/employees` と `/defaults/api/employees` は、keyword の既定値の有無を比べるため、別のURLで同時に使えるようにしました。
- [SearchControllerTest.java](src/test/java/lesson/SearchControllerTest.java) の `requiredAndDefault` の4行は、どちらも同じ入力です。「省略」「空文字」「半角空白」「A」を順に比較します。入力値を変換する独自設定は使いません。
- `optionalAndValidOnly` は required=false に制約を組み合わせる場合と、@Valid しか付けない場合を比べます。
- `badBindingResultPosition` は、単一の @RequestParam 直後の BindingResult に入力エラーを受け取ろうとして失敗する例です。`formCollectsErrors` の Form と比べます。
- 注文の `/dto-only` と `/dto-and-query` は、同じ JSON に対する例外のクラスを比較します。注文を保存したり外部サービスを呼び出したりしません。

伝統的なAOPとMVC標準の比較、社員検索の10 URLの試験とは独立したプロジェクトです。
