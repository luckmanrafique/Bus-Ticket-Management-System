package com.busticket;

import config.DatabaseSetup;
import dao.UserDAO;
import ui.LoginFrame;
import util.UIFont;

import java.sql.DriverManager;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            UIFont.apply();

            if (DriverManager.drivers().noneMatch(d -> d.getClass().getName().contains("mysql"))) {
                error("MySQL driver not found.\n\nPut mysql-connector-j-8.3.0.jar in the \"lib\" folder"
                        + " next to this program, then start it again.");
                return;
            }
            try {
                DatabaseSetup.initialize();
                if (!DatabaseSetup.hasAdmin() && !createFirstAdmin()) {
                    return;
                }
            } catch (Exception e) {
                e.printStackTrace();
                error("Cannot connect to the database.\n\nStart MySQL (for example in XAMPP) and try again."
                        + "\n\n" + e.getMessage());
                return;
            }
            new LoginFrame().setVisible(true);
        });
    }

    private static boolean createFirstAdmin() {
        JTextField username = new JTextField();
        JTextField fullName = new JTextField();
        JPasswordField password = new JPasswordField();
        UserDAO userDAO = new UserDAO();
        Object[] fields = {
                "No administrator exists yet. Create one to continue.",
                "Username:", username,
                "Full name:", fullName,
                "Password (at least 8 characters):", password
        };
        while (JOptionPane.showConfirmDialog(null, fields, "Create Admin Account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String user = username.getText().trim();
            String name = fullName.getText().trim();
            String pass = new String(password.getPassword());
            if (user.isEmpty() || name.isEmpty() || pass.length() < 8) {
                error("Fill in every field. The password needs at least 8 characters.");
            } else if (userDAO.usernameExists(user)) {
                error("That username already exists.");
            } else if (userDAO.createUser(user, pass, name, "ADMIN")) {
                return true;
            } else {
                error("Could not create the account.");
            }
        }
        return false;
    }

    private static void error(String message) {
        JOptionPane.showMessageDialog(null, message, "Bus Ticket Management System", JOptionPane.ERROR_MESSAGE);
    }
}
