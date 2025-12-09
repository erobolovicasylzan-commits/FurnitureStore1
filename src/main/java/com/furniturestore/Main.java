package com.furniturestore;

import com.furniturestore.gui.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Запускаем графический интерфейс
        SwingUtilities.invokeLater(() -> {
            try {
                // Устанавливаем системный Look and Feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

                // Показываем окно входа
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Ошибка запуска приложения: " + e.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}