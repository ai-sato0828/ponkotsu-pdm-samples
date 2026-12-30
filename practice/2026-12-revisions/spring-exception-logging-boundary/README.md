# ログに残す例外と利用者へ返す応答を分ける

[対応記事](https://syachiku-uz.info/java-slf4j-stacktrace-not-output/)

JDK 17とMaven 3.9系を使用します。ZIPを展開し、`pom.xml` があるフォルダーで `mvn test` を実行します。初回は依存ライブラリの取得に通信が必要です。配布時の期待結果は4件成功です。業務のDBや外部サービスは使いません。

記事中の「どの層で記録するか」の練習です。`src/main/java/SaveExamples.java` は同じ失敗を3通りで扱います。`src/main/java/ApiExceptionHandler.java` が共通ハンドラーです。SpringのMockMvcとLogbackのListAppenderを使い、実DB・実HTTP通信は使いません。

1. メッセージだけを渡すと、記録の中にThrowableはありません。
2. 例外を渡すと、原因のSQLExceptionまで残ります。
3. 共通ハンドラーだけで記録するとERRORは1件で、応答は500と `{"code":"SYSTEM_ERROR"}` になります。
4. 下位でも記録してから同じ失敗を再送出するとERRORは2件になります。

この追加実験はSpring Boot 3.5.16の依存管理を使います。記事冒頭のSLF4J Simple 1.7.30の比較7件と、出力書式だけを比べるLogbackの4件は別のZIPです。
