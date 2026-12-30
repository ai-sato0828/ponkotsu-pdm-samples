package example;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// 一つのメソッドで判定と印字を行う案。教材用に各変更後の姿も残す。
public final class LoanDesk {
    public String original(Loan loan, LocalDate today) {
        boolean allowed = !today.isAfter(loan.dueOn()) && loan.renewals() < 1;
        return loan.dueOn() + (allowed ? " 延長可" : " 延長不可");
    }

    public String changeA(Loan loan, LocalDate today) {
        int limit = loan.member() == Loan.Member.STUDENT ? 2 : 1;
        boolean allowed = !today.isAfter(loan.dueOn()) && loan.renewals() < limit;
        return loan.dueOn() + (allowed ? " 延長可" : " 延長不可");
    }

    public String changeB(Loan loan, LocalDate today) {
        boolean allowed = !today.isAfter(loan.dueOn()) && loan.renewals() < 1;
        DateTimeFormatter format = DateTimeFormatter.ofPattern("uuuu年M月d日", Locale.JAPAN);
        return loan.dueOn().format(format) + (allowed ? " 延長可" : " 延長不可");
    }
}
