DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;

CREATE TABLE categories (
                            id BIGSERIAL PRIMARY KEY,
                            name VARCHAR(255) NOT NULL,
                            parent_id BIGINT REFERENCES categories(id) ON DELETE CASCADE
);

CREATE TABLE products (
                          id BIGSERIAL PRIMARY KEY,
                          name VARCHAR(255) NOT NULL,
                          price DOUBLE PRECISION NOT NULL CHECK (price >= 0),
                          category_id BIGINT REFERENCES categories(id) ON DELETE CASCADE
);