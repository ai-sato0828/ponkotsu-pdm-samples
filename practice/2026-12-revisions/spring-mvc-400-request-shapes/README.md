# 400 と正常応答を MockMvc で確かめる

[Springの400エラーの記事](https://syachiku-uz.info/spring-400-bad-request-causes/) のうち、必須の status を受けて画面を返す例です。データベースには接続しません。サービスは固定の注文を返します。

## 実行

JDK 17 と Maven 3.9 系で `mvn -v` を確認します。展開先の pom.xml がある場所で `mvn test` を実行します。初回は依存関係の取得に通信が必要です。成功時は `Tests run: 9, Failures: 0, Errors: 0, Skipped: 0` です。

## 何を確かめるか

- `src/main/java/example/OrderApplication.java` に3つの入口があります。記事で示す任意パラメータの例と同時に使いません。
- `src/test/java/example/OrderViewTest.java` の先頭4件が記事の例です。status なしは400、WAITING は200で画面名 orders/list、注文IDの abc は型変換で400、数量0は検証で400です。
- 5件目では画面名に加えて、HTMLの注文一覧に WAITING が出たことを確認します。画面名だけで表示内容までは保証できません。

## 送信値を変える4件

`mvn -Dtest=RequestShapeTest test` で、任意の条件、送信する項目名、日付の区切り、JSONの数量を比べます。`src/test/java/example/RequestShapeTest.java` にはテスト専用のControllerが4つあります。`standaloneSetup` に渡すのは毎回1つで、アプリ本体のGET /ordersとは独立しています。最初の5件は `mvn -Dtest=OrderViewTest test` で確認できます。

## 画面を返す場合と文字列を返す場合

記事冒頭の別の配布物 `01-validation-basics` は注文処理に RestController を使います。そこで同じパラメータを送ると応答本文は WAITING です。文字列応答に `view().name("orders/list")` を使うと画面がなく失敗します。こちらの画面版だけで、その違いを試すには、一覧の `@GetMapping("/orders")` の上に `@ResponseBody` を足し、戻り値を `return status;` に変えます。画面名と HTML の2件は失敗します。変更を元に戻して5件に復帰させます。
