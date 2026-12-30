package lab;

public class QuoteService {
    public enum Mode { NORMAL, STOP, USE_PREVIOUS }
    public enum Source { CURRENT, PREVIOUS }
    public record Quote(int yen, Source source) {}

    public Quote quote(Mode mode) {
        try {
            return currentPrice(mode);
        } catch (IllegalStateException error) {
            if (mode == Mode.USE_PREVIOUS) {
                return new Quote(1200, Source.PREVIOUS);
            }
            throw error;
        }
    }

    private Quote currentPrice(Mode mode) {
        if (mode != Mode.NORMAL) {
            throw new IllegalStateException("price unavailable");
        }
        return new Quote(1250, Source.CURRENT);
    }
}
