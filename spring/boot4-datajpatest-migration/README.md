# Spring Boot 4で `@DataJpaTest` を移行する

同じ注文Repositoryのテストを Spring Boot 3.5.16 と 4.0.10 で実行し、移行時に直す import と Maven 依存関係を切り分けます。使うデータベースはテスト内のインメモリH2だけです。外部DBも接続設定も不要です。

## 実行する

JDK 17、Maven 3.6.3以上、4パターンを通して実行する場合は Bash と基本コマンドが必要です。展開したサンプルのルートに移動してください。`boot3/` と `boot4/` は `shared/` の本体を使います。移動するときは3つのディレクトリを一緒に扱います。

```sh
java -version
mvn -version
mvn -B -f boot3/pom.xml test
mvn -B -f boot4/pom.xml test
```

各実行で `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` を確認します。初回はMavenが公開依存をダウンロードします。

成功2件と想定したコンパイル失敗2件を一度に確認するには、サンプルのルートで次を実行します。

```sh
bash verify.sh
```

スクリプトはソースを一時ディレクトリへコピーし、そこで失敗例を作ります。元のソースは変えません。`MVN=/path/to/mvn` でMavenの実行ファイルを指定できます。例えば `bash verify.sh -Dmaven.repo.local=/path/to/isolated-maven-cache` のようにMaven引数も渡せます。ケース別の詳細ログを残す場合は `LOG_DIR=./my-logs bash verify.sh` を使います。

## 何を切り分けるか

すべてのケースで本体の `spring-boot-starter-data-jpa` と `test` スコープの `com.h2database:h2` は残します。専用テストstarterも `test` スコープです。

| Spring Boot | テストの import | POMに書くテストstarter | 結果 |
| --- | --- | --- | --- |
| 3.5.16 | `org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest` | `spring-boot-starter-test` | テスト2件成功 |
| 4.0.10 | 3.5.16の古い import | `spring-boot-starter-data-jpa-test` | 旧パッケージが見つからず `test-compile` 失敗 |
| 4.0.10 | `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest` | `spring-boot-starter-test` のみ | 新パッケージが見つからず `test-compile` 失敗 |
| 4.0.10 | 4.0.10の新しい import | `spring-boot-starter-data-jpa-test` | テスト2件成功 |

4.0.10では専用starterから `spring-boot-data-jpa-test` と共通の `spring-boot-starter-test` が推移依存で入ります。この例では汎用starterを別に宣言する必要はありません。スクリプトは、失敗例が実際に `testCompile` で止まり、該当パッケージと `DataJpaTest` が未解決になった場合だけ想定通りと判定します。

## テストが見るもの

- `readsOrderBackFromEmbeddedDatabaseAfterClearingPersistenceContext` は接続先が `jdbc:h2:mem:` であることを確認し、注文番号 `A101`、数量 `3` を保存します。`flush()` で保留中の変更を同期し、`clear()` で管理中のインスタンスを外してから、採番されたIDで読み直します。別インスタンスに注文番号と数量が復元されていることを確認します。測っているのは同じテストトランザクション内の保存と読み取りです。`flush()` はコミットではありません。
- `doesNotLoadRegularServiceInJpaSlice` は、通常の `@Service` として定義した `OrderSummaryService` がこのテストのコンテキストに含まれていないことを確認します。この例ではServiceを `@Import` していません。

この結果はH2でのJPAスライスの動作確認です。本番DBとH2で同じSQLが動くことや、アプリ全体の結合動作までは確認しません。

## 検証記録

集約結果は `verification.log`、ケースごとのログは `evidence/` に置いています。JDK 17.0.8、Maven 3.9.5で実行しました。記録のユーザー名とローカル一時パスは伏せています。`SHA256SUMS` にはソース、実行手順、検証スクリプト、ログのハッシュを記録しています。

```sh
shasum -a 256 -c SHA256SUMS
```
