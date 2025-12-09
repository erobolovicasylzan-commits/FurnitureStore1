package com.furniturestore.gui;

import com.furniturestore.database.DatabaseConnection;
import com.furniturestore.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserFrame extends JFrame {
    private final User currentUser;
    private final DatabaseConnection db;
    private JTable productsTable;
    private DefaultTableModel tableModel;

    public UserFrame(User user, DatabaseConnection db) {
        this.currentUser = user;
        this.db = db;

        setTitle("Интернет-магазин мебели - " + user.getFullName());
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadProducts();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel welcomePanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel(
                "<html><h2>Добро пожаловать, " + currentUser.getFullName() + "!</h2>" +
                        "<p>Вы вошли как покупатель</p></html>",
                SwingConstants.CENTER
        );
        welcomePanel.add(welcomeLabel, BorderLayout.CENTER);

        String[] columns = {"ID", "Название", "Цена", "Страна", "Категория", "Характеристики"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productsTable = new JTable(tableModel);
        productsTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(productsTable);

        JPanel purchasePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton buyButton = new JButton("Купить товар");
        JButton refreshButton = new JButton("Обновить список");
        JButton logoutButton = new JButton("Выйти");

        buyButton.addActionListener(e -> buyProduct());
        refreshButton.addActionListener(e -> loadProducts());
        logoutButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        purchasePanel.add(buyButton);
        purchasePanel.add(refreshButton);
        purchasePanel.add(logoutButton);

        mainPanel.add(welcomePanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(purchasePanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadProducts() {
        tableModel.setRowCount(0);
        List<Product> products = db.getAllProducts();

        for (Product product : products) {
            if (product == null || product.getCategory() == null) {
                continue;
            }

            String details = "";
            if (product instanceof LivingRoomFurniture) {
                LivingRoomFurniture furniture = (LivingRoomFurniture) product;
                details = (furniture.getFurnitureType() != null ? furniture.getFurnitureType() : "") + ", " +
                        (furniture.getManufacturer() != null ? furniture.getManufacturer() : "");
            } else if (product instanceof KitchenFurniture) {
                KitchenFurniture furniture = (KitchenFurniture) product;
                details = (furniture.getMaterial() != null ? furniture.getMaterial() : "") + ", " +
                        furniture.getLength() + "x" + furniture.getHeight() + "x" + furniture.getWidth() + " см";
            } else if (product instanceof BathroomFurniture) {
                BathroomFurniture furniture = (BathroomFurniture) product;
                details = furniture.isWaterResistant() ? "Водостойкий" : "Не водостойкий";
            }

            tableModel.addRow(new Object[]{
                    product.getId(),
                    product.getName() != null ? product.getName() : "",
                    String.format("%.2f руб.", product.getPrice()),
                    product.getManufacturerCountry() != null ? product.getManufacturerCountry() : "",
                    product.getCategory().toString(),
                    details
            });
        }
    }

    private void buyProduct() {
        System.out.println("DEBUG: Нажата кнопка 'Купить товар'");

        int selectedRow = productsTable.getSelectedRow();
        System.out.println("DEBUG: Выбранная строка: " + selectedRow);

        if (selectedRow == -1) {
            System.out.println("DEBUG: Строка не выбрана, показываю сообщение");
            JOptionPane.showMessageDialog(this, "Выберите товар для покупки!\n(кликните на строку в таблице)",
                    "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Получаем ID товара
            Object idObj = tableModel.getValueAt(selectedRow, 0);
            int productId;
            if (idObj instanceof Integer) {
                productId = (Integer) idObj;
            } else if (idObj instanceof String) {
                productId = Integer.parseInt((String) idObj);
            } else {
                System.err.println("ERROR: Неверный формат ID: " + idObj);
                return;
            }

            String productName = (String) tableModel.getValueAt(selectedRow, 1);

            // Получаем цену и убираем " руб."
            String priceStr = (String) tableModel.getValueAt(selectedRow, 2);
            System.out.println("DEBUG: priceStr исходная = '" + priceStr + "'");

            // Чистим строку
            priceStr = priceStr.replace(" руб.", "").replace(" ", "").replace(",", ".");
            System.out.println("DEBUG: priceStr очищенная = '" + priceStr + "'");

            double price = Double.parseDouble(priceStr);
            System.out.println("DEBUG: Товар для покупки - id=" + productId +
                    ", name='" + productName + "', price=" + price);

            // Выбор способа оплаты
            String[] paymentMethods = {"Карта", "Наличные", "Онлайн-перевод"};
            String paymentMethod = (String) JOptionPane.showInputDialog(
                    this,
                    "Товар: " + productName + "\nЦена: " + String.format("%.2f руб.", price) +
                            "\n\nВыберите способ оплаты:",
                    "Оформление покупки",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    paymentMethods,
                    paymentMethods[0]
            );

            if (paymentMethod != null) {
                System.out.println("DEBUG: Выбран способ оплаты: " + paymentMethod);

                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Подтвердить покупку?\n\n" +
                                "Товар: " + productName + "\n" +
                                "Цена: " + String.format("%.2f руб.", price) + "\n" +
                                "Оплата: " + paymentMethod,
                        "Подтверждение покупки",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if (confirm == JOptionPane.YES_OPTION) {
                    System.out.println("DEBUG: Пользователь подтвердил покупку");
                    System.out.println("DEBUG: Параметры для addSale: productId=" + productId +
                            ", userId=" + currentUser.getId() +
                            ", paymentMethod=" + paymentMethod +
                            ", amount=" + price);

                    if (db.addSale(productId, currentUser.getId(), paymentMethod, price)) {
                        System.out.println("DEBUG: Покупка успешно добавлена в БД");
                        JOptionPane.showMessageDialog(this,
                                "Покупка успешно оформлена!\nСпасибо за заказ!",
                                "Успех", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        System.err.println("ERROR: Ошибка при добавлении продажи в БД");
                        JOptionPane.showMessageDialog(this,
                                "Ошибка при оформлении покупки!\nПроверьте соединение с БД.",
                                "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    System.out.println("DEBUG: Пользователь отменил покупку");
                }
            } else {
                System.out.println("DEBUG: Пользователь отменил выбор способа оплаты");
            }

        } catch (NumberFormatException e) {
            System.err.println("ERROR: Ошибка преобразования числа: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Ошибка формата цены!\nПожалуйста, сообщите администратору.",
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("ERROR: Неизвестная ошибка: " + e.getMessage());
            JOptionPane.showMessageDialog(this,
                    "Произошла ошибка: " + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}