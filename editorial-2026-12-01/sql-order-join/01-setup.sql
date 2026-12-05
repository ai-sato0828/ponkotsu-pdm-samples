PRAGMA foreign_keys = ON;

CREATE TABLE orders (
    id INTEGER PRIMARY KEY
);

CREATE TABLE order_items (
    id INTEGER PRIMARY KEY,
    order_id INTEGER NOT NULL REFERENCES orders(id),
    quantity INTEGER NOT NULL,
    unit_price_yen INTEGER NOT NULL
);

INSERT INTO orders (id) VALUES (101), (102), (103);

INSERT INTO order_items (id, order_id, quantity, unit_price_yen) VALUES
    (1001, 101, 2, 500),
    (1002, 101, 1, 600),
    (1003, 102, 1, 1000);
