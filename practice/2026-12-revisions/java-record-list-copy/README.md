# Javaのrecordに渡したリストは、あとから変わる？

[対応する解説](https://syachiku-uz.info/java-record-vs-class-dto/)

画面に表示するタスクには「要確認」だけを付けたはずです。元のリストに「至急」を追加すると、作成済みの応答にも増えるでしょうか。同じ入力を使って、変更前と修正後を別々に実行します。

## 最初に試すこと

1. JDK 21とMaven 3.9系を用意します。`mvn -v` のJavaが21か確かめます。初回は依存ファイルのダウンロードが必要です。
2. 展開先で `before` と `after` が並ぶフォルダーを開きます。二つのフォルダーの中身を混ぜると、同名の `TaskView` が重なります。
3. その場所で次の3行を上から実行します。外部DBやAPIは使いません。

```sh
mvn test
java -cp before/target/classes RecordListExample
java -cp after/target/classes RecordListExample
```

変更前2件、修正後7件が成功し、最後に `BUILD SUCCESS` が表示されます。下の2行はそれぞれのプログラムの出力です。

```text
[要確認, 至急]
[要確認]
```

## どこを比べるか

- [変更前の実行例](before/src/main/java/RecordListExample.java) は受け取ったリストをそのまま持ちます。呼び出し側からも、`view.labels()` を受け取る側からも同じリストを変更できます。
- [修正後の実行例](after/src/main/java/RecordListExample.java) は呼び出し順が同じです。`TaskView` の定義を [TaskView.java](after/src/main/java/TaskView.java) へ移し、作成時に `List.copyOf` を呼びます。変更前の出力を示したコメントも修正しています。
- [TaskResponse.java](after/src/main/java/TaskResponse.java) は数値と文字列と真偽値で構成した別の例です。アクセサと値の比較を検査します。

## 変更が必要なとき

[変更前のテスト](before/src/test/java/SharedListTest.java) は意図しない共有が起きることを再現するため、共有が起きると成功します。[修正後のテスト](after/src/test/java/CopiedListTest.java) では元のリストへの追加、取得したリストへの追加、空リスト、リスト自体がnull、要素がnull、変更できる要素、応答の値の比較を分けています。

`TaskView` が受け取るのは `String` です。要素自体が変更できる場合を調べるテストだけは、別の型 `Batch` に `StringBuilder` を持たせています。リストの中のオブジェクトまで自動で複製されるわけではありません。

## 自分で確かめる

実習のコピーで、修正後の `labels = List.copyOf(labels);` の1行だけを外して `mvn test` を実行します。作成後の追加・取得したリストへの追加・二つのnull入力を扱う4件が失敗するはずです。1行を戻してもう一度9件が通ることを確認します。

## 検証記録

2026年12月30日、macOSのEclipse Temurin 21.0.13.1とMaven 3.9.5で確認しました。出力は変更前が `[要確認, 至急]`、修正後が `[要確認]` でした。9件が成功し、修正の1行を除くと4件が失敗、戻すと9件が成功しました。依存ファイルは取得済みのものを使いました。

この実習の範囲はJavaのオブジェクトとリストの共有です。Jacksonによる変換、画面フォームの入力検証、JPAによる保存は検査していません。
