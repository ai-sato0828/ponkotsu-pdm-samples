# Spring MVCでCSV出力のときだけエラー本文が読めない｜Acceptと400・406を比較する

JDK 17、Maven 3.9系、Spring Boot 3.5.16（Spring Framework 6.2.19）で構成した実習です。解凍後にこのREADMEとpom.xmlがあるディレクトリで `mvn test` を実行してください。`mvn -version` で使用中のJavaを確認できます。初回の依存ライブラリやMavenプラグインの取得にはネットワークが必要です。実習の処理はローカルで完結します。

## 5件の結果

Spring Framework 6.2.19のMockMvcをstandaloneSetupで組み立てます。成功はCSV、InvalidDayは@ResponseStatusで400、例外の説明はapplication/problem+jsonです。

- 2026-02-28でCSVだけ、またはCSVと問題詳細JSONを許可した2件は200です。day,countと2026-02-28,7の2行で、各行末はCRLFです。
- 存在しない2026-02-29でCSVだけを許可すると400、本文は空、問題詳細の処理は0回です。
- この日付で両形式を許可すると400、問題詳細の処理は1回でstatusとdetailを確認できます。
- 正常日に問題詳細JSONだけを許可すると406、担当メソッドは未選択です。

5件ともテストは成功します。400で本文なしの1件だけなら `mvn "-Dtest=ShipmentCsvTest#invalidDayCsvOnly" test` を使ってください。テスト内でハンドラーと応答を確認します。別のエラー処理、実サーバーによるエラーページ生成、実ファイルの保存、ストリーミング中の失敗、ブラウザ表示は検証していません。
