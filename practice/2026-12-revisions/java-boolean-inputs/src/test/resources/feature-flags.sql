CREATE TABLE feature_flags (
    id INT PRIMARY KEY,
    active BOOLEAN DEFAULT FALSE
);

INSERT INTO feature_flags (id) VALUES (1);
INSERT INTO feature_flags (id, active) VALUES (2, NULL);
INSERT INTO feature_flags (id, active) VALUES (3, DEFAULT);

SELECT id, active, active IS NULL AS is_unset
FROM feature_flags
ORDER BY id;
