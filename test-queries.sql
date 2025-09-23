-- 1. Запросы на чтение


-- Самый простой запрос для проверки данных в таблице (без условий)
SELECT *
FROM customer c

-- Список всех заказов (--кто купл и какой именно товар)
SELECT
    o.id AS order_id,
    o.order_date,
    c.first_name || ' ' || c.last_name AS customer_name,
    p.description AS product_name,
    o.quantity,
    o.total_amount,
    os.status_name AS status
FROM orders o
JOIN customer c ON o.customer_id = c.id
JOIN product p ON o.product_id = p.id
JOIN order_status os ON o.status_id = os.id
ORDER BY o.order_date DESC;

-- Топ-3 самых популярных товаров по количеству проданных единиц
SELECT
    p.id,
    p.description,
    p.category,
    SUM(o.quantity) AS total_sold,
    COUNT(o.id) AS number_of_orders
FROM product p
JOIN orders o ON p.id = o.product_id
GROUP BY p.id, p.description, p.category
ORDER BY total_sold DESC
LIMIT 3;


-- Общая выручка за все время
SELECT
    SUM(total_amount) AS total_revenue,
    COUNT(id) AS total_orders,
    AVG(total_amount) AS average_order_value
FROM orders;


-- Клиенты с наибольшей суммой покупок
SELECT
    c.id,
    c.first_name || ' ' || c.last_name AS customer_name,
    c.email,
    COUNT(o.id) AS total_orders,
    SUM(o.total_amount) AS total_spent
FROM customer c
LEFT JOIN orders o ON c.id = o.customer_id
GROUP BY c.id, c.first_name, c.last_name, c.email
ORDER BY total_spent DESC NULLS LAST;

-- Запросы на изменение

-- Обновление цены одного товара
UPDATE product
SET price = 50000.00
WHERE id = 1;

-- Увеличение количества товара на складе
UPDATE product
SET quantity = quantity + 10
WHERE description LIKE '%Ноутбук%';

-- Обновление email покупателя
UPDATE customer
SET email = 'new_email@mail.ru'
WHERE id = 5;

-- Запросы на удаление

-- Удаление одного товара по ID
DELETE FROM product
WHERE id = 10;

-- Удаление покупателя по email
DELETE FROM customer
WHERE email = 'novikova@mail.ru';

