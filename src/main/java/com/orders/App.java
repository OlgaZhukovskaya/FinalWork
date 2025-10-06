package com.orders;

import java.sql.*;
import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;
import org.flywaydb.core.Flyway;

public class App { 
    private Connection connection;
    private Properties props;

    public static void main(String[] args) {
        App app = new App();
        try {
            app.run();
        } catch (Exception e) {
            System.err.println("Ошибка приложения: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void run() throws SQLException, IOException {
        loadProperties();
        runFlywayMigrations();
        connectToDatabase();
        demonstrateCRUDOperations();
        executeTestQueries(); // Добавляем выполнение тестовых запросов
        closeConnection();
    }

    private void loadProperties() throws IOException {
        props = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (in == null) {
                throw new IOException("Файл application.properties не найден в classpath");
            }
            props.load(in);
        }
        System.out.println(" Свойства успешно загружены");
    }

    private void runFlywayMigrations() {
        String url = props.getProperty("db.url");
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");

        System.out.println(" Запуск миграций Flyway...");
        System.out.println("URL базы данных: " + url);

        Flyway flyway = Flyway.configure()
                .dataSource(url, username, password)
                .locations("classpath:db/migration")
                .load();

        // Запуск миграций
        flyway.migrate();
        System.out.println(" Миграции Flyway успешно выполнены!");
    }

    private void connectToDatabase() throws SQLException {
        String url = props.getProperty("db.url");
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");

        // регистрация драйвера
        try {
            Class.forName("org.postgresql.Driver");
            System.out.println(" Драйвер PostgreSQL зарегистрирован");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Драйвер PostgreSQL не найден", e);
        }

        connection = DriverManager.getConnection(url, username, password);
        System.out.println(" Подключение к базе данных успешно установлено!");
    }

    private void demonstrateCRUDOperations() throws SQLException {
        System.out.println("\n Демонстрация CRUD операций...");

        // Начинаем транзакцию
        connection.setAutoCommit(false);

        try {
            // 1. Вставка нового товара
            insertNewProduct();

            // 2. Вставка нового клиента
            int customerId = insertNewCustomer();

            // 3. Создание заказа
            createOrder(customerId);

            // 4. Чтение последних заказов
            readRecentOrders();

            // 5. Обновление товара
            updateProduct();

            // 6. Удаление тестовых данных
            deleteTestData();

            // Коммитим транзакцию
            connection.commit();
            System.out.println(" Все операции успешно выполнены!");

        } catch (SQLException e) {
            // Откатываем транзакцию при ошибке
            connection.rollback();
            System.err.println(" Транзакция откачена из-за ошибки: " + e.getMessage());
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // Новый метод для выполнения тестовых запросов
    private void executeTestQueries() {
        System.out.println("\n Выполнение тестовых запросов...");
        System.out.println("=".repeat(80));

        try {
            // 5 ЗАПРОСОВ НА ЧТЕНИЕ

            // Запрос 1: Список всех заказов за последние 7 дней
            System.out.println("\n1. Заказы за последние 7 дней:");
            System.out.println("-".repeat(80));
            String query1 = """
                SELECT 
                    o.id AS order_id,
                    o.order_date,
                    c.first_name || ' ' || c.last_name AS customer_name,
                    p.description AS product_name,
                    o.quantity,
                    o.total_amount,
                    os.status_name
                FROM orders o
                JOIN customer c ON o.customer_id = c.id
                JOIN product p ON o.product_id = p.id
                JOIN order_status os ON o.status_id = os.id
                WHERE o.order_date >= CURRENT_DATE - INTERVAL '7 days'
                ORDER BY o.order_date DESC
                """;
            executeAndPrintQuery(query1);

            // Запрос 2: Топ-3 самых популярных товаров
            System.out.println("\n2. Топ-3 самых популярных товаров:");
            System.out.println("-".repeat(80));
            String query2 = """
                SELECT 
                    p.description AS product_name,
                    p.category,
                    SUM(o.quantity) AS total_sold,
                    COUNT(o.id) AS order_count,
                    SUM(o.total_amount) AS total_revenue
                FROM product p
                JOIN orders o ON p.id = o.product_id
                GROUP BY p.id, p.description, p.category
                ORDER BY total_sold DESC
                LIMIT 3
                """;
            executeAndPrintQuery(query2);

            // Запрос 3: Клиенты с количеством заказов и общей суммой покупок
            System.out.println("\n3. Клиенты с статистикой покупок:");
            System.out.println("-".repeat(80));
            String query3 = """
                SELECT 
                    c.id,
                    c.first_name || ' ' || c.last_name AS customer_name,
                    c.email,
                    COUNT(o.id) AS total_orders,
                    COALESCE(SUM(o.total_amount), 0) AS total_spent,
                    AVG(o.total_amount) AS avg_order_value
                FROM customer c
                LEFT JOIN orders o ON c.id = o.customer_id
                GROUP BY c.id, c.first_name, c.last_name, c.email
                ORDER BY total_spent DESC
                """;
            executeAndPrintQuery(query3);

            // Запрос 4: Товары с низким остатком на складе
            System.out.println("\n4. Товары с низким остатком на складе (< 20):");
            System.out.println("-".repeat(80));
            String query4 = """
                SELECT 
                    p.description,
                    p.category,
                    p.price,
                    p.quantity AS current_stock,
                    (SELECT SUM(quantity) FROM orders WHERE product_id = p.id) AS total_sold
                FROM product p
                WHERE p.quantity < 20
                ORDER BY p.quantity ASC
                """;
            executeAndPrintQuery(query4);

            // Запрос 5: Ежемесячная статистика продаж
            System.out.println("\n5. Ежемесячная статистика продаж:");
            System.out.println("-".repeat(80));
            String query5 = """
                SELECT 
                    TO_CHAR(order_date, 'YYYY-MM') AS month,
                    COUNT(*) AS orders_count,
                    SUM(total_amount) AS monthly_revenue,
                    AVG(total_amount) AS avg_order_value,
                    SUM(quantity) AS total_items_sold
                FROM orders
                GROUP BY TO_CHAR(order_date, 'YYYY-MM')
                ORDER BY month DESC
                """;
            executeAndPrintQuery(query5);

            // 3 ЗАПРОСА НА ИЗМЕНЕНИЕ
            System.out.println("\n Запросы на изменение:");
            System.out.println("=".repeat(80));

            // Запрос 6: Обновление цены товаров в категории Smartphones
            System.out.println("\n6. Обновление цен на смартфоны (+10%):");
            System.out.println("-".repeat(80));
            String query6 = "UPDATE product SET price = price * 1.1 WHERE category = 'Smartphones'";
            executeUpdateQuery(query6);

            // Запрос 7: Обновление количества на складе после продажи
            System.out.println("\n7. Обновление количества товара после продажи:");
            System.out.println("-".repeat(80));
            String query7 = "UPDATE product SET quantity = quantity - 2 WHERE id = 1 AND quantity >= 2";
            executeUpdateQuery(query7);

            // Запрос 8: Обновление статуса заказа
            System.out.println("\n8. Обновление статуса заказов на 'Доставлен':");
            System.out.println("-".repeat(80));
            String query8 = """
                UPDATE orders 
                SET status_id = (SELECT id FROM order_status WHERE status_name = 'Delivered')
                WHERE status_id = (SELECT id FROM order_status WHERE status_name = 'Shipped')
                AND order_date < CURRENT_DATE - INTERVAL '2 days'
                """;
            executeUpdateQuery(query8);

            // 2 ЗАПРОСА НА УДАЛЕНИЕ
            System.out.println("\n🗑 Запросы на удаление:");
            System.out.println("=".repeat(80));

            // Запрос 9: Удаление клиентов без заказов
            System.out.println("\n9. Удаление клиентов без заказов:");
            System.out.println("-".repeat(80));
            String query9 = "DELETE FROM customer WHERE id NOT IN (SELECT DISTINCT customer_id FROM orders)";
            executeDeleteQuery(query9);

            // Запрос 10: Удаление отмененных заказов старше 30 дней
            System.out.println("\n10. Удаление отмененных заказов старше 30 дней:");
            System.out.println("-".repeat(80));
            String query10 = """
                DELETE FROM orders 
                WHERE status_id = (SELECT id FROM order_status WHERE status_name = 'Cancelled')
                AND order_date < CURRENT_DATE - INTERVAL '30 days'
                """;
            executeDeleteQuery(query10);

        } catch (SQLException e) {
            System.err.println(" Ошибка выполнения тестовых запросов: " + e.getMessage());
        }
    }

    private void executeAndPrintQuery(String query) throws SQLException {
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            // Вывод заголовков
            System.out.printf("%-3s ", "#");
            for (int i = 1; i <= columnCount; i++) {
                String columnName = metaData.getColumnName(i);
                System.out.printf("%-20s ", shortenString(columnName, 20));
            }
            System.out.println();

            System.out.println("-".repeat(25 * columnCount));

            // Вывод данных
            int rowNum = 1;
            while (rs.next()) {
                System.out.printf("%-3d ", rowNum++);
                for (int i = 1; i <= columnCount; i++) {
                    Object value = rs.getObject(i);
                    String valueStr = (value != null) ? value.toString() : "NULL";
                    System.out.printf("%-20s ", shortenString(valueStr, 20));
                }
                System.out.println();
            }

            System.out.println("Всего строк: " + (rowNum - 1));
        }
    }

    private void executeUpdateQuery(String query) throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            int rowsAffected = stmt.executeUpdate(query);
            System.out.println(" Затронуто строк: " + rowsAffected);
        }
    }

