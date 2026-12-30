package lab;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;

public class PriceService {
    private final PriceStore store;

    public PriceService(PriceStore store) {
        this.store = store;
    }

    @Cacheable(cacheNames = "prices", key = "#p0")
    public int find(int id) {
        return store.load(id);
    }

    public void saveOnly(int id, int yen) {
        store.save(id, yen);
    }

    @CacheEvict(cacheNames = "prices")
    public void evictWrongKey(int id, int yen) {
        store.save(id, yen);
    }

    @CacheEvict(cacheNames = "prices", key = "#p0")
    public void change(int id, int yen) {
        store.save(id, yen);
    }
}
