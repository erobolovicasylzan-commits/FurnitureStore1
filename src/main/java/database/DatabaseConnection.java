package com.furniturestore.database;

import com.furniturestore.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseConnection {
    private Connection connection;

    public DatabaseConnection() {
        connectToPostgreSQL();
    }

    private void connectToPostgreSQL() {
        try {
            String url = "jdbc:postgresql://localhost:5432/furniture_store";
            String user = "postgres";
            String password = "1234";

            System.out.println("Подключаюсь к PostgreSQL...");
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Подключение к PostgreSQL успешно");

        } catch (SQLException e) {
            System.err.println("❌ Ошибка PostgreSQL: " + e.getMessage());
            throw new RuntimeException("Не удалось подключиться к БД. Проверь:");
        }
    }

    // Аутентификация пользователя
    public User authenticate(String username, String password) {
        String sql = "SELECT id, username, full_name, role FROM users WHERE username = ? AND password = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setFullName(rs.getString("full_name"));
                user.setRole(User.Role.valueOf(rs.getString("role")));
                return user;
            }
        } catch (SQLException e) {
            System.err.println("Ошибка аутентификации: " + e.getMessage());
        }
        return null;
    }

    // Получение ВСЕХ товаров из БД
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY id";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("product_name");
                double price = rs.getDouble("price");
                String country = rs.getString("manufacturer_country");
                String category = rs.getString("category");

                Product product = createProductFromDB(id, name, price, country, category);
                if (product != null) {
                    products.add(product);
                }
            }

        } catch (SQLException e) {
            System.err.println("Ошибка получения товаров: " + e.getMessage());
            e.printStackTrace();
        }
        return products;
    }

    // Создание объекта товара с доп. данными из специфичных таблиц
    private Product createProductFromDB(int id, String name, double price, String country, String category) {
        if (category == null) {
            return createBasicProduct(id, name, price, country);
        }

        try {
            String normalizedCategory = category.trim().toUpperCase();
            Product.Category productCategory = Product.Category.valueOf(normalizedCategory);
            Product product = null;

            switch (productCategory) {
                case LIVING_ROOM:
                    product = getLivingRoomFurniture(id, name, price, country);
                    break;
                case KITCHEN:
                    product = getKitchenFurniture(id, name, price, country);
                    break;
                case BATHROOM:
                    product = getBathroomFurniture(id, name, price, country);
                    break;
            }

            if (product == null) {
                product = createBasicProduct(id, name, price, country);
                product.setCategory(productCategory);
            }

            return product;

        } catch (IllegalArgumentException e) {
            return createBasicProduct(id, name, price, country);
        } catch (SQLException e) {
            return createBasicProduct(id, name, price, country);
        }
    }

    // Создание базового продукта
    private Product createBasicProduct(int id, String name, double price, String country) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setPrice(price);
        product.setManufacturerCountry(country);
        return product;
    }

    private LivingRoomFurniture getLivingRoomFurniture(int productId, String name, double price, String country)
            throws SQLException {
        String sql = "SELECT furniture_type, manufacturer FROM living_room_furniture WHERE product_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                LivingRoomFurniture furniture = new LivingRoomFurniture();
                furniture.setId(productId);
                furniture.setName(name);
                furniture.setPrice(price);
                furniture.setManufacturerCountry(country);
                furniture.setFurnitureType(rs.getString("furniture_type"));
                furniture.setManufacturer(rs.getString("manufacturer"));
                furniture.setCategory(Product.Category.LIVING_ROOM);
                return furniture;
            }
        }
        return null;
    }

    private KitchenFurniture getKitchenFurniture(int productId, String name, double price, String country)
            throws SQLException {
        String sql = "SELECT length, height, width, material FROM kitchen_furniture WHERE product_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                KitchenFurniture furniture = new KitchenFurniture();
                furniture.setId(productId);
                furniture.setName(name);
                furniture.setPrice(price);
                furniture.setManufacturerCountry(country);
                furniture.setLength(rs.getDouble("length"));
                furniture.setHeight(rs.getDouble("height"));
                furniture.setWidth(rs.getDouble("width"));
                furniture.setMaterial(rs.getString("material"));
                furniture.setCategory(Product.Category.KITCHEN);
                return furniture;
            }
        }
        return null;
    }

    private BathroomFurniture getBathroomFurniture(int productId, String name, double price, String country)
            throws SQLException {
        String sql = "SELECT water_resistant FROM bathroom_furniture WHERE product_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                BathroomFurniture furniture = new BathroomFurniture();
                furniture.setId(productId);
                furniture.setName(name);
                furniture.setPrice(price);
                furniture.setManufacturerCountry(country);
                furniture.setWaterResistant(rs.getBoolean("water_resistant"));
                furniture.setCategory(Product.Category.BATHROOM);
                return furniture;
            }
        }
        return null;
    }

    // Добавление нового товара в БД
    public boolean addProduct(Product product) {
        try {
            connection.setAutoCommit(false);

            String productSql = "INSERT INTO products (product_name, price, manufacturer_country, category) " +
                    "VALUES (?, ?, ?, ?) RETURNING id";

            PreparedStatement productStmt = connection.prepareStatement(productSql);
            productStmt.setString(1, product.getName());
            productStmt.setDouble(2, product.getPrice());
            productStmt.setString(3, product.getManufacturerCountry());
            productStmt.setString(4, product.getCategory().name());

            ResultSet rs = productStmt.executeQuery();
            if (!rs.next()) {
                connection.rollback();
                return false;
            }
            int productId = rs.getInt("id");

            switch (product.getCategory()) {
                case LIVING_ROOM:
                    addLivingRoomFurniture((LivingRoomFurniture) product, productId);
                    break;
                case KITCHEN:
                    addKitchenFurniture((KitchenFurniture) product, productId);
                    break;
                case BATHROOM:
                    addBathroomFurniture((BathroomFurniture) product, productId);
                    break;
            }

            connection.commit();
            return true;

        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Ошибка добавления товара: " + e.getMessage());
            return false;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // УДАЛЕНИЕ ТОВАРА ИЗ БД
    public boolean deleteProduct(int productId) {
        try {
            connection.setAutoCommit(false);

            // Удаляем из связанных таблиц
            String[] relatedTables = {
                    "living_room_furniture",
                    "kitchen_furniture",
                    "bathroom_furniture",
                    "sales"
            };

            for (String table : relatedTables) {
                try {
                    String sql = "DELETE FROM " + table + " WHERE product_id = ?";
                    PreparedStatement stmt = connection.prepareStatement(sql);
                    stmt.setInt(1, productId);
                    stmt.executeUpdate();
                } catch (SQLException e) {
                    // Если таблицы нет или нет записи - пропускаем
                }
            }

            // Удаляем из основной таблицы products
            String deleteSql = "DELETE FROM products WHERE id = ?";
            PreparedStatement deleteStmt = connection.prepareStatement(deleteSql);
            deleteStmt.setInt(1, productId);
            int rowsDeleted = deleteStmt.executeUpdate();

            connection.commit();
            return rowsDeleted > 0;

        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Ошибка удаления товара: " + e.getMessage());
            return false;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void addLivingRoomFurniture(LivingRoomFurniture furniture, int productId) throws SQLException {
        String sql = "INSERT INTO living_room_furniture (product_id, furniture_type, manufacturer) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            stmt.setString(2, furniture.getFurnitureType());
            stmt.setString(3, furniture.getManufacturer());
            stmt.executeUpdate();
        }
    }

    private void addKitchenFurniture(KitchenFurniture furniture, int productId) throws SQLException {
        String sql = "INSERT INTO kitchen_furniture (product_id, length, height, width, material) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            stmt.setDouble(2, furniture.getLength());
            stmt.setDouble(3, furniture.getHeight());
            stmt.setDouble(4, furniture.getWidth());
            stmt.setString(5, furniture.getMaterial());
            stmt.executeUpdate();
        }
    }

    private void addBathroomFurniture(BathroomFurniture furniture, int productId) throws SQLException {
        String sql = "INSERT INTO bathroom_furniture (product_id, water_resistant) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            stmt.setBoolean(2, furniture.isWaterResistant());
            stmt.executeUpdate();
        }
    }

    // Получение статистики продаж из БД
    public List<InternetStore> getSalesStatistics() {
        List<InternetStore> sales = new ArrayList<>();

        String sql = "SELECT " +
                "p.product_name, " +
                "p.manufacturer_country, " +
                "s.payment_method, " +
                "s.amount, " +
                "s.sale_date, " +
                "u.full_name " +
                "FROM sales s " +
                "JOIN products p ON s.product_id = p.id " +
                "JOIN users u ON s.user_id = u.id " +
                "ORDER BY s.sale_date DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                InternetStore sale = new InternetStore(
                        "Интернет-магазин мебели",
                        rs.getString("product_name"),
                        rs.getString("manufacturer_country"),
                        rs.getString("payment_method"),
                        rs.getDouble("amount"),
                        rs.getDate("sale_date"),
                        rs.getString("full_name")
                );
                sales.add(sale);
            }

        } catch (SQLException e) {
            System.err.println("Ошибка получения статистики: " + e.getMessage());
        }

        return sales;
    }

    // Добавление продажи в БД
    public boolean addSale(int productId, int userId, String paymentMethod, double amount) {
        String sql = "INSERT INTO sales (product_id, user_id, payment_method, amount, sale_date) " +
                "VALUES (?, ?, ?, ?, CURRENT_DATE)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            stmt.setInt(2, userId);
            stmt.setString(3, paymentMethod);
            stmt.setDouble(4, amount);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Ошибка добавления продажи: " + e.getMessage());
            return false;
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Ошибка закрытия соединения: " + e.getMessage());
        }
    }
}