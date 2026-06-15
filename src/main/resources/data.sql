INSERT INTO customers (id, name, email, country) VALUES
    (1, 'Aarav Sharma',   'aarav@example.com',   'India'),
    (2, 'Mei Chen',        'mei@example.com',     'Singapore'),
    (3, 'John Carter',     'john@example.com',    'USA'),
    (4, 'Lucia Rossi',     'lucia@example.com',   'Italy'),
    (5, 'Omar Haddad',     'omar@example.com',    'UAE');

INSERT INTO products (id, name, category, price) VALUES
    (1, 'Mechanical Keyboard', 'Electronics', 89.99),
    (2, 'USB-C Hub',           'Electronics', 39.50),
    (3, 'Standing Desk',       'Furniture',   249.00),
    (4, 'Ergonomic Chair',     'Furniture',   199.00),
    (5, 'Noise-Cancel Headset','Electronics', 149.00);

INSERT INTO orders (id, customer_id, status, created_at) VALUES
    (1, 1, 'DELIVERED', '2026-05-02 10:15:00'),
    (2, 2, 'SHIPPED',   '2026-05-20 14:30:00'),
    (3, 1, 'DELIVERED', '2026-06-01 09:05:00'),
    (4, 3, 'PROCESSING','2026-06-10 16:45:00'),
    (5, 4, 'DELIVERED', '2026-06-12 11:20:00');

INSERT INTO order_items (id, order_id, product_id, quantity, unit_price) VALUES
    (1, 1, 1, 1, 89.99),
    (2, 1, 2, 2, 39.50),
    (3, 2, 5, 1, 149.00),
    (4, 3, 3, 1, 249.00),
    (5, 3, 4, 2, 199.00),
    (6, 4, 1, 3, 89.99),
    (7, 5, 5, 1, 149.00);
