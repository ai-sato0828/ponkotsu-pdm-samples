# Springの@Transactionalが自己呼び出しで効かない｜別のBeanに分けてロールバックを確認する

JDK 17、Maven 3.9系、Spring Boot 3.5.16（Spring Framework 6.2.19）で構成した実習です。解凍後にこのREADMEとpom.xmlがあるディレクトリで `mvn test` を実行してください。`mvn -version` で使用中のJavaを確認できます。初回の依存ライブラリやMavenプラグインの取得にはネットワークが必要です。実習の処理はローカルで完結します。

## H2で再現する4経路

ShipmentRollbackTestがテストごとに固有のインメモリH2を作り、終了時に破棄します。最初は出荷と履歴がともに0件です。テスト側からトランザクションを始めず、ShipmentServiceに渡したProbeで最初のINSERT直後の状態を観測します。

- runWithoutBoundaryで失敗させると、トランザクションなし、出荷1件・履歴0件です。意図的な不具合です。
- 別BeanのShipmentBatch.executeからsaveを呼んで失敗させると、有効、出荷0件・履歴0件です。
- 外側のrunAsOneで開始して失敗させても、有効、0件・0件です。
- ShipmentBatch.executeが正常終了すると、有効、1件・1件です。

失敗は履歴用SQLの前にProbeが投げるIllegalStateExceptionです。4件ともテストは合格が期待値です。誤った呼び方だけを再現するには `mvn "-Dtest=ShipmentRollbackTest#selfInvocationLeavesShipment" test` を使います。複数件の一括処理、別スレッド、分散トランザクション、実際の業務DBは対象外です。
