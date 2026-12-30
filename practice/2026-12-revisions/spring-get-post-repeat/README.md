# 社員管理で画面、API、HTTPメソッドの役割を分ける

JDK 17とMaven 3.9系で `mvn test` を実行します。Spring Boot 3.5.16。MockMvcはSpring MVCとThymeleafを通し、外部DB・サーバーポートは使いません。社員データはメモリに置きます。

| 記事 | テスト | 確認内容 |
|---|---|---|
| 1783 | ReturnValueTest | 同じ社員の画面とJSON、RestControllerのString本文、MapのModelとJSON、API登録の201・Location・新規ID |
| 1732 | HttpMethodTest | GETの状態不変、POSTで一件登録、詳細GETで追加登録なし、無効POSTのフォーム復帰、GET削除405、POST削除とAPI DELETE |

HTMLの入力項目は氏名1項目の最小例です。永続DB、認証・認可、CSRF、POST再送の重複防止は別の要件です。

## 200の理由と再送の違いを調べる

`mvn -Dtest=SubmitTwiceTest test` で3件を実行します。各テストは社員10が1人だけいる状態から始まります。

1. 一覧のGETと空白の氏名を送ったPOSTはどちらも200です。画面名と入力エラーの有無を確かめます。
2. 正常なPOSTが返す302のあと、詳細を2回GETしても社員数は2人です。もう一度同じ名前をPOSTすると3人になります。重複を禁止していない例です。
3. 社員10をDELETEすると204で0人になります。もう一度送ると404で、人数は0人のままです。

`mvn test` はこの3件に `HttpMethodTest` の5件、`ReturnValueTest` の4件を加えた12件です。外部へのHTTP通信や実データベースを使いません。
