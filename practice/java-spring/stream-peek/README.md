# Stream の終端操作と peek

[JavaのStream.peekが実行されない理由｜終端操作と遅延評価](https://syachiku-uz.info/java-stream-peek-not-executed/) のテストを手元で動かすための練習です。記事冒頭の javac 用の実験とは別の練習です。

## 動かす

1. JDK 17 と Maven 3.9 系を用意し、`mvn -v` で使用中の Java を確かめます。初回は依存ライブラリの取得にネット接続が必要です。
2. ZIP を展開し、`stream-peek/pom.xml` のあるフォルダーで `mvn test` を実行します。
3. `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` と `BUILD SUCCESS` を確認します。

## テストの見方

`src/test/java/StreamPeekTest.java` を開きます。本文の2件です。1件目は終端操作なしで0回。2件目は JDK 17 のこの逐次ストリームで B まで観測して2回です。回数は全実装で通用する約束ではありません。業務の検査は必要な結果を対象にしてください。

## 1か所変えて失敗を確かめる

2件目の peek を filter の直後へ移します。戻り値は B のままですが、カウンターは1です。どの検査だけ失敗したか確認して元の位置へ戻してください。修正後はもう一度 `mvn test` で全件成功することを確認します。
