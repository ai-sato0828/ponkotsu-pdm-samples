package example;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static example.Loan.Member.*;
import static org.junit.jupiter.api.Assertions.*;

class LoanDeskTest {
    private final LoanDesk combined = new LoanDesk();
    private final RenewalPolicy policy = new RenewalPolicy();
    private final SlipText slip = new SlipText();
    private final LocalDate due = LocalDate.of(2027, 4, 9);
    private final Loan student = new Loan(STUDENT, 1, due);

    @Test
    void originalRefusesTheSecondRenewal() {
        boolean allowed = policy.original(student, due);
        assertFalse(allowed);
        assertEquals("2027-04-09 延長不可", combined.original(student, due));
        assertEquals("2027-04-09 延長不可", slip.original(due, allowed));
    }

    @Test
    void changeAChangesEligibilityOnly() {
        boolean allowed = policy.changeA(student, due);
        assertTrue(allowed);
        assertEquals("2027-04-09 延長可", combined.changeA(student, due));
        assertEquals("2027-04-09 延長可", slip.original(due, allowed));
    }

    @Test
    void changeBChangesDateTextOnly() {
        boolean allowed = policy.original(student, due);
        assertFalse(allowed);
        assertEquals("2027年4月9日 延長不可", combined.changeB(student, due));
        assertEquals("2027年4月9日 延長不可", slip.changeB(due, allowed));
    }

    @Test
    void changeAStillRefusesOtherCases() {
        assertFalse(policy.changeA(new Loan(GENERAL, 1, due), due));
        assertFalse(policy.changeA(new Loan(STUDENT, 2, due), due));
        assertFalse(policy.changeA(student, due.plusDays(1)));
    }

    @Test
    void changeBStillPrintsApprovalOnTheFirstRenewal() {
        Loan first = new Loan(GENERAL, 0, due);
        assertEquals("2027年4月9日 延長可", combined.changeB(first, due));
        assertEquals("2027年4月9日 延長可", slip.changeB(due, policy.original(first, due)));
    }

    @Test
    void invalidHistoryIsRejectedBeforePrinting() {
        var ex = assertThrows(IllegalArgumentException.class, () -> new Loan(GENERAL, -1, due));
        assertEquals("延長済み回数は0以上です", ex.getMessage());
    }
}
