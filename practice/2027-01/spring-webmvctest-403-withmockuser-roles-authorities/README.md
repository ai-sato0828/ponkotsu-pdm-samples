# Spring Bootの@WebMvcTestでGETが403になる｜@WithMockUserのrolesとauthoritiesの違い

JDK 17、Maven 3.9系、Spring Boot 3.5.16（Spring Framework 6.2.19）で構成した実習です。解凍後にこのREADMEとpom.xmlがあるディレクトリで `mvn test` を実行してください。`mvn -version` で使用中のJavaを確認できます。初回の依存ライブラリやMavenプラグインの取得にはネットワークが必要です。実習の処理はローカルで完結します。

## 権限ごとの期待値

OrderPermissionTestがGET /ordersのみを自作のMockMvcに渡します。OrderPolicyのSecurityFilterChainを読み込み、利用者を登録していないInMemoryUserDetailsManagerと、呼び出し回数を数えるTestOrdersを使います。利用者情報や認証用データを入力する必要はありません。

- 未認証では401、照会0回。
- roles = ORDER_READでは実際の権限名がROLE_ORDER_READになり、403、照会0回。
- authorities = ORDER_READでは200、本文order-42、照会1回。
- authorities = ORDER_WRITEでは403、照会0回。

4件ともテストの成功が期待値です。拒否の例だけなら `mvn "-Dtest=OrderPermissionTest#roleDoesNotMatch" test` を使います。認可の条件は変更せず、利用者を入れ替えて比較します。Spring Security 6.5.11を使用します。実際のログイン、外部の認証基盤との連携、ロール階層、POSTやCSRFの動作は比較に含みません。
