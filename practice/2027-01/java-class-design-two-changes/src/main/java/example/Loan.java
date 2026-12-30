package example;

import java.time.LocalDate;
import java.util.Objects;

public record Loan(Member member, int renewals, LocalDate dueOn) {
    public enum Member { STUDENT, GENERAL }

    public Loan {
        Objects.requireNonNull(member);
        Objects.requireNonNull(dueOn);
        if (renewals < 0) {
            throw new IllegalArgumentException("延長済み回数は0以上です");
        }
    }
}
