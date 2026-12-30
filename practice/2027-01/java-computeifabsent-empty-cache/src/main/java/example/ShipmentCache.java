package example;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class ShipmentCache {
    private final Map<String, List<String>> cache = new HashMap<>();
    private final Function<String, List<String>> search;

    public ShipmentCache(Function<String, List<String>> search) {
        this.search = search;
    }

    // 比較用。0件をnullに変え、呼び出し元に返す直前に空リストへ戻している。
    public List<String> findWithoutEmptyCache(String store) {
        List<String> result = cache.computeIfAbsent(store, key -> {
            List<String> ids = search.apply(key);
            return ids.isEmpty() ? null : List.copyOf(ids);
        });
        return result == null ? List.of() : result;
    }

    public List<String> find(String store) {
        return cache.computeIfAbsent(store, key -> List.copyOf(search.apply(key)));
    }

    public boolean isCached(String store) {
        return cache.containsKey(store);
    }

    public void invalidate(String store) {
        cache.remove(store);
    }
}
