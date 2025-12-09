package com.furniturestore.gui;

import com.furniturestore.database.DatabaseConnection;
import com.furniturestore.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminFrame extends JFrame {
    private final User currentUser;
    private final DatabaseConnection db;
    private JTable productsTable;
    private DefaultTableModel tableModel;

    public AdminFrame(User user, DatabaseConnection db) {
        this.currentUser = user;
        this.db = db;

        setTitle("Админ-панель - Интернет-магазин мебели");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadProducts();
    }

    private void initComponents() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        fileMenu.add(exitItem);

        JMenu productsMenu = new JMenu("Товары");
        JMenuItem refreshItem = new JMenuItem("Обновить список");
        JMenuItem addItem = new JMenuItem("Добавить товар");
        JMenuItem deleteItem = new JMenuItem("Удалить товар");

        refreshItem.addActionListener(e -> loadProducts());
        addItem.addActionListener(e -> showAddProductDialog());
        deleteItem.addActionListener(e -> deleteSelectedProduct()); // ДОБАВЛЕНО

        productsMenu.add(refreshItem);
        productsMenu.add(addItem);
        productsMenu.add(deleteItem);

        JMenu salesMenu = new JMenu("Продажи");
        JMenuItem statsItem = new JMenuItem("Статистика продаж");
        statsItem.addActionListener(e -> showSalesStatistics());
        salesMenu.add(statsItem);

        menuBar.add(fileMenu);
        menuBar.add(productsMenu);
        menuBar.add(salesMenu);
        setJMenuBar(menuBar);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel welcomePanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel(
                "<html><h2>Администратор: " + currentUser.getFullName() + "</h2></html>",
                SwingConstants.CENTER
        );
        welcomePanel.add(welcomeLabel, BorderLayout.CENTER);

        String[] columns = {"ID", "Название", "Цена", "Страна", "Категория", "Детали"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productsTable = new JTable(tableModel);
        productsTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(productsTable);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton addButton = new JButton("Добавить товар");
        JButton deleteButton = new JButton("Удалить товар"); // ДОБАВЛЕНО
        JButton refreshButton = new JButton("Обновить");
        JButton statsButton = new JButton("Статистика продаж");
        JButton logoutButton = new JButton("Выйти");

        addButton.addActionListener(e -> showAddProductDialog());
        deleteButton.addActionListener(e -> deleteSelectedProduct()); // ДОБАВЛЕНО
        refreshButton.addActionListener(e -> loadProducts());
        statsButton.addActionListener(e -> showSalesStatistics());
        logoutButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton); // ДОБАВЛЕНО
        buttonPanel.add(refreshButton);
        buttonPanel.add(statsButton);
        buttonPanel.add(logoutButton);

        mainPanel.add(welcomePanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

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
                details = "Тип: " + (furniture.getFurnitureType() != null ? furniture.getFurnitureType() : "") +
                        ", Произв.: " + (furniture.getManufacturer() != null ? furniture.getManufacturer() : "");
            } else if (product instanceof KitchenFurniture) {
                KitchenFurniture furniture = (KitchenFurniture) product;
                details = "Размер: " + furniture.getLength() + "x" + furniture.getHeight() + "x" + furniture.getWidth() +
                        ", Мат.: " + (furniture.getMaterial() != null ? furniture.getMaterial() : "");
            } else if (product instanceof BathroomFurniture) {
                BathroomFurniture furniture = (BathroomFurniture) product;
                details = "Водостойкий: " + (furniture.isWaterResistant() ? "Да" : "Нет");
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

    // ДОБАВЛЕН МЕТОД ДЛЯ УДАЛЕНИЯ ТОВАРА
    private void deleteSelectedProduct() {
        int selectedRow = productsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите товар для удаления!",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Получаем ID товара из таблицы
        Object idValue = tableModel.getValueAt(selectedRow, 0);
        if (idValue == null) {
            JOptionPane.showMessageDialog(this,
                    "Не удалось получить ID товара!",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int productId;
        try {
            productId = Integer.parseInt(idValue.toString());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Некорректный ID товара!",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String productName = (String) tableModel.getValueAt(selectedRow, 1);

        // Подтверждение удаления
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Вы уверены, что хотите удалить товар?\n\n" +
                        "ID: " + productId + "\n" +
                        "Название: " + productName,
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            // Вызываем метод удаления из DatabaseConnection
            if (db.deleteProduct(productId)) {
                JOptionPane.showMessageDialog(this,
                        "Товар успешно удален!",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
                // Обновляем таблицу
                loadProducts();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Ошибка при удалении товара!",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showAddProductDialog() {
        JDialog dialog = new JDialog(this, "Добавить товар", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Категория:"), gbc);

        JComboBox<String> categoryCombo = new JComboBox<>(new String[]{
                "LIVING_ROOM", "KITCHEN", "BATHROOM"
        });
        gbc.gridx = 1;
        panel.add(categoryCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Название:"), gbc);

        JTextField nameField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Цена:"), gbc);

        JTextField priceField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(priceField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Страна:"), gbc);

        JTextField countryField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(countryField, gbc);

        JPanel extraPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbcExtra = new GridBagConstraints();
        gbcExtra.insets = new Insets(5, 5, 5, 5);
        gbcExtra.fill = GridBagConstraints.HORIZONTAL;

        JTextField typeField = new JTextField(20);
        JTextField manufacturerField = new JTextField(20);
        JTextField lengthField = new JTextField(20);
        JTextField heightField = new JTextField(20);
        JTextField widthField = new JTextField(20);
        JTextField materialField = new JTextField(20);
        JCheckBox waterResistantCheck = new JCheckBox("Водостойкий");

        categoryCombo.addActionListener(e -> {
            extraPanel.removeAll();
            String category = (String) categoryCombo.getSelectedItem();

            if ("LIVING_ROOM".equals(category)) {
                gbcExtra.gridx = 0; gbcExtra.gridy = 0;
                extraPanel.add(new JLabel("Тип мебели:"), gbcExtra);
                gbcExtra.gridx = 1;
                extraPanel.add(typeField, gbcExtra);

                gbcExtra.gridx = 0; gbcExtra.gridy = 1;
                extraPanel.add(new JLabel("Производитель:"), gbcExtra);
                gbcExtra.gridx = 1;
                extraPanel.add(manufacturerField, gbcExtra);
            } else if ("KITCHEN".equals(category)) {
                gbcExtra.gridx = 0; gbcExtra.gridy = 0;
                extraPanel.add(new JLabel("Длина (см):"), gbcExtra);
                gbcExtra.gridx = 1;
                extraPanel.add(lengthField, gbcExtra);

                gbcExtra.gridx = 0; gbcExtra.gridy = 1;
                extraPanel.add(new JLabel("Высота (см):"), gbcExtra);
                gbcExtra.gridx = 1;
                extraPanel.add(heightField, gbcExtra);

                gbcExtra.gridx = 0; gbcExtra.gridy = 2;
                extraPanel.add(new JLabel("Ширина (см):"), gbcExtra);
                gbcExtra.gridx = 1;
                extraPanel.add(widthField, gbcExtra);

                gbcExtra.gridx = 0; gbcExtra.gridy = 3;
                extraPanel.add(new JLabel("Материал:"), gbcExtra);
                gbcExtra.gridx = 1;
                extraPanel.add(materialField, gbcExtra);
            } else if ("BATHROOM".equals(category)) {
                gbcExtra.gridx = 0; gbcExtra.gridy = 0;
                extraPanel.add(waterResistantCheck, gbcExtra);
            }
            extraPanel.revalidate();
            extraPanel.repaint();
        });

        categoryCombo.setSelectedIndex(0);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(new JLabel("Дополнительные параметры:"), gbc);

        gbc.gridy = 5;
        panel.add(extraPanel, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("Сохранить");
        JButton cancelButton = new JButton("Отмена");

        saveButton.addActionListener(e -> {
            try {
                String category = (String) categoryCombo.getSelectedItem();
                String name = nameField.getText().trim();
                double price = Double.parseDouble(priceField.getText());
                String country = countryField.getText().trim();

                Product product = null;

                if ("LIVING_ROOM".equals(category)) {
                    product = new LivingRoomFurniture(name, price, country,
                            typeField.getText().trim(), manufacturerField.getText().trim());
                } else if ("KITCHEN".equals(category)) {
                    double length = Double.parseDouble(lengthField.getText());
                    double height = Double.parseDouble(heightField.getText());
                    double width = Double.parseDouble(widthField.getText());
                    product = new KitchenFurniture(name, price, country,
                            length, height, width, materialField.getText().trim());
                } else if ("BATHROOM".equals(category)) {
                    product = new BathroomFurniture(name, price, country,
                            waterResistantCheck.isSelected());
                }

                if (db.addProduct(product)) {
                    JOptionPane.showMessageDialog(dialog, "Товар успешно добавлен!");
                    loadProducts();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Ошибка при добавлении товара!",
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Некорректные числовые значения!",
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Ошибка: " + ex.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        gbc.gridy = 6;
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showSalesStatistics() {
        List<InternetStore> sales = db.getSalesStatistics();

        JDialog dialog = new JDialog(this, "Статистика продаж", true);
        dialog.setSize(800, 400);
        dialog.setLocationRelativeTo(this);

        String[] columns = {"Магазин", "Товар", "Страна", "Оплата", "Сумма", "Дата", "Покупатель"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (InternetStore sale : sales) {
            model.addRow(new Object[]{
                    sale.getStoreName(),
                    sale.getProductName(),
                    sale.getManufacturerCountry(),
                    sale.getPaymentMethod(),
                    String.format("%.2f руб.", sale.getPurchaseAmount()),
                    sale.getSaleDate(),
                    sale.getCustomerFullName()
            });
        }

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        dialog.add(scrollPane);
        dialog.setVisible(true);
    }
}