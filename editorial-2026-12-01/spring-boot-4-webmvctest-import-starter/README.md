# Spring Boot 4で@WebMvcTestが見つからない｜importとテスト依存を直して200・400を確認する

配布用の最小再現です。Java 17とMavenを使います。初回はMaven Centralへの接続が必要です。コード中の注文・出荷・設定は架空です。

## 実行

```bash
bash verify.sh
```

Maven実行ファイルを指定する場合は `MVN=/path/to/mvn bash verify.sh`。依存が揃っている場合は `MAVEN_OFFLINE=1 bash verify.sh` で、オフラインでも実行できます。

## 検証結果

Boot 3.5.16でHTTPテスト2件、Boot 4.0.10で同じ2件が成功。旧importのみとスターター不足の両方について、該当パッケージの不足を示すコンパイルエラーを確認。

## 構成

POMの依存とテストコードを同梱しています。各世代のPOMとソースを `boot3/`・`boot4/` に分けています。
