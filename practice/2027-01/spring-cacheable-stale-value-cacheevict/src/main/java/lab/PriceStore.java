package lab;

import java.util.HashMap;
import java.util.Map;

public class PriceStore {
    private final Map<Integer, Integer> prices = new HashMap<>(Map.of(42, 800, 43, 500));
    private final Map<Integer, Integer> reads = new HashMap<>();

    public int load(int id) {
        reads.merge(id, 1, Integer::sum);
        return prices.get(id);
    }

    public void save(int id, int yen) {
        if (yen < 0) {
            throw new IllegalArgumentException("negative price");
        }
        prices.put(id, yen);
    }

    public int storedPrice(int id) {
        return prices.get(id);
    }

    public int readCount(int id) {
        return reads.getOrDefault(id, 0);
    }
}
