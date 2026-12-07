from pathlib import Path
import sqlite3
import unittest


ROOT = Path(__file__).resolve().parent
REPORT_DATE = "2026-12-07"
PREVIOUS_DATE = "2026-12-06"
FIXED_QUERY = "03-right-filter-in-on.sql"


def read_sql(filename):
    return (ROOT / filename).read_text(encoding="utf-8")


class WarehouseReportTest(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(":memory:")
        self.addCleanup(self.db.close)
        self.db.executescript(read_sql("fixture.sql"))

    def run_sql(self, sql, report_date=REPORT_DATE):
        return self.db.execute(sql, {"report_date": report_date}).fetchall()

    def query(self, filename, report_date=REPORT_DATE):
        return self.run_sql(read_sql(filename), report_date)

    def test_warehouse_102_has_no_shipments_but_103_has_nonmatching_shipments(self):
        rows = self.db.execute(
            "SELECT warehouse_id, id, ship_date, status FROM shipments "
            "WHERE warehouse_id IN (102, 103) ORDER BY warehouse_id, id"
        ).fetchall()
        self.assertEqual(
            rows,
            [(103, 1004, PREVIOUS_DATE, "SHIPPED"), (103, 1005, REPORT_DATE, "CANCELED")],
        )

    def test_where_drops_both_zero_shipments_warehouses(self):
        self.assertEqual(self.query("01-right-filter-in-where.sql"), [(101, 2)])

    def test_or_is_null_restores_102_but_not_103(self):
        self.assertEqual(
            self.query("02-or-is-null-in-where.sql"), [(101, 2), (102, 0)]
        )

    def test_on_keeps_all_active_warehouses_and_counts_only_target_shipments(self):
        self.assertEqual(self.query(FIXED_QUERY), [(101, 2), (102, 0), (103, 0)])

    def test_inner_join_is_for_warehouses_with_a_target_shipment(self):
        self.assertEqual(self.query("04-inner-join.sql"), [(101, 2)])

    def test_count_star_would_count_null_extended_rows_as_one(self):
        sql = read_sql(FIXED_QUERY)
        self.assertEqual(sql.count("COUNT(s.id)"), 1)
        self.assertEqual(
            self.run_sql(sql.replace("COUNT(s.id)", "COUNT(*)")),
            [(101, 2), (102, 1), (103, 1)],
        )

    def test_moving_left_side_active_filter_to_on_would_keep_inactive_warehouse(self):
        sql = read_sql(FIXED_QUERY)
        self.assertEqual(sql.count("WHERE w.active = 1"), 1)
        self.assertEqual(
            self.run_sql(sql.replace("WHERE w.active = 1", " AND w.active = 1")),
            [(101, 2), (102, 0), (103, 0), (104, 0)],
        )

    def test_previous_date_moves_the_shipped_count_to_103(self):
        self.assertEqual(
            self.query(FIXED_QUERY, PREVIOUS_DATE), [(101, 0), (102, 0), (103, 1)]
        )


if __name__ == "__main__":
    unittest.main(verbosity=2)
