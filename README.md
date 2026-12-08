# ポンコツPdMの開発メモ — サンプルコード

[ポンコツPdMの開発メモ](https://syachiku-uz.info/)の記事で紹介した実装やテストを、自分の環境で確かめるためのサンプル集です。Java・Springの改修を任された新人・若手エンジニアを中心に、原因の切り分け、修正、テスト結果の説明を練習できます。

サンプルはそれぞれ独立したMavenプロジェクトです。必要なフォルダーに移動して実行してください。すべてを組み合わせた一つのアプリケーションではありません。

## サンプルを選ぶ

| やりたいこと | サンプル | 対応記事 |
| --- | --- | --- |
| 入力制約、検証グループ、エラーメッセージ、400応答を確認する | [入力検証の基本](spring/form-validation/01-validation-basics/) | [@Validと@Validated](https://syachiku-uz.info/spring-valid-validated-difference/)・[メッセージが表示されない](https://syachiku-uz.info/spring-validation-message-not-displayed/)・[400の原因](https://syachiku-uz.info/spring-400-bad-request-causes/) |
| FormからServiceへ渡す値と、業務上のチェックを分ける | [ControllerとServiceの分担](spring/form-validation/02-controller-service/) | [FormとDTO](https://syachiku-uz.info/spring-form-dto-difference/)・[ControllerとService](https://syachiku-uz.info/spring-validation-controller-service/) |
| 入力エラー後も値・選択肢・メッセージを表示する | [Thymeleafの再表示](spring/form-validation/03-thymeleaf-redisplay/) | [入力エラー後に値が消える](https://syachiku-uz.info/spring-thymeleaf-form-value-lost/) |
| MockMvcでPOSTしたときのCSRF・認証・入力エラーを切り分ける | [MockMvcとSecurity](spring/form-validation/04-mockmvc-security/) | [MockMvcのPOSTが403・400になる](https://syachiku-uz.info/spring-mockmvc-post-403-400/) |
| Serviceの単体テスト、mock / spy、when / doReturnを試す | [JUnit・Mockito](testing/mockito-order-lab/) | [ServiceをJUnit・Mockitoでテストする](https://syachiku-uz.info/spring-service-junit-mockito/) |
| Spring Boot 3.5で注文受付・保存・在庫更新を試す | [注文登録APIの固定版](https://github.com/ai-sato0828/ponkotsu-pdm-samples/tree/0662e4638861f5c2b3b350c9021c734705265398/editorial-2026-12-08/spring-book-sample-javaagent/spring/book-selection-check) | [注文APIの入力・応答と実行手順](https://syachiku-uz.info/spring-boot-books-practical/#sample-code-selection) |

フォーム改修の読む順は[Spring Bootのフォーム入力・バリデーション実践ガイド](https://syachiku-uz.info/spring-form-validation-guide/)を参照してください。

## 症状から選ぶJava・Springの実例

| 実例 | 解説記事 | 固定版サンプル |
| --- | --- | --- |
| 環境変数を空にすると既定値が入らない | [空文字と未設定を見分ける](https://syachiku-uz.info/spring-boot-empty-env-default-value/) | [固定版を開く](https://github.com/ai-sato0828/ponkotsu-pdm-samples/tree/ebf0c16165312674bc09d65bee4f809f970f2220/editorial-2026-12-01/spring-boot-empty-env-default-value) |
| 外部設定を足すとjar同梱の値が消える | [`location` と `additional-location` を7条件で比較する](https://syachiku-uz.info/spring-external-config-properties/) | [固定版を開く](https://github.com/ai-sato0828/ponkotsu-pdm-samples/tree/c96e85b097ea201f2b76e5f000f18d99610a3182/spring/maintenance-diagnostics) |
| `groupingBy` で分類キーが `null` だと止まる | [未設定の行を残して集計する](https://syachiku-uz.info/java-collectors-groupingby-null-key-npe/) | [固定版を開く](https://github.com/ai-sato0828/ponkotsu-pdm-samples/tree/7ecae1ec38756b8f74fb48d0baf5ca2860d35a68/java/groupingby-null-key) |
| `NaN` や `-0.0` が入ると配列の比較結果が変わる | [要素の比較・Arrays.equals・JUnitを比べる](https://syachiku-uz.info/java-array-equals-arrays-equals/#double-array-nan-signed-zero) | [固定版を開く](https://github.com/ai-sato0828/ponkotsu-pdm-samples/tree/f4cdd98fed304672471ab80f59ac4bc9eb845492/editorial-2026-12-08/arrays-floating-equality/sample) |
| Spring Boot 4で `@WebMvcTest` が見つからない | [importとテストの依存関係を直す](https://syachiku-uz.info/spring-boot-4-webmvctest-import-starter/) | [固定版を開く](https://github.com/ai-sato0828/ponkotsu-pdm-samples/tree/ebf0c16165312674bc09d65bee4f809f970f2220/editorial-2026-12-01/spring-boot-4-webmvctest-import-starter) |
| CSVの備考欄に改行があると件数がずれる | [引用符内の改行を含むCSVを読む](https://syachiku-uz.info/java-csv-multiline-quoted-fields/) | [固定版を開く](https://github.com/ai-sato0828/ponkotsu-pdm-samples/tree/ebf0c16165312674bc09d65bee4f809f970f2220/editorial-2026-12-01/java-csv-multiline-quoted-fields) |
| UTF-8 CSVで先頭のヘッダーだけ見つからない | [先頭バイトを調べてBOMを除く](https://syachiku-uz.info/java-csv-utf8-bom-header/) | [固定版を開く](https://github.com/ai-sato0828/ponkotsu-pdm-samples/tree/ebf0c16165312674bc09d65bee4f809f970f2220/editorial-2026-12-01/java-csv-utf8-bom-header) |
| PATCHで送らなかった項目まで消える | [未送信・null・空文字を見分ける](https://syachiku-uz.info/spring-boot-patch-missing-null-empty/) | [固定版を開く](https://github.com/ai-sato0828/ponkotsu-pdm-samples/tree/ebf0c16165312674bc09d65bee4f809f970f2220/editorial-2026-12-01/spring-boot-patch-missing-null-empty) |
| MockMvcの `jsonPath` で `null` と項目なしを見分けられない | [項目の有無と値を別々に検証する](https://syachiku-uz.info/mockmvc-jsonpath-null-vs-missing/) | [固定版を開く](https://github.com/ai-sato0828/ponkotsu-pdm-samples/tree/f5ee75957f6c996d8582adf9190e8326e6418512/editorial-2026-12-01/mockmvc-jsonpath-null-vs-missing) |
| 同じ `id` に空欄が混じり、HTTP 200でも `List` に `null` が残る | [空欄だけの場合と値が混じる場合を比べる](https://syachiku-uz.info/spring-requestparam-list-multiple-values/#requestparam-list-empty-elements) | [固定版を開く](https://github.com/ai-sato0828/ponkotsu-pdm-samples/tree/ebf0c16165312674bc09d65bee4f809f970f2220/editorial-2026-12-01/spring-requestparam-list-multiple-values) |

実行手順は各固定版のREADMEにあります。`groupingBy` の実例はJDK 17だけで実行できます。

## 最初の実行

JDK 17とMaven 3.9系を用意してください。初回は依存ライブラリを取得するため、インターネット接続が必要です。外部DBやAPIキーは不要です。

```sh
git clone https://github.com/Growth-Security/ponkotsu-pdm-samples.git
cd ponkotsu-pdm-samples/spring/form-validation/01-validation-basics
mvn test
```

結果は各サンプルの `target/surefire-reports/` に出力されます。依存関係を取得済みなら `mvn -o test` でオフライン実行できます。ほかのサンプルも、そのサンプルの `pom.xml` があるフォルダーで `mvn test` を実行します。

失敗例は「期待どおりエラーや例外になること」をテストしています。そのため、正常例と失敗例の両方を確認していても、テスト全体の結果は成功になります。

## 記事と検証版

記事で確認した依存バージョン、テスト数、検証範囲は[検証記録](docs/VERIFICATION.md)にまとめています。記事を追試するときは、同記録が示す固定版とサンプルのREADMEを確認してください。既存のコードを大きく書き換える場合は、記事の説明と合わなくなる点を記録します。

最新の実務環境に合わせた完全なアプリケーションではありません。特にDBへの永続化、実ブラウザー、実際のログインやパスワード照合、同時実行や負荷は、別途検証が必要です。

## サンプルの追加・問題の報告

追加時の構成や変更時の確認事項は[サンプルの管理方針](CONTRIBUTING.md)に記載しています。誤りを見つけた場合は、対応記事、サンプル名、環境、再現手順を添えてIssueでお知らせください。会社名・個人名・認証情報・社内資料・業務コードは投稿しないでください。

## 利用について

このリポジトリの独自作成のサンプルコード、テンプレート、説明文は[MITライセンス](LICENSE)で公開しています。著作権表示とライセンス文を保持する条件で、学習・社内練習に加え、改変・再配布・商用利用も可能です。詳しい条件と無保証の定めは `LICENSE` を確認してください。

依存ライブラリのバイナリは同梱していません。依存ライブラリには、それぞれのライセンスが適用されます。
