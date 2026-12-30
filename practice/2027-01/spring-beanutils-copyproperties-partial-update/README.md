# SpringのBeanUtils.copyPropertiesで既存の値が消える｜DTOから表示名だけを更新する方法

JDK 17、Maven 3.9系、Spring Boot 3.5.16（Spring Framework 6.2.19）で構成した実習です。解凍後にこのREADMEとpom.xmlがあるディレクトリで `mvn test` を実行してください。`mvn -version` で使用中のJavaを確認できます。初回の依存ライブラリやMavenプラグインの取得にはネットワークが必要です。実習の処理はローカルで完結します。

## 7件の期待値

CustomerChangesTestが既存顧客「東支店・内線42・C-10」と、テスト用DTO「東営業所・null・C-99」を比較します。SpringのBeanUtilsを呼び出します。Springコンテナ、DB、HTTP通信は使いません。

- copyAllは連絡先がnull、番号がC-99になる不具合を再現します。
- skipContactでは連絡先だけ保護され、番号はC-99のまま誤って上書きされます。
- renameは表示名だけ東営業所にし、内線42・C-10を維持します。
- 表示名がnull、空文字、半角空白3文字の3件はIllegalArgumentExceptionで全項目を変更しません。
- removeContactは連絡先だけをnullにします。

間違った更新結果も再現のために検証しています。JUnitは7件とも成功が期待値です。修正箇所を単独で試すには `mvn "-Dtest=CustomerChangesTest#changesOnlyDisplayName" test` を実行します。リクエストのキー有無、権限、永続化後のデータは検証対象外です。
