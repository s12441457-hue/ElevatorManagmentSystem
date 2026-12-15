package com.mycompany.elevatormanagmentsystem;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.ui.LoginForm;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;

public class ElevatorManagmentSystem {

    public static void main(String[] args) {
     
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 13));

        SwingUtilities.invokeLater(() -> {
            try {
                Connection conn = DBConnection.getConnection();
                new LoginForm(conn).setVisible(true);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                        null,
                         "Failed to connect to the database (Elevator_System_DB).\nMake sure the PostgreSQL server is running.\nDetails: " + ex.getMessage(),
                          "Database Connection Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}