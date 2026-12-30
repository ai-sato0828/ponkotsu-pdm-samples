# Spring Data JPAのPageableで複数ソート｜昇順と降順を混ぜるときのsortの渡し方

期限を古い順、優先度を高い順、同じならID順に並べ、2件ずつ取得します。画面のキー deadline を dueDate に読み替える箇所が見どころです。

## 手元で試す

JDK 17、Maven 3.9系を用意してください。Spring Boot 3.5.16 の依存関係を使います。初回のみ、ライブラリの取得にインターネット接続が必要です。ZIPを展開したら、このREADMEと `pom.xml` があるフォルダで実行します。

```sh
mvn test
```

5件を実行します。初回は `[12,13]`、2ページ目は `[11,14]`、指定なしなら先頭は `[11,12]`。残り2件は未知のキーをSQL発行前に拒否することを調べます。

検証結果は `target/surefire-reports` にも出力されます。失敗を再現するケースでは、失敗の種類や応答が想定どおりならテストが通ります。

## 読むファイル

- `src/main/java/info/syachiku/samples/WorkItem.java`
- `src/main/java/info/syachiku/samples/Tasks.java`
- `src/main/java/info/syachiku/samples/TaskController.java`
- `src/test/java/info/syachiku/samples/TaskSortTest.java`

## 対象範囲

組み込みH2とMockMvcを使用します。実DBや他のセッションからの同時更新は扱いません。HTTP 400はこのControllerで決めた規則です。

対応記事　Spring Data JPAのPageableで複数ソート｜昇順と降順を混ぜるときのsortの渡し方（ポンコツPdMの開発メモ）。公開後のパスは `/spring-data-pageable-sort-multiple-directions/` です。
