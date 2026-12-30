# Spring AOPの@Afterと@AfterReturningの違い｜例外が出ても成功ログが残る理由

JDK 17、Maven 3.9系、Spring Boot 3.5.16（Spring Framework 6.2.19）で構成した実習です。解凍後にこのREADMEとpom.xmlがあるディレクトリで `mvn test` を実行してください。`mvn -version` で使用中のJavaを確認できます。初回の依存ライブラリやMavenプラグインの取得にはネットワークが必要です。実習の処理はローカルで完結します。

## 実習の読み方

QuoteService.quoteを別のBeanから同期的に呼び、QuoteLogが記録する値をQuoteLogTestで比較します。実行対象はSpring AOPです。@EnableAspectJAutoProxyを明示し、Spring Bootの依存管理でaspectjweaverを追加しています。外部の価格サービス、ファイル出力、通知、DBは使いません。

- NORMALは当日価格1,250円、修正後はENDとCURRENT_PRICEです。
- STOPはIllegalStateExceptionを呼び出し元で確認します。修正後はENDとFAILED:IllegalStateExceptionです。
- USE_PREVIOUSは前回価格1,200円、修正後はENDとPREVIOUS_PRICEです。

修正前のリストに3通りともSUCCESSが残る行は意図した不具合です。各テストで新しいコンテキストを作るため、前の呼び出しの記録は残りません。3件の合格を確認してください。例外経路だけなら `mvn "-Dtest=QuoteLogTest#exceptionReachesCaller" test` を使えます。

記録順、並行処理、DBのコミット、非同期メソッドの完了は対象外です。リストは比較用でありアプリのログ保存先には使わないでください。
