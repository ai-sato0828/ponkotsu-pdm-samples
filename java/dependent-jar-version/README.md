# 古いJVMで、一部の機能だけ依存JARのバージョン違いで落ちる例

注文レポートの架空データだけを使います。通常ルートは件数を表示し、`--export` だけが別のJARにある `example.export.CsvExporter` を呼びます。ネットワーク、データベース、外部ライブラリには接続しません。出力は標準出力です。

## 一括確認

JDK 17とJDK 13が入っているmacOSでは、このディレクトリで次を実行します。

```sh
bash run-check.sh
```

場所を明示するには、新しいJDKのホーム、古いJDKのホームの順に指定します。両方とも `bin/java` と `bin/javac` があるJDKのホームです。

```sh
JDK17=$(/usr/libexec/java_home -F -v 17)
JDK13=$(/usr/libexec/java_home -F -v 13)
bash run-check.sh "$JDK17" "$JDK13"
```

スクリプトは2つのJDKのバージョンから、`--release` の対象と期待するclassファイルのmajorを求めます。Java 13〜25の範囲で、新しい方のコンパイラが古い方を `--release` として指定できる組み合わせが対象です。ビルド成果物は一時ディレクトリに置き、終了時に削除します。実測は JDK 17.0.8 → 13.0.2 です。JDK 21 → 17 を明示して試す場合は、新しいJDK 21と古いJDK 17を渡しますが、この組み合わせは未実測です。

## コマンドを1段ずつ試す（実測したJDK 17と13）

一括スクリプトの出力とは別にJARを残して調べるには、以下を実行します。各実行例はmacOS／Unix形式のクラスパス区切り `:` を使います。

```sh
JDK17=$(/usr/libexec/java_home -F -v 17)
JDK13=$(/usr/libexec/java_home -F -v 13)
WORK=$(mktemp -d)
echo "$WORK"
mkdir -p "$WORK/app" "$WORK/export-new" "$WORK/export-compatible"

"$JDK17/bin/javac" --release 17 -d "$WORK/export-new" src/export/example/export/CsvExporter.java
"$JDK17/bin/jar" --create --file "$WORK/export-new.jar" -C "$WORK/export-new" .
"$JDK17/bin/javac" --release 13 -classpath "$WORK/export-new.jar" -d "$WORK/app" src/app/example/report/OrdersReportApp.java
```

本体はJava 13向けでも、依存JARのクラスのmajorは61のままです。本体のコンパイル時に依存のJARを書き直す処理をしていないからです。実際に使うJARを指定してクラスごとに調べます。

```sh
"$JDK17/bin/jar" --list --file "$WORK/export-new.jar"
"$JDK17/bin/javap" -verbose -classpath "$WORK/app" example.report.OrdersReportApp | grep 'major version'
"$JDK17/bin/javap" -verbose -classpath "$WORK/export-new.jar" example.export.CsvExporter | grep 'major version'
```

本体は57、依存の `CsvExporter` は61です。JARのファイル名だけを見てもclassファイルのバージョンは分かりません。

```sh
"$JDK13/bin/java" -classpath "$WORK/app:$WORK/export-new.jar" example.report.OrdersReportApp
"$JDK13/bin/java" -classpath "$WORK/app:$WORK/export-new.jar" example.report.OrdersReportApp --export
"$JDK17/bin/java" -classpath "$WORK/app:$WORK/export-new.jar" example.report.OrdersReportApp --export
```

1つ目は `orders=3`。この環境では通常ルートで依存クラスを使用しないため成功します。2つ目だけ `UnsupportedClassVersionError` になり、依存の61.0をJVMが読めず、最大57.0と表示されます。3つ目は新しいJVMで、CSVのヘッダーと注文ID3件を表示します。

JVMを維持する場合は、依存JARも互換のターゲットへ揃えます。このサンプルの依存ソースはJava 13で利用可能なAPIだけなので、17のコンパイラで `--release 13` を指定し、依存だけを再ビルドできます。

```sh
"$JDK17/bin/javac" --release 13 -d "$WORK/export-compatible" src/export/example/export/CsvExporter.java
"$JDK17/bin/jar" --create --file "$WORK/export-compatible.jar" -C "$WORK/export-compatible" .
"$JDK17/bin/javap" -verbose -classpath "$WORK/export-compatible.jar" example.export.CsvExporter | grep 'major version'
"$JDK13/bin/java" -classpath "$WORK/app:$WORK/export-compatible.jar" example.report.OrdersReportApp --export
```

依存も57になり、古いJVMのままでCSV出力が通ります。サードパーティーのJARでは、互換版を選ぶか、可能であれば依存プロジェクト自体のソースやAPIを確認したうえで再ビルドします。本体だけの `--release` やファイル名の変更では直りません。

比較として、旧コンパイラが新しいターゲットを拒む場合と、依存JARがクラスパスにない場合も確認できます。

```sh
"$JDK13/bin/javac" -J-Duser.language=en --release 17 -d "$WORK/export-compatible" src/export/example/export/CsvExporter.java
"$JDK13/bin/java" -classpath "$WORK/app" example.report.OrdersReportApp --export
```

前者はコンパイル時の `error: release version 17 not supported` で、後者は実行時の `NoClassDefFoundError`（原因 `ClassNotFoundException`）です。classファイルが存在しているのにmajorが読めない場合とは、原因と対処が異なります。手動で作った一時ディレクトリは確認後に削除してください。以上の実行結果は `verification.log` にあります。
