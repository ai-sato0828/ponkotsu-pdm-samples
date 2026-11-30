# @MockitoBeanでBean名を間違えてもテストが通る理由｜enforceOverrideで置換先を確認

配布用の最小再現です。Java 17とMavenを使います。初回はMaven Centralへの接続が必要です。コード中の注文・出荷・設定は架空です。

## 実行

```bash
bash verify.sh
```

Maven実行ファイルを指定する場合は `MVN=/path/to/mvn bash verify.sh`。依存が揃っている場合は `MAVEN_OFFLINE=1 bash verify.sh` で、オフラインでも実行できます。

## 検証結果

通常比較2件が成功。追加の1件は起動時に意図どおり失敗し、厳格な置換で誤記された名前を検出。

## 構成

`pom.xml` の依存とテストコードを同梱しています。
