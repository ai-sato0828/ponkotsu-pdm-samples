package example;

import java.time.LocalDate;

public final class RenewalPolicy {
    public boolean original(Loan loan, LocalDate today) {
        return !today.isAfter(loan.dueOn()) && loan.renewals() < 1;
    }

    public boolean changeA(Loan loan, LocalDate today) {
        int limit = loan.member() == Loan.Member.STUDENT ? 2 : 1;
        return !today.isAfter(loan.dueOn()) && loan.renewals() < limit;
    }
}
