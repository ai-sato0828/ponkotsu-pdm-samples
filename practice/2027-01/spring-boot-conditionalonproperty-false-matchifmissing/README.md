# Spring Bootの@ConditionalOnPropertyでBeanを切り替える｜false・未設定・空文字の違い

JDK 17、Maven 3.9系、Spring Boot 3.5.16（Spring Framework 6.2.19）で構成した実習です。解凍後にこのREADMEとpom.xmlがあるディレクトリで `mvn test` を実行してください。`mvn -version` で使用中のJavaを確認できます。初回の依存ライブラリやMavenプラグインの取得にはネットワークが必要です。実習の処理はローカルで完結します。

## 起動する10条件

FormatSwitchTestで、未設定・false・true・tru・空文字を2構成に渡します。環境側からreport.csvが設定されている場合は実習用に切り分けます。

- LooseではCSV用のBeanだけを登録の対象にします。未設定とfalseは対象なし。true、tru、空文字では42,7と出力できます。
- ExplicitではReportも登録します。未設定とfalseはtextで「商品42 在庫7」、trueはcsvで「42,7」です。truと空文字ではFormatterが存在せず、起動失敗になります。

2件の意図した起動失敗をテストが検出すれば、10件とも成功します。失敗条件だけなら `mvn "-Dtest=FormatSwitchTest#invalidValueLeavesReportWithoutFormatter" test` を使います。実ファイルやHTTP通信は使いません。出力は固定の整数2値に限る実習です。任意の文字列を含むCSVのエスケープ、設定ファイルの読み込み優先順位、起動後の動的な切り替えは扱いません。
