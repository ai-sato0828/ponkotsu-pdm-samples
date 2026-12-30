import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class SaveExamples {
    private static final Logger log = LoggerFactory.getLogger(SaveExamples.class);
    private final UserService userService = new UserService();
    private final String user = "U001";

    void messageOnly() {
        try {
            userService.save(user);
        } catch (Exception e) {
            log.error("Save failed: {}", e.getMessage());
        }
    }

    void logAndThrow() {
        try {
            userService.save(user);
        } catch (RuntimeException e) {
            log.error("利用者の保存に失敗", e);
            throw e;
        }
    }

    void delegate() {
        userService.save(user);
    }

    static class UserService {
        void save(String id) {
            throw new IllegalStateException("Connection refused",
                    new SQLException("sample database unavailable"));
        }
    }
}
