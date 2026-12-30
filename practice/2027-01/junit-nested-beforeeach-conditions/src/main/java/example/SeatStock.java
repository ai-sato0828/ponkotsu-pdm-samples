package example;

public final class SeatStock {
    public enum Result { ACCEPTED, INVALID_QUANTITY, SHORTAGE, CLOSED }

    private int remaining;
    private boolean closed;

    public SeatStock(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("定員は0以上です");
        }
        remaining = capacity;
    }

    public Result reserve(int quantity) {
        if (closed) {
            return Result.CLOSED;
        }
        if (quantity < 1) {
            return Result.INVALID_QUANTITY;
        }
        if (quantity > remaining) {
            return Result.SHORTAGE;
        }
        remaining -= quantity;
        return Result.ACCEPTED;
    }

    public void close() {
        closed = true;
    }

    public int remaining() {
        return remaining;
    }
}
