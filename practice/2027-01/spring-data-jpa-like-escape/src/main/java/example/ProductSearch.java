package example;

import java.util.List;

public record ProductSearch(ProductRepository repository) {
    public List<Product> literalSearch(String word) {
        if (word == null || word.isEmpty()) {
            throw new IllegalArgumentException("検索語を入力してください");
        }
        String literal = word.replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        return repository.escapedLike("%" + literal + "%");
    }
}
