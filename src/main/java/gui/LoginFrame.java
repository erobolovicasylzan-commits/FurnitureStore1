package com.furniturestore.gui;  // Убедитесь, что это правильный пакет

import com.furniturestore.database.DatabaseConnection;
import com.furniturestore.model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {
    // Объявляем поля как переменные класса
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel titleLabel;

    public LoginFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Вход в систему - Мебельный магазин");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Панель с GridBagLayout для центрирования
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Заголовок
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        titleLabel = new JLabel("<html><h2>Вход в систему</h2></html>", SwingConstants.CENTER);
        mainPanel.add(titleLabel, gbc);

        // Поле логина
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Логин:"), gbc);

        gbc.gridx = 1;
        usernameField = new JTextField(15);
        mainPanel.add(usernameField, gbc);

        // Поле пароля
        gbc.gridy = 2;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Пароль:"), gbc);

        gbc.gridx = 1;
        passwordField = new JPasswordField(15);
        mainPanel.add(passwordField, gbc);

        // Кнопка входа
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        loginButton = new JButton("Войти");
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
        mainPanel.add(loginButton, gbc);

        add(mainPanel);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Заполните все поля!",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // СОЗДАЕМ подключение к БД
        DatabaseConnection db = new DatabaseConnection();
        User user = db.authenticate(username, password);

        if (user != null) {
            if (user.isAdmin()) {
                new AdminFrame(user, db).setVisible(true);
            } else {
                new UserFrame(user, db).setVisible(true);
            }
            this.dispose();  // Закрываем окно логина
        } else {
            JOptionPane.showMessageDialog(this,
                    "Неверный логин или пароль!",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Установка Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
}