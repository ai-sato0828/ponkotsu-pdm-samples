package example;

import java.util.Locale;

public final class ProgressSlip {
    private static final String FORMAT = "作業 %04d 進捗 %d%%";

    // 比較用。進捗率の引数がない。
    public static String missingRate(int number) {
        return String.format(Locale.ROOT, FORMAT, number);
    }

    // 比較用。進捗率を文字列のまま渡している。
    public static String textRate(int number, String rate) {
        return String.format(Locale.ROOT, FORMAT, number, rate);
    }

    // 比較用。書式の末尾にパーセント記号を一つだけ書いている。
    public static String singlePercent(int number, int rate) {
        return String.format(Locale.ROOT, "作業 %04d 進捗 %d%", number, rate);
    }

    public static String print(int number, int rate) {
        if (number < 1 || number > 9999) {
            throw new IllegalArgumentException("作業番号は1から9999までです");
        }
        if (rate < 0 || rate > 100) {
            throw new IllegalArgumentException("進捗率は0から100までです");
        }
        return String.format(Locale.ROOT, FORMAT, number, rate);
    }
}
