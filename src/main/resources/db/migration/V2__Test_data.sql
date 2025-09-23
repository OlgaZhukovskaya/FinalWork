-- Заполнение товаров
INSERT INTO product (description, price, quantity, category) VALUES
    ('iPhone 14 Pro', 999.99, 50, 'Smartphones'),
    ('Samsung Galaxy S23', 849.99, 30, 'Smartphones'),
    ('MacBook Pro 16"', 2399.99, 20, 'Laptops'),
    ('Dell XPS 13', 1199.99, 15, 'Laptops'),
    ('Sony WH-1000XM4', 349.99, 100, 'Headphones'),
    ('Apple AirPods Pro', 249.99, 75, 'Headphones'),
    ('iPad Air', 599.99, 40, 'Tablets'),
    ('Samsung Galaxy Tab S8', 699.99, 25, 'Tablets'),
    ('Nintendo Switch', 299.99, 60, 'Gaming'),
    ('PlayStation 5', 499.99, 10, 'Gaming')
ON CONFLICT (id) DO NOTHING;

-- Заполнение клиентов
INSERT INTO customer (first_name, last_name, phone, email) VALUES
    ('Ivan', 'Petrov', '+79161234567', 'ivan.petrov@mail.ru'),
    ('Maria', 'Ivanova', '+79167654321', 'maria.ivanova@mail.ru'),
    ('Sergey', 'Sidorov', '+79169998877', 'sergey.sidorov@mail.ru'),
    ('Elena', 'Kuznetsova', '+79165554433', 'elena.kuznetsova@mail.ru'),
    ('Dmitry', 'Volkov', '+79162223344', 'dmitry.volkov@mail.ru'),
    ('Olga', 'Smirnova', '+79163334455', 'olga.smirnova@mail.ru'),
    ('Alexey', 'Popov', '+79164445566', 'alexey.popov@mail.ru'),
    ('Anna', 'Lebedeva', '+79165556677', 'anna.lebedeva@mail.ru'),
    ('Pavel', 'Kozlov', '+79166667788', 'pavel.kozlov@mail.ru'),
    ('Tatiana', 'Novikova', '+79167778899', 'tatiana.novikova@mail.ru')
ON CONFLICT (id) DO NOTHING;

-- Заполнение заказов
INSERT INTO orders (product_id, customer_id, order_date, quantity, status_id, total_amount) VALUES
    (1, 1, CURRENT_TIMESTAMP - INTERVAL '5 days', 1, 4, 999.99),
    (3, 2, CURRENT_TIMESTAMP - INTERVAL '4 days', 1, 3, 2399.99),
    (5, 3, CURRENT_TIMESTAMP - INTERVAL '3 days', 2, 2, 699.98),
    (2, 4, CURRENT_TIMESTAMP - INTERVAL '2 days', 1, 1, 849.99),
    (7, 5, CURRENT_TIMESTAMP - INTERVAL '1 day', 1, 1, 599.99),
    (9, 6, CURRENT_TIMESTAMP, 1, 1, 299.99),
    (4, 7, CURRENT_TIMESTAMP - INTERVAL '6 days', 1, 4, 1199.99),
    (6, 8, CURRENT_TIMESTAMP - INTERVAL '7 days', 3, 4, 749.97),
    (8, 9, CURRENT_TIMESTAMP - INTERVAL '8 days', 1, 3, 699.99),
    (10, 10, CURRENT_TIMESTAMP - INTERVAL '9 days', 1, 2, 499.99)
ON CONFLICT (id) DO NOTHING;