public final class Order {
    private final long id;
    private final boolean expired;

    public Order(long id, boolean expired) {
        this.id = id;
        this.expired = expired;
    }

    public boolean isExpired() { return expired; }
    public long getId() { return id; }
}
