public class ReadabilityPractice {
    enum Status { DRAFT, ACCEPTED, IN_PROGRESS, COMPLETED }

    static boolean before(String s, Status k, long a, long u) {
        if (!(s == null)) {
            if (!s.isBlank()) {
                int n = s.codePointCount(0, s.length());
                if (n >= 1 && n <= 100) {
                    if (!(k != Status.DRAFT)) {
                        if (a == u) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    static boolean canEditDraftTitle(String title, Status status,
                                    long authorId, long actorId) {
        if (title == null || title.isBlank()) {
            return false;
        }
        int titleCodePointCount = title.codePointCount(0, title.length());
        if (titleCodePointCount < 1 || titleCodePointCount > 100) {
            return false;
        }
        if (status != Status.DRAFT) {
            return false;
        }
        return authorId == actorId;
    }

    record TitleCase(String label, String value, boolean valid) {}

    public static void main(String[] args) {
        TitleCase[] titles = {
            new TitleCase("null", null, false),
            new TitleCase("empty", "", false),
            new TitleCase("space x 3", "   ", false),
            new TitleCase("件 x 1", "件", true),
            new TitleCase("件 x 100", "件".repeat(100), true),
            new TitleCase("件 x 101", "件".repeat(101), false),
            new TitleCase("U+1F600 x 50", "\uD83D\uDE00".repeat(50), true),
            new TitleCase("U+1F600 x 100", "\uD83D\uDE00".repeat(100), true),
            new TitleCase("U+1F600 x 101", "\uD83D\uDE00".repeat(101), false)
        };
        Status[] statuses = {Status.DRAFT, Status.ACCEPTED,
            Status.IN_PROGRESS, Status.COMPLETED, null};
        int count = 0;
        for (TitleCase title : titles) {
            for (Status status : statuses) {
                for (long actorId : new long[] {7L, 9L}) {
                    boolean expected = title.valid()
                        && status == Status.DRAFT && actorId == 7L;
                    boolean original = before(title.value(), status, 7L, actorId);
                    boolean changed = canEditDraftTitle(title.value(), status, 7L, actorId);
                    if (original != expected || changed != expected) {
                        throw new AssertionError(
                            "title=" + title.label() + ", status=" + status
                            + ", authorId=7, actorId=" + actorId
                            + ", expected=" + expected + ", before=" + original
                            + ", after=" + changed);
                    }
                    count++;
                }
            }
        }
        System.out.println("PASS: " + count + " cases; before and after match specification.");
        System.out.println("Java: " + System.getProperty("java.version"));
    }
}
