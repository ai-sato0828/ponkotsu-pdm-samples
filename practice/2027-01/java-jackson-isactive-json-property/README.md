# Jacksonで通知設定のJSON名をそろえる

## 実行方法

JDK 17とMaven 3.9系を用意します。Jackson Databind 2.21.4とJUnit Jupiter 5.12.2を使います。初回は依存関係やプラグインの取得にネット接続が必要になることがあります。テスト自体は外部サービスを使いません。

1. このフォルダーの `pom.xml` と同じ階層で `mvn -version` を実行し、使われるJavaのバージョンを確認します。
2. `mvn test` で実行します。結果の詳細は `target/surefire-reports/` に出力されます。
3. `src/main/java/example/NoticeSettings.java` と `src/test/java/example/NoticeSettingsTest.java` を開き、次の条件と期待値を見比べてください。

## 5件の検証

1. `PrivateField` では非公開の `isActive` フィールドを公開メソッドから読み、JSONには `active` が出ます。
2. `TwoNames` は意図してフィールドも公開する比較用クラスです。`isActive` と `active` が同時に出ます。
3. `PrivateField` に `{"isActive":true}` を送ると既定の設定では `UnrecognizedPropertyException` です。未知の項目を無視するとfalseのままになります。
4. `Contract` では `@JsonProperty` で `isActive` を指定し、trueとfalseの入力、出力の項目名と数、再読み込みを確認します。
5. `Contract` は `active` という名前を受け付けません。

Jackson Databind 2.21.4単体での実習です。未知の項目を無視する読み取りだけ明示的に設定を変えます。アプリケーション固有のObjectMapper設定、SpringによるHTTP変換、Lombokで生成されるメソッド、未送信やnullの更新規則は対象外です。
