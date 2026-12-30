CREATE TABLE products (
  id INTEGER PRIMARY KEY,
  name TEXT NOT NULL,
  price INTEGER NOT NULL
);
INSERT INTO products (id, name, price)
VALUES (1, 'ノート', 500), (2, 'ペン', 100);
SAVEPOINT products_start;
