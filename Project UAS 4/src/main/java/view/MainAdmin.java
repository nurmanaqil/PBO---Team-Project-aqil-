package view;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;

import controller.DatabaseManager;
import model.User;
import model.UserRole;

public class MainAdmin {
    public static void main(String[] args) {
        try {
            FlatLightLaf.setup();
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);
        } catch (Exception e) {
            e.printStackTrace();
        }

        DatabaseManager.initialize();

        SwingUtilities.invokeLater(() -> {
            // Direct login as admin (hardcoded for .exe)
            User admin = DatabaseManager.authenticateUser("admin", "admin123");
            
            if (admin != null && admin.getRole() == UserRole.ADMIN) {
                AdminFrame frame = new AdminFrame(admin);
                frame.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(null,
                    "Default admin account not found! Please use LoginFrame.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}