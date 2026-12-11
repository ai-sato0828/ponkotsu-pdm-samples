# Java 25のIO.printlnが見つからないときの比較

どれも標準出力に「見積計算を始めます」を1行表示する小さな例です。コンパイラの版、対象リリース、ソースの書き方、実行時の版を一度に変えず、次の条件で違いを確かめます。

| ファイル | ソースの形 | 出力 |
| --- | --- | --- |
| `NamedIo.java` | クラス宣言と従来の `public static void main` | `IO.println` |
| `NamedSystem.java` | クラス宣言と従来の `public static void main` | `System.out.println` |
| `CompactIo.java` | クラス宣言を省くソース | `IO.println` |
| `CompactSystem.java` | クラス宣言を省くソース | `System.out.println` |

## 手元で実行する

Java 17と25のJDKを用意します。macOS・Linuxのシェルで、展開したフォルダー内からそれぞれのJDKホームの絶対パスを渡します。`bin` の1つ上を指定してください。空白があるパスも引用符で囲みます。スクリプトはビルドに一時ディレクトリを使い、システム共通のJDK設定やPATHは変更しません。

```sh
sh run-matrix.sh "/path/to/jdk-17" "/path/to/jdk-25"
```

## 確かめた結果

macOS arm64上で既存のOracle JDK 17.0.8と、同OS向けEclipse Temurin 25.0.5+8を実行しました。JDK 25は[公式リリース](https://github.com/adoptium/temurin25-binaries/releases/tag/jdk-25.0.5%2B8)の `OpenJDK25U-jdk_aarch64_mac_hotspot_25.0.5_8.tar.gz` を公式チェックサムと照合して一時フォルダで展開しました。SHA-256は `36dc14d797aaff6d89aab302cd053fdba6207dfdcf772052fa7b023a94b0e857` です。JDK 21実機とIDEは使用していません。Java 21向けの結果はJDK 25の `--release 21` で比較しています。

- JDK 25ではクラス宣言付きの `NamedIo.java` でも、明示的なimportなしで表示できます。Java 25の `IO` は `java.lang` にあります。
- JDK 17で `NamedIo.java` をコンパイルするか、JDK 25のコンパイラでも `--release 17` または `--release 21` を付けると、`cannot find symbol` として `IO` が見つからなくなります。日本語環境では「シンボルを見つけられません」と表示される場合があります。
- JDK 17のままなら、既存のクラス宣言付きの `NamedSystem.java` で同じ出力が得られます。JDK 17でクラス宣言のない `CompactSystem.java` を使うと、出力だけを `System.out.println` にしても構文エラーが残ります。
- JDK 25で `java CompactIo.java` を実行すると表示できます。JDK 25で `CompactSystem.java` を `--release 17` 付きでコンパイルすると、クラス宣言の省略が対象リリースで使えないというエラーになります。これは `IO` の有無とは別です。
- JDK 25の既定でコンパイルした `NamedIo.class` をJDK 17の `java` で起動すると、`UnsupportedClassVersionError` が出ます。コンパイル時に `IO` が見つからない問題とは分けて診断します。

[実行記録](execution.log)・[JDK 25のIO API](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/IO.html)・[JEP 512の説明](https://openjdk.org/jeps/512)・[JDK 25のjavac --release](https://docs.oracle.com/en/java/javase/25/docs/specs/man/javac.html#compiling-for-earlier-releases-of-the-platform)
