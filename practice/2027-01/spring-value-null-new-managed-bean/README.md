# Springの@Valueがnullになる原因｜newしたインスタンスとコンストラクタの実行時点を確認する

JDK 17、Maven 3.9系、Spring Boot 3.5.16（Spring Framework 6.2.19）で構成した実習です。解凍後にこのREADMEとpom.xmlがあるディレクトリで `mvn test` を実行してください。`mvn -version` で使用中のJavaを確認できます。初回の依存ライブラリやMavenプラグインの取得にはネットワークが必要です。実習の処理はローカルで完結します。

## 5件のテスト

FieldHeadingのコンストラクタ内でフィールドを早く参照する箇所と、テストでコンテナ外から引数なしで生成する箇所は意図した失敗例です。

- 同じコンテキストで手動生成分はnull、管理Beanの支店は東京支店です。
- 管理Beanでも、コンストラクタで組み立てた見出しは「null 月報」。後から作ると「東京支店 月報」です。
- コンストラクタで支店名を受け取るReportHeadingと、利用側のMonthlyReportは「東京支店 月報」です。
- @Beanが返したFieldHeadingは初期値が「null 月報」、注入後は「大阪支店 月報」です。
- Javaだけで福岡支店を渡すと「福岡支店 月報」。空白だけの支店名は例外になります。

すべて合格が期待値です。初期化順だけを確認する場合は `mvn "-Dtest=ReportHeadingTest#fieldIsInjectedAfterConstructor" test` を使います。設定はテスト内から与えます。実ファイルの読込順、キー欠落時の例外、帳票ファイルの出力は対象外です。
