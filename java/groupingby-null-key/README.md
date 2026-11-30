# Java 17で、部門が未設定の行を落とさずに集計する

CSVを読み込んだ後の6行を、`ImportedRow` のリストとして用意します。部門コードが空欄だった2行は `null` とします。実データで使われている文字列の部門コード `UNASSIGNED` も1行含めています。

Java 17のJDKを使い、展開したフォルダーで実行します。外部ライブラリやデータベースは不要です。

```sh
mkdir -p out
javac -encoding UTF-8 --release 17 -d out src/GroupingByNullSample.java src/GroupingByNullSampleTest.java
java -cp out GroupingByNullSample
java -cp out GroupingByNullSampleTest
```

実行結果

```text
入力: 6件
groupingBy: java.lang.NullPointerException: element cannot be mapped to a null key
HashMap::new: java.lang.NullPointerException: element cannot be mapped to a null key
filter後の合計: 4件
固定文字列へ置換: UNASSIGNED=3
SALES=2
ENG=1
UNASSIGNED=1
未設定=2
Optionalで集計後の合計: 6件
6件の検証が通りました。
```

`GroupingByNullSampleTest` は、2パターンの例外、行の除外、固定文字列の衝突、部門別の正しい件数、合計件数の6項目を確認します。