    private void executeDeleteQuery(String query) throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            int rowsAffected = stmt.executeUpdate(query);
            System.out.println(" Удалено строк: " + rowsAffected);
        }
    }

    private void insertNewProduct() throws SQLException {
        String sql = "INSERT INTO product (description, price, quantity, category) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "Google Pixel 7 Pro");
            stmt.setBigDecimal(2, new java.math.BigDecimal("899.99"));
            stmt.setInt(3, 15);
            stmt.setString(4, "Smartphones");

            int rows = stmt.executeUpdate();
            System.out.println(" Добавлен новый товар: Google Pixel 7 Pro");
        }
    }

    private int insertNewCustomer() throws SQLException {
        String sql = "INSERT INTO customer (first_name, last_name, phone, email) VALUES (?, ?, ?, ?) RETURNING id";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "Тест");
            stmt.setString(2, "Пользователь");
            stmt.setString(3, "+79160000000");
            stmt.setString(4, "test.user@mail.ru");

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int id = rs.getInt(1);
                System.out.println(" Добавлен новый клиент с ID: " + id);
                return id;
            }
            throw new SQLException("Не удалось получить ID клиента");
        }
    }

    private void createOrder(int customerId) throws SQLException {
        String checkProductSQL = "SELECT id FROM product WHERE description LIKE '%iPhone%' LIMIT 1";
        int productId = 1;

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(checkProductSQL)) {
            if (rs.next()) {
                productId = rs.getInt("id");
            }
        }

        String sql = "INSERT INTO orders (product_id, customer_id, quantity, status_id, total_amount) " +
                "VALUES (?, ?, ?, (SELECT id FROM order_status WHERE status_name = 'Pending'), ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            stmt.setInt(2, customerId);
            stmt.setInt(3, 2);
            stmt.setBigDecimal(4, new java.math.BigDecimal("1999.98"));

            int rows = stmt.executeUpdate();
            System.out.println(" Создан новый заказ для клиента ID: " + customerId + ", товар ID: " + productId);
        }
    }

    private void readRecentOrders() throws SQLException {
        String sql = """
            SELECT 
                o.id as order_id,
                o.order_date,
                c.first_name || ' ' || c.last_name as customer_name,
                p.description as product_name,
                o.quantity,
                o.total_amount,
                os.status_name
            FROM orders o
            JOIN customer c ON o.customer_id = c.id
            JOIN product p ON o.product_id = p.id
            JOIN order_status os ON o.status_id = os.id
            ORDER BY o.order_date DESC
            LIMIT 5
            """;

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n Последние 5 заказов:");
            System.out.println("=".repeat(100));
            System.out.printf("%-8s %-12s %-20s %-25s %-6s %-10s %-12s%n",
                    "IDЗаказа", "Дата", "Клиент", "Товар", "Кол-во", "Сумма", "Статус");
            System.out.println("=".repeat(100));

            int count = 0;
            while (rs.next()) {
                count++;
                System.out.printf("%-8d %-12s %-20s %-25s %-6d %-10.2f %-12s%n",
                        rs.getInt("order_id"),
                        rs.getTimestamp("order_date").toLocalDateTime().toLocalDate(),
                        shortenString(rs.getString("customer_name"), 18),
                        shortenString(rs.getString("product_name"), 23),
                        rs.getInt("quantity"),
                        rs.getBigDecimal("total_amount"),
                        rs.getString("status_name"));
            }

            if (count == 0) {
                System.out.println("Заказы не найдены в базе данных");
            }
            System.out.println("=".repeat(100));
        }
    }

    private String shortenString(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private void updateProduct() throws SQLException {
        String sql = "UPDATE product SET price = price * 1.05, quantity = quantity + 5 WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, 1);
            int rows = stmt.executeUpdate();
            System.out.println(" Обновлена цена (+5%) и количество (+5) для товара ID 1");
        }
    }

    private void deleteTestData() throws SQLException {
        String deleteOrdersSQL = "DELETE FROM orders WHERE customer_id IN (SELECT id FROM customer WHERE email = 'test.user@mail.ru')";
        String deleteCustomerSQL = "DELETE FROM customer WHERE email = 'test.user@mail.ru'";
        String deleteTestProductSQL = "DELETE FROM product WHERE description = 'Google Pixel 7 Pro'";

        try (Statement stmt = connection.createStatement()) {
            int orderRows = stmt.executeUpdate(deleteOrdersSQL);
            int customerRows = stmt.executeUpdate(deleteCustomerSQL);
            int productRows = stmt.executeUpdate(deleteTestProductSQL);

            System.out.println(" Удалены тестовые данные: " +
                    orderRows + " заказов, " +
                    customerRows + " клиентов, " +
                    productRows + " товаров");
        }
    }

    private void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println(" Подключение к базе данных закрыто.");
            } catch (SQLException e) {
                System.err.println(" Ошибка закрытия подключения: " + e.getMessage());
            }
        }
    }
}
