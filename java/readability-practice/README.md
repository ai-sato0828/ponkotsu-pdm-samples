# Javaで変数名と条件分岐を直す練習

架空の問い合わせ管理で、投稿者が自分の下書きの件名を変更できる条件を比べます。『リーダブルコード』の考え方を練習するためにブログ用に作成した独自の例です。

## 1. まず動かす

JDK 17を使用します。個別のZIPを展開したら、このREADMEのあるフォルダーで次を実行してください。リポジトリ全体を取得した場合は `java/readability-practice` に移動します。

```sh
java -version
java src/main/java/ReadabilityPractice.java
```

ソースファイルはUTF-8です。文字化けや読み込みエラーが出るときは `java -Dfile.encoding=UTF-8 src/main/java/ReadabilityPractice.java` を試してください。Mavenや外部ライブラリは不要です。付属の `pom.xml` はMavenプロジェクトとして読み込む場合に使えます。確認処理は `main` にあり、上のコマンドで実行します。

実行結果の例です。2行目は手元のJavaのバージョンです。

```text
PASS: 90 cases; before and after match specification.
Java: 17.0.8
```

## 2. どの条件を読みやすくしたか確かめる

[ReadabilityPractice.java](src/main/java/ReadabilityPractice.java) の `before` が変更前、`canEditDraftTitle` が変更後です。変更前の `!(k != Status.DRAFT)` を見て、変更後の `if (status != Status.DRAFT) { return false; }` と同じ状態で先へ進むか、下書きと受付済みの2例で追ってください。

件名は1〜100コードポイントで、`null`、空文字、`isBlank()` が真になるものは拒否します。下書きで投稿者と操作する人が同じときに限り、有効な件名への変更を許可します。件名9種類、状態5種類（4状態と `null`）、操作する人2種類の組み合わせが90通りです。件名の有効性は `TitleCase` の第3引数にあらかじめ書いてあります。二つのメソッドの答えをそれぞれ仕様から求めた期待値と比べます。

## 3. 境界を1か所だけ変えてみる

変更後のメソッドの `titleCodePointCount > 100` だけを `titleCodePointCount >= 100` にして保存し、同じコマンドでもう一度実行します。期待値は変えません。

```text
Exception in thread "main" java.lang.AssertionError: title=件 x 100, status=DRAFT, authorId=7, actorId=7, expected=true, before=true, after=false
```

「件」を100個並べた件名で、投稿者7が自分の下書きを編集する場面です。100文字ちょうどなら許可する仕様ですが、変更後だけが拒否しました。最初の不一致で実行が止まるので、その後のケースはまだ確認できていません。`> 100` に戻して実行し、90通りの成功を確かめてください。

この例で試すのは件名変更の可否を返す処理です。認証、データベースへの保存、同時更新、画面上での文字の見え方は対象外です。
