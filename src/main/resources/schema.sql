-- Sample e-commerce schema used for local demos and tests.
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS customers;

CREATE TABLE customers (
    id       INT PRIMARY KEY,
    name     VARCHAR(120) NOT NULL,
    email    VARCHAR(160) NOT NULL,
    country  VARCHAR(60)
);

CREATE TABLE products (
    id       INT PRIMARY KEY,
    name     VARCHAR(120) NOT NULL,
    category VARCHAR(60),
    price    DECIMAL(10, 2) NOT NULL
);

CREATE TABLE orders (
    id          INT PRIMARY KEY,
    customer_id INT NOT NULL REFERENCES customers(id),
    status      VARCHAR(30) NOT NULL,
    created_at  TIMESTAMP NOT NULL
);

CREATE TABLE order_items (
    id         INT PRIMARY KEY,
    order_id   INT NOT NULL REFERENCES orders(id),
    product_id INT NOT NULL REFERENCES products(id),
    quantity   INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL
);
