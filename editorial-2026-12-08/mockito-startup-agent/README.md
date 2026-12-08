# Mockitoのテストを、起動時にエージェントを指定して実行する

注文の小計に送料を足す小さなJavaプロジェクトです。Spring Boot 3.5.16の親POMで依存版をそろえていますが、Springの起動、DB、外部APIは不要です。JDK 17のHotSpot系とMaven 3.9系を使います。初回はMavenの依存を取得します。取得済みなら各コマンドに `-o` を付けられます。

| 実行するテスト | 入力 | 期待する値 |
| --- | --- | --- |
| 本物の送料ルールを使う | 小計2,000円、送料600円 | 2,600円 |
| 送料ルールをモックに置き換える | 小計2,000円、モックが返す送料450円 | 2,450円 |

通常は `mvn test` で2件成功します。テストJVMに Mockito 5.17.0 を起動時に読み込ませます。`maven-dependency-plugin:properties` が、解決済みの `mockito-core` のJARのパスを設定します。`maven-surefire-plugin` はそのパスをテストを実行する別のJVMの `-javaagent` へ渡します。

```sh
mvn test
```

不具合の再現では、起動時の `-javaagent` を外し、同じテストJVMで実行中のエージェント読み込みを禁止します。変更対象はこのプロジェクトをそのコマンドで起動したテストJVMだけです。Java本体やOSの設定は変わりません。本物の実装を使うテストは成功しますが、最初に `mock(...)` を呼ぶテストは実行エラーになり、その後にある `assertEquals` に届きません。コマンドは意図どおり非ゼロで終了します。

```sh
mvn -Prepro-without-agent test
```

最後に、実行中のエージェント読み込みは禁止したまま、起動時だけ Mockito を指定する通常の設定に戻します。同じテストが2件とも成功することを確かめます。

```sh
mvn test -Dtest.jvm.checkFlags=-XX:-EnableDynamicAgentLoading
```

3条件を順に照合するなら `sh verify.sh`、依存を取得済みなら `sh verify.sh -o` を実行します。テストJVMの起動オプションの有無を真偽値だけ表示する行と、テスト件数・エラーを照合します。完全なログは `target/mockmaker-proof/` に保存されます。

`repro-without-agent` はこの再現用です。通常のアプリ起動やCI設定に追加しません。通常実行でも `MockMaker` のエラーが出る場合は `Caused by` をたどり、自己アタッチの失敗か、依存の欠落・互換性問題かを先に分けます。前者を再現するサンプルであり、後者まで解決するものではありません。

[Mockito 5.17.0の実装と起動時指定の説明](https://github.com/mockito/mockito/blob/v5.17.0/mockito-core/src/main/java/org/mockito/Mockito.java#L2483-L2646)
