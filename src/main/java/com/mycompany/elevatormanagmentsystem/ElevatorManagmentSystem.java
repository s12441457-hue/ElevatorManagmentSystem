package com.mycompany.elevatormanagmentsystem;

import com.mycompany.elevatormanagmentsystem.ui.ClientForm;
import javax.swing.SwingUtilities;

public class ElevatorManagmentSystem {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ClientForm().setVisible(true);
        });
    }
}