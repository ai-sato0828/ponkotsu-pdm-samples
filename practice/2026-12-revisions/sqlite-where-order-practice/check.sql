UPDATE products SET price = 150 WHERE id = 2;
SELECT id, name, price FROM products ORDER BY id;
INSERT INTO products (id, name, price) VALUES (3, '消しゴム', 80);
SELECT id, name, price FROM products ORDER BY id;
DELETE FROM products WHERE id = 3;
SELECT id, name, price FROM products ORDER BY id;
