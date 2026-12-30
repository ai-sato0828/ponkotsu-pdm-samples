import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BooleanInputTest {
    @Test
    void 条件式と代入の両方でnullを展開できない() {
        assertThrows(NullPointerException.class, () -> BooleanUnboxingDemo.main(new String[0]));
        assertThrows(NullPointerException.class, () -> BooleanUnboxingDemo.main(new String[]{"assign"}));
    }

    private int calls;
    private void execute() { calls++; }

    private void runIfEnabled(Boolean enabled) {
        if (Boolean.TRUE.equals(enabled)) {
            execute();
        }
    }

    @Test
    void 許可が明示されたときだけ実行する() {
        runIfEnabled(null);
        runIfEnabled(false);
        assertEquals(0, calls);
        runIfEnabled(true);
        assertEquals(1, calls);
    }

    @Test
    void 明示的なfalseとtrue以外を区別する() {
        Boolean flag = null;

        System.out.println(Boolean.FALSE.equals(flag)); // false
        System.out.println(!Boolean.TRUE.equals(flag));  // true
        assertFalse(Boolean.FALSE.equals(flag));
        assertTrue(!Boolean.TRUE.equals(flag));
    }

    class FeatureSetting {
        private boolean enabled;
    }

    @Test
    void インスタンスのbooleanフィールドはfalseで初期化される() {
        assertFalse(new FeatureSetting().enabled);
    }

    record Order(String id, Boolean approved) {}

    private List<Order> orders() {
        return List.of(new Order("A", true), new Order("B", false), new Order("C", null));
    }

    @Test
    void 末端操作で初めて未承認状態の展開に失敗する() {
        var orders = orders();
        var broken = orders.stream().filter(Order::approved);
        assertThrows(NullPointerException.class, broken::toList);
    }

    @Test
    void 承認済みと未審査を別々に取り出す() {
        var orders = orders();
        var approvedIds = orders.stream()
                .filter(o -> Boolean.TRUE.equals(o.approved()))
                .map(Order::id).toList();
        var notReviewedIds = orders.stream()
                .filter(o -> o.approved() == null)
                .map(Order::id).toList();
        assertEquals(List.of("A"), approvedIds);
        assertEquals(List.of("C"), notReviewedIds);
    }

    @Test
    void 列の省略とNULLとDEFAULTをH2で比べる() throws Exception {
        String script;
        try (InputStream in = getClass().getResourceAsStream("/feature-flags.sql")) {
            assertNotNull(in);
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (var db = DriverManager.getConnection("jdbc:h2:mem:article1942");
             var statement = db.createStatement()) {
            String[] statements = script.strip().split(";");
            assertEquals(5, statements.length);
            for (int i = 0; i < 4; i++) {
                statement.executeUpdate(statements[i]);
            }
            try (var rows = statement.executeQuery(statements[4])) {
                for (int id = 1; id <= 3; id++) {
                    assertTrue(rows.next());
                    assertEquals(id, rows.getInt("id"));
                    assertEquals(id == 2 ? null : Boolean.FALSE, rows.getObject("active", Boolean.class));
                    assertEquals(id == 2, rows.getBoolean("is_unset"));
                }
                assertFalse(rows.next());
            }
        }
    }

    record Entity(Boolean getActive) {}

    private boolean requireActive(Entity entity) {
        Boolean active = entity.getActive();
        if (active == null) {
            throw new IllegalStateException("activeが未移行です");
        }
        return active;
    }

    @Test
    void 未移行を無効と区別する() {
        assertThrows(IllegalStateException.class, () -> requireActive(new Entity(null)));
        assertFalse(requireActive(new Entity(false)));
    }

    record UpdateUserRequest(Boolean active) {}
    static class User {
        boolean active = true;
        void setActive(boolean value) { active = value; }
    }

    void apply(UpdateUserRequest request, User user) {
        if (request.active() != null) {
            user.setActive(request.active());
        }
    }

    @Test
    void nullでは変更せずfalseなら更新する() {
        User user = new User();
        apply(new UpdateUserRequest(null), user);
        assertTrue(user.active);
        apply(new UpdateUserRequest(false), user);
        assertFalse(user.active);
    }
}
