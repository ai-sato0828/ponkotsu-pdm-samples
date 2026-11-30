# 出荷明細が空のリストで allMatch が true になる

JDK 17とMavenで `./verify.sh` を実行します。外部のDBやAPIは不要です。

- 修正前の allMatch は空の List を true と見なす。
- 空の Stream で割当済みかどうかを調べる処理は呼ばれない。
- 修正後は明細0件が NO_LINES、未割当を含む場合が UNALLOCATED、全件割当済みが READY。

JUnit 5.12.2で5項目を確認します。
