# JavaとSpring Bootの追加実習

各フォルダーは独立したMavenプロジェクトです。試す1件を選び、フォルダー内のREADME.mdに従ってください。JDK 17とMaven 3.9系で、各pom.xmlのある場所から `mvn test` を実行します。初回に必要なライブラリを取得するため、ネット接続が必要です。

|実習|フォルダー|テスト|意図した変更で失敗する件数|
|---|---|---:|---:|
|[画面の検査と応答本文の検査](https://syachiku-uz.info/spring-400-bad-request-causes/)|[mockmvc-view](mockmvc-view/README.md)|5|2|
|[カンマ区切りの末尾の空欄まで比べる](https://syachiku-uz.info/java-array-equals-arrays-equals/)|[array-split](array-split/README.md)|2|1|
|[List<Integer> の remove に値と添字を渡す](https://syachiku-uz.info/java-list-remove-integer-index/)|[list-remove](list-remove/README.md)|4|1|
|[StringBuilder の参照と文字列の内容を比べる](https://syachiku-uz.info/java-stringbuilder-equals-false/)|[string-builder-equals](string-builder-equals/README.md)|3|1|
|[Stream の終端操作と peek](https://syachiku-uz.info/java-stream-peek-not-executed/)|[stream-peek](stream-peek/README.md)|2|1|
|[Optional が空のとき、呼び出し側に何が届くか](https://syachiku-uz.info/java-optional-get-nosuchelementexception/)|[optional-empty](optional-empty/README.md)|3|1|
|[連続する期限切れの注文を削除する](https://syachiku-uz.info/java-concurrentmodificationexception-list-remove/)|[remove-expired](remove-expired/README.md)|6|1|

計25件。確認後は変更を戻し、全件成功することを確かめます。元の配布例がある記事では、その配布版と混ぜずに使ってください。
