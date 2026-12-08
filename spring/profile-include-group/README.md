# Spring Bootで `spring.profiles.include` と `group` を比べる

Java 17・Maven 3.9系・Spring Boot 3.5.16を使います。プロジェクトのルートで `mvn test` を実行すると8件を確認できます。依存関係を取得済みなら、`mvn -o -B -ntp test` でも実行できます。テストはポートを開かず、DBや監視サービスにも接続しません。

- [起動用の設定クラス](src/main/java/info/syachiku/profiles/ProfileIncludeApplication.java) は `@Profile("metrics")` の `metricsMarker` Beanを1つ登録します。このBeanはプロファイルを観察するための目印で、外部監視の処理はありません。
- [テストコード](src/test/java/info/syachiku/profiles/ProfileIncludeGroupTest.java) は条件ごとに `SpringApplication` を起動します。失敗時は例外の型、指摘されたプロパティ、起点ファイルを、成功時は有効なプロファイルの順序とBeanの有無を照合します。
- `spring.config.location` は試験ケースを分離するため、テスト内で各フォルダーに対してだけ指定しています。通常のアプリへの設定ではありません。

## 実測結果

| 条件 | 起動プロファイル | 例外または有効な順序 | `metricsMarker` |
| --- | --- | --- | --- |
| [application-prod.ymlにinclude](src/test/resources/cases/invalid-profile-file/application-prod.yml) | prod | `InvalidConfigDataPropertyException` | 起動失敗 |
| 同じファイル構成 | dev | `[dev]` | なし |
| [application.ymlのprod限定ドキュメントにinclude](src/test/resources/cases/invalid-on-profile/application.yml) | prod | `InactiveConfigDataAccessException` | 起動失敗 |
| 同じファイル構成 | dev | `InactiveConfigDataAccessException` | 起動失敗 |
| [共通のapplication.ymlにgroup.prod](src/test/resources/cases/profile-group/application.yml) | prod | `[prod, metrics]` | あり |
| 同じファイル構成 | dev | `[dev]` | なし |
| [共通のapplication.ymlにinclude](src/test/resources/cases/common-include/application.yml) | prod | `[metrics, prod]` | あり |
| 同じファイル構成 | dev | `[metrics, dev]` | あり |

2種類の失敗が指すキーはどちらも `spring.profiles.include[0]` です。YAMLのリストの先頭要素を指します。Boot 3.5.16のこの配置では、`application-prod.yml` は `dev` で読み込まれません。一方、共通ファイル内で `on-profile: prod` の文書にincludeを置いた例では、`dev` に切り替えても起動しません。この文書内にincludeがあることが原因です。

## 直す場所

`prod` のときだけ `metrics` も有効化したいなら、プロファイル限定のファイルや文書からincludeを削り、条件の付かない共通の `application.yml` に次を置きます。プロファイルごとの通常の設定は、対応するファイルや文書に残せます。

```yaml
spring:
  profiles:
    group:
      prod:
        - metrics
```

共通ファイルに単にincludeを移すと起動しますが、`dev` でも `metrics` が有効になります。全環境に加えたい設定か、選んだプロファイルにだけ加えたい設定かで使い分けます。

[Spring Boot公式のプロファイル設定](https://docs.spring.io/spring-boot/3.5/reference/features/profiles.html)
