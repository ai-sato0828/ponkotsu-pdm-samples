package example;

import java.util.regex.Matcher;

public final class LabelTemplate {
    private static final String TOKEN = "@LABEL@";
    private static final String FLEXIBLE = "@\\s*LABEL\\s*@";

    // 比較用。値を置換用の式として解釈してしまう。
    public static String raw(String template, String value) {
        return template.replaceAll(FLEXIBLE, value);
    }

    public static String fixedToken(String template, String value) {
        return template.replace(TOKEN, value);
    }

    public static String flexibleToken(String template, String value) {
        return template.replaceAll(FLEXIBLE, Matcher.quoteReplacement(value));
    }

    // グループ参照を意図して使う場合。動的な値だけを保護する。
    public static String withName(String template, String value) {
        return template.replaceAll("@(LABEL)@", "$1=" + Matcher.quoteReplacement(value));
    }
}
