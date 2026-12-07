PRAGMA foreign_keys = ON;

BEGIN;

CREATE TABLE warehouses (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL,
    active INTEGER NOT NULL CHECK (active IN (0, 1))
);

CREATE TABLE shipments (
    id INTEGER PRIMARY KEY,
    warehouse_id INTEGER NOT NULL REFERENCES warehouses(id),
    ship_date TEXT NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('SHIPPED', 'CANCELED'))
);

INSERT INTO warehouses (id, name, active) VALUES
    (101, '東京', 1),
    (102, '大阪', 1),
    (103, '福岡', 1),
    (104, '札幌', 0);

INSERT INTO shipments (id, warehouse_id, ship_date, status) VALUES
    (1001, 101, '2026-12-07', 'SHIPPED'),
    (1002, 101, '2026-12-07', 'SHIPPED'),
    (1003, 101, '2026-12-07', 'CANCELED'),
    (1004, 103, '2026-12-06', 'SHIPPED'),
    (1005, 103, '2026-12-07', 'CANCELED'),
    (1006, 104, '2026-12-07', 'SHIPPED');

COMMIT;
