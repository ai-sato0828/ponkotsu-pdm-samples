public final class UserNotFoundException extends RuntimeException {
    private final String userId;

    public UserNotFoundException(String userId) {
        super("利用者が見つかりません");
        this.userId = userId;
    }

    public String getUserId() {
        return userId;
    }
}
