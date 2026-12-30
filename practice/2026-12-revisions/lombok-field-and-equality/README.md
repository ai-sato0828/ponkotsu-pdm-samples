# Lombokで出力する値と等価性の違いを確かめる

[対応記事](https://syachiku-uz.info/extentds-lombok/)

JDK 17とMaven 3.9系を使用します。ZIPを展開し、`pom.xml` があるフォルダーで `mvn test` を実行します。初回は依存ライブラリの取得に通信が必要です。配布時の期待結果は4件成功です。業務のDBや外部サービスは使いません。

この記事の追加実験です。単体ファイル版と同じ `LombokToStringExample.java` に、`src/test/java/EqualityTest.java` を加えました。Lombok 1.18.36はMavenから取得するので、このZIPでテストする場合はJARを手で配置する必要はありません。

`mvn test` ではメモだけ、IDだけ、役割だけが違う場合と、全項目が同じ場合を比較します。メモだけが違う場合は表示される文字列が同じでも `equals` はfalseです。テスト用にAとBというダミー値を使います。
