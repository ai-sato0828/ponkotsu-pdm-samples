# Springの@Cacheableで更新後も古い値が返る｜@CacheEvictのキーをそろえる方法

JDK 17、Maven 3.9系、Spring Boot 3.5.16（Spring Framework 6.2.19）で構成した実習です。解凍後にこのREADMEとpom.xmlがあるディレクトリで `mvn test` を実行してください。`mvn -version` で使用中のJavaを確認できます。初回の依存ライブラリやMavenプラグインの取得にはネットワークが必要です。実習の処理はローカルで完結します。

## 5件の期待値

PriceCacheTestがテストごとに新しいConcurrentMapCacheManagerを用意します。PriceStoreの初期価格は商品42が800円、商品43が500円です。storedPriceは保存先を直接確認するためのメソッドで、loadの呼び出し回数には加算しません。

- 同じIDの照会2回で保存先の読込は1回。
- 保存だけの場合と、2引数のまま削除対象のキーを指定しない場合は、保存先950円・照会800円。いずれも再現用の不具合です。
- 先頭引数にキーを統一すると、42だけを再取得。42は累計2回、43は1回。
- 負の価格を指定すると保存前に例外が発生し、元の800円を保持。読込は1回。

修正後の確認だけなら `mvn "-Dtest=PriceCacheTest#reloadsOnlyChangedId" test` を実行します。既知の2商品を順番に操作します。DBのコミット順序、有効期限、分散キャッシュや同時更新は対象外です。
