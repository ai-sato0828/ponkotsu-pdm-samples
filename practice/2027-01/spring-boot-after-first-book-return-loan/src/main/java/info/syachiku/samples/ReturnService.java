package info.syachiku.samples;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReturnService {
    public enum Result { OK, MISSING, ALREADY_RETURNED }

    private final JdbcTemplate db;
    public ReturnService(JdbcTemplate db) { this.db = db; }

    @Transactional
    public Result giveBack(long id) {
        var books = db.queryForList(
                "select book_id from loans where id = ?", Long.class, id);
        if (books.isEmpty()) return Result.MISSING;

        int changed = db.update(
                "update loans set returned = true where id = ? and returned = false", id);
        if (changed == 0) return Result.ALREADY_RETURNED;

        int restored = db.update(
                "update books set stock = stock + 1 where id = ? and stock < capacity",
                books.get(0));
        if (restored != 1) {
            throw new IllegalStateException("在庫を戻せません");
        }
        return Result.OK;
    }
}
