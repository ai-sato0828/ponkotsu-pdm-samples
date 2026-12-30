# 一括更新後に古い状態を参照する例

JDK 17・Maven 3.9系・Spring Boot 3.5.16・Spring Data JPA 3.5.13・Hibernate ORM 6.6.53.Final・H2 2.3.232・JUnit Jupiter 5.12.2を使います。このフォルダから `mvn test` を実行してください。初回は依存関係の取得が必要です。`@DataJpaTest` でインメモリのH2を使い、テストごとにロールバックします。外部DBは不要です。

`src/main/java/example/DispatchRepository.java` の3メソッドは同じJPQLを実行します。`src/test/java/example/DispatchRepositoryTest.java` の6件で読み取り対象と更新順を比べます。

1. READYを2件更新するとDBはSENTですが、取得済みのID 1はREADYのままです。再実行の更新件数は0です。
2. 自動clearでは取得済みのID 1と更新対象外のID 3が管理を離れます。古い変数はREADY、新しく取得したID 1はSENTです。
3. 管理中のID 1をrefreshすると元の変数がSENTになり、ID 3は引き続き管理されます。
4. 同じテーブルでAUTOを使うと、この実行では明示的にflushを指示しなくても変更後のメモafterが残ります。
5. COMMITでclearのみの場合、この実行ではID 3の未反映のメモが失われ、再取得した値はbeforeです。
6. COMMITで明示的な事前flushと自動clearを使うと、再取得した値はafterです。

古い値や未反映のままのメモも検証するため、配布状態で全件成功します。COMMIT時の照会結果はJPA実装などに依存します。テストの目的は同一トランザクション内の確認です。外部送信、最終コミット、他の接続からの可視性、競合制御は扱いません。
