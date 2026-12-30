package lab;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PriceCacheTest {
    @Configuration(proxyBeanMethods = false)
    @EnableCaching
    @Import({PriceService.class, PriceStore.class})
    static class Config {
        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager("prices");
        }
    }

    private final AnnotationConfigApplicationContext context =
            new AnnotationConfigApplicationContext(Config.class);
    private final PriceService service = context.getBean(PriceService.class);
    private final PriceStore store = context.getBean(PriceStore.class);
    private final Cache cache = context.getBean(CacheManager.class).getCache("prices");

    @AfterEach
    void close() {
        context.close();
    }

    @Test
    void sameKeyLoadsOnce() {
        assertThat(service.find(42)).isEqualTo(800);
        assertThat(service.find(42)).isEqualTo(800);
        assertThat(store.readCount(42)).isEqualTo(1);
    }

    @Test
    void saveAloneLeavesOldValue() {
        assertThat(service.find(42)).isEqualTo(800);
        service.saveOnly(42, 950);
        assertStillOld();
    }

    @Test
    void twoArgumentKeyMissesEntry() {
        assertThat(service.find(42)).isEqualTo(800);
        service.evictWrongKey(42, 950);
        assertStillOld();
    }

    private void assertStillOld() {
        assertThat(store.storedPrice(42)).isEqualTo(950);
        assertThat(cache.get(42, Integer.class)).isEqualTo(800);
        assertThat(service.find(42)).isEqualTo(800);
        assertThat(store.readCount(42)).isEqualTo(1);
    }

    @Test
    void reloadsOnlyChangedId() {
        assertThat(service.find(42)).isEqualTo(800);
        assertThat(service.find(43)).isEqualTo(500);
        service.change(42, 950);
        assertThat(store.storedPrice(42)).isEqualTo(950);
        assertThat(cache.get(42)).isNull();
        assertThat(cache.get(43, Integer.class)).isEqualTo(500);
        assertThat(service.find(42)).isEqualTo(950);
        assertThat(service.find(42)).isEqualTo(950);
        assertThat(service.find(43)).isEqualTo(500);
        assertThat(store.readCount(42)).isEqualTo(2);
        assertThat(store.readCount(43)).isEqualTo(1);
    }

    @Test
    void rejectedPriceKeepsEntry() {
        assertThat(service.find(42)).isEqualTo(800);
        assertThatThrownBy(() -> service.change(42, -1))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .hasMessage("negative price");
        assertThat(store.storedPrice(42)).isEqualTo(800);
        assertThat(cache.get(42, Integer.class)).isEqualTo(800);
        assertThat(service.find(42)).isEqualTo(800);
        assertThat(store.readCount(42)).isEqualTo(1);
    }
}
