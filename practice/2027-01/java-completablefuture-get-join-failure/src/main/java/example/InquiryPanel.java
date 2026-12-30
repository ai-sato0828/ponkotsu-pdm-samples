package example;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

public final class InquiryPanel {
    public static final class SearchUnavailable extends RuntimeException {
        public SearchUnavailable() {
            super("問い合わせ検索に失敗しました");
        }
    }

    public static int viaGet(CompletableFuture<Integer> source)
            throws InterruptedException, ExecutionException {
        return source.get();
    }

    public static int viaJoin(CompletableFuture<Integer> source) {
        return source.join();
    }

    // 比較用。失敗をすべて0件として扱う。
    public static CompletableFuture<Integer> zeroOnFailure(CompletableFuture<Integer> source) {
        return source.exceptionally(failure -> 0);
    }

    public static String label(CompletableFuture<Integer> source) {
        try {
            int count = source.join();
            return count + "件";
        } catch (CompletionException failure) {
            if (failure.getCause() instanceof SearchUnavailable) {
                return "取得できません";
            }
            throw failure;
        }
    }
}
