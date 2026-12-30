package example;

import java.time.LocalDate;

import static java.time.temporal.ChronoUnit.DAYS;

public final class CorrectionPeriod {
    private static final LocalDate START = LocalDate.of(2027, 4, 1);

    // 改修前。すべての申請に同じ日数を適用していた。
    public boolean before(LocalDate appliedOn, LocalDate correctedOn) {
        long days = DAYS.between(appliedOn, correctedOn);
        return 0 <= days && days <= 30;
    }

    // 比較用の誤り。過去の申請にまで新しい日数を適用してしまう。
    public boolean replacedNumberOnly(LocalDate appliedOn, LocalDate correctedOn) {
        long days = DAYS.between(appliedOn, correctedOn);
        return 0 <= days && days <= 45;
    }

    // 改修後。訂正日ではなく申請日で規定を選ぶ。
    public boolean canCorrect(LocalDate appliedOn, LocalDate correctedOn) {
        int limit = appliedOn.isBefore(START) ? 30 : 45;
        long days = DAYS.between(appliedOn, correctedOn);
        return 0 <= days && days <= limit;
    }
}
