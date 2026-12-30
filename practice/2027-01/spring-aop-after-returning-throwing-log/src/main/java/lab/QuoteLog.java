package lab;

import java.util.ArrayList;
import java.util.List;

import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;

@Aspect
public class QuoteLog {
    private static final String QUOTE = "execution(* lab.QuoteService.quote(..))";
    final List<String> beforeFix = new ArrayList<>();
    final List<String> afterFix = new ArrayList<>();

    @After(QUOTE)
    public void ended() {
        beforeFix.add("SUCCESS"); // 誤った例。例外が出ても記録される
        afterFix.add("END");
    }

    @AfterReturning(pointcut = QUOTE, returning = "result")
    public void returned(QuoteService.Quote result) {
        afterFix.add(result.source() == QuoteService.Source.CURRENT
                ? "CURRENT_PRICE" : "PREVIOUS_PRICE");
    }

    @AfterThrowing(pointcut = QUOTE, throwing = "error")
    public void failed(IllegalStateException error) {
        afterFix.add("FAILED:" + error.getClass().getSimpleName());
    }
}
