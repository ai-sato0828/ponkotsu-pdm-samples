# Spring Bootの@ConfigurationPropertiesでネストした設定が検証されない｜@Validと@NotNullの違い

JDK 17、Maven 3.9系、Spring Boot 3.5.16（Spring Framework 6.2.19）で構成した実習です。解凍後にこのREADMEとpom.xmlがあるディレクトリで `mvn test` を実行してください。`mvn -version` で使用中のJavaを確認できます。初回の依存ライブラリやMavenプラグインの取得にはネットワークが必要です。実習の処理はローカルで完結します。

## 比較する設定

DeliverySettings.java に置いた4種類のrecordを、DeliverySettingsTest.java が個別に登録します。名前は任意です。試行回数は初回を含みます。

- PresenceOnlyでは回数0の子が作られ、起動します。
- ContentsOnlyでは子の設定がなくても起動し、子はnullです。
- Requiredでは子全体なしならretryのNotNull、name=nightだけならretry.attemptsのNotNull、attempts=0なら同じ項目のMinで起動に失敗します。attempts=1なら起動します。
- CreateChildでは子全体なしでも子が作られ、retry.attemptsのNotNullで起動に失敗します。

7件すべてが成功すれば想定どおりです。起動に失敗する4件は警告が出ることがあります。テストが例外の種類と違反内容を確認しています。個別に試す場合は `mvn "-Dtest=DeliverySettingsTest#zeroFailsMinimum" test` を実行してください。

ApplicationContextRunnerに値を直接渡します。配送処理やファイル探索順、環境ごとの外部設定の優先順位は対象外です。手元に同じdelivery.retryのシステムプロパティや環境変数がある場合は、実習用に切り分けてください。
