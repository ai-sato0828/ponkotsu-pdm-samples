import sqlite3
import unittest
from pathlib import Path


SAMPLE_DIR = Path(__file__).resolve().parent


def read_sql(name):
    return (SAMPLE_DIR / name).read_text(encoding="utf-8")


class OrderListTest(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(":memory:")
        self.addCleanup(self.db.close)
        self.db.executescript(read_sql("01-setup.sql"))

    def query(self, name):
        cursor = self.db.execute(read_sql(name))
        return tuple(column[0] for column in cursor.description), cursor.fetchall()

    def test_inner_join_lists_items_and_omits_order_with_no_items(self):
        self.assertEqual(
            self.query("02-inner-join.sql"),
            (
                ("order_id", "item_id", "quantity", "unit_price_yen"),
                [(101, 1001, 2, 500), (101, 1002, 1, 600), (102, 1003, 1, 1000)],
            ),
        )

    def test_diagnosis_shows_null_and_count_star_for_empty_order(self):
        self.assertEqual(
            self.query("03-count-diagnosis.sql"),
            (
                ("order_id", "joined_row_count", "item_count", "raw_total_yen", "total_yen"),
                [(101, 2, 2, 1600, 1600), (102, 1, 1, 1000, 1000), (103, 1, 0, None, 0)],
            ),
        )

    def test_order_list_has_one_row_per_order_including_empty_order(self):
        self.assertEqual(
            self.query("04-order-list.sql"),
            (
                ("order_id", "item_count", "total_yen"),
                [(101, 2, 1600), (102, 1, 1000), (103, 0, 0)],
            ),
        )


if __name__ == "__main__":
    unittest.main(verbosity=2)
