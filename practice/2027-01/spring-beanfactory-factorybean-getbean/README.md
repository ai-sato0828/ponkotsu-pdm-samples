# SpringのBeanFactoryとFactoryBeanの違い｜getBeanで名前に&を付けると何が返る？

JDK 17、Maven 3.9系、Spring Boot 3.5.16（Spring Framework 6.2.19）で構成した実習です。解凍後にこのREADMEとpom.xmlがあるディレクトリで `mvn test` を実行してください。`mvn -version` で使用中のJavaを確認できます。初回の依存ライブラリやMavenプラグインの取得にはネットワークが必要です。実習の処理はローカルで完結します。

## 操作と期待値

FactoryLookupTestの5件で照合します。正常系の印刷は文字列を返すだけで、プリンターや外部サービスは使いません。

- labelPrinterならLabelPrinterを取得し、出荷番号42でEAST-42です。
- &labelPrinterならLabelFactoryを取得し、getObjectが同じ生成器の参照を返します。
- labelPrinterにLabelFactory.classを要求する誤った例はBeanNotOfRequiredTypeExceptionです。
- &dispatchと書いた誤った例はBeanIsNotAFactoryExceptionです。
- DispatchにLabelPrinterが注入され、42番、43番のラベルを生成できます。

本体取得だけを試すには `mvn "-Dtest=FactoryLookupTest#ampersandReturnsFactory" test` を実行します。意図した例外はテストが受け止めるため、全件成功が期待値です。生成器を共有する単一コンテナの実習です。複数候補やプロトタイプの構成は扱いません。
