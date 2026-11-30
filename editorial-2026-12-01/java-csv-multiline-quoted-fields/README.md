# JavaでCSVの備考に改行があると件数がずれる｜Commons CSVで読む

JDK 17で実行します。依存は Maven Central の公開ライブラリで、バージョンは `pom.xml` に固定しています。

```sh
mvn dependency:resolve # ローカルに依存がない場合のみ
bash verify.sh
```

`MultilineCsvSample.java` に再現・修正・6項目の検証を含みます。入力は架空データです。
