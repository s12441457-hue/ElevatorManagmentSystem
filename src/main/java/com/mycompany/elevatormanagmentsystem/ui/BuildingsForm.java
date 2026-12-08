package com.mycompany.elevatormanagmentsystem.ui;

import com.mycompany.elevatormanagmentsystem.dao.BuildingsDAO;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.Building;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class BuildingsForm extends JFrame {

    private final Connection connection;
    private final BuildingsDAO buildingsDAO;

    private final JTextField txtBuildingId = new JTextField(10);
    private final JTextField txtBuildingName = new JTextField(20);
    private final JTextField txtCity = new JTextField(15);
    private final JTextField txtStreet = new JTextField(20);
    private final JTextField txtFloorsCount = new JTextField(10);
    private final JTextField txtContactPerson = new JTextField(20);
    private final JComboBox<ClientItem> cmbClient = new JComboBox<>();

    private final JButton btnAdd = new JButton("Add");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnClear = new JButton("Clear");
    private final JButton btnRefresh = new JButton("Refresh");

    private final DefaultTableModel tableModel;
    private final JTable tblBuildings;

    public BuildingsForm(Connection connection) {
        this.connection = connection;
        this.buildingsDAO = new BuildingsDAO(connection);

        setTitle("Building Management - Elevator System");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        String[] columns = {
                "Building ID", "Building Name", "City", "Street",
                "Floors Count", "Contact Person", "Client ID"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblBuildings = new JTable(tableModel);
        tblBuildings.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(buildFormPanel(), BorderLayout.NORTH);
        add(new JScrollPane(tblBuildings), BorderLayout.CENTER);
        add(buildButtonsPanel(), BorderLayout.SOUTH);

        registerEvents();
        loadClients();
        loadBuildingsTable();
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Building Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0;
        gbc.gridx = 0; panel.add(new JLabel("Building ID:"), gbc);
        gbc.gridx = 1; panel.add(txtBuildingId, gbc);

        gbc.gridx = 2; panel.add(new JLabel("Building Name:"), gbc);
        gbc.gridx = 3; panel.add(txtBuildingName, gbc);

        gbc.gridx = 4; panel.add(new JLabel("Client:"), gbc);
        gbc.gridx = 5; panel.add(cmbClient, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; panel.add(new JLabel("City:"), gbc);
        gbc.gridx = 1; panel.add(txtCity, gbc);

        gbc.gridx = 2; panel.add(new JLabel("Street:"), gbc);
        gbc.gridx = 3; panel.add(txtStreet, gbc);

        gbc.gridx = 4; panel.add(new JLabel("Floors Count:"), gbc);
        gbc.gridx = 5; panel.add(txtFloorsCount, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0; panel.add(new JLabel("Contact Person:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; panel.add(txtContactPerson, gbc);
        gbc.gridwidth = 1;

        return panel;
    }

    private JPanel buildButtonsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        panel.add(btnAdd);
        panel.add(btnUpdate);
        panel.add(btnDelete);
        panel.add(btnClear);
        panel.add(btnRefresh);
        return panel;
    }

    private void registerEvents() {
        btnAdd.addActionListener(e -> handleAdd());
        btnUpdate.addActionListener(e -> handleUpdate());
        btnDelete.addActionListener(e -> handleDelete());
        btnClear.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> {
            loadClients();
            loadBuildingsTable();
        });

        tblBuildings.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tblBuildings.getSelectedRow();
                if (selectedRow != -1) {
                    txtBuildingId.setText(tableModel.getValueAt(selectedRow, 0).toString());
                    txtBuildingName.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    txtCity.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    txtStreet.setText(tableModel.getValueAt(selectedRow, 3).toString());
                    txtFloorsCount.setText(tableModel.getValueAt(selectedRow, 4).toString());

                    Object contact = tableModel.getValueAt(selectedRow, 5);
                    txtContactPerson.setText(contact != null ? contact.toString() : "");

                    int clientId = Integer.parseInt(tableModel.getValueAt(selectedRow, 6).toString());
                    selectClientInCombo(clientId);

                    txtBuildingId.setEditable(false);
                }
            }
        });
    }

    private void loadClients() {
        cmbClient.removeAllItems();
        String sql = "SELECT ClientID, ClientName FROM Clients ORDER BY ClientID";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                cmbClient.addItem(new ClientItem(
                        rs.getInt("ClientID"),
                        rs.getString("ClientName")
                ));
            }
        } catch (SQLException ex) {
            showError("Failed to load clients: " + ex.getMessage());
        }
    }

    private void loadBuildingsTable() {
        tableModel.setRowCount(0);
        try {
            List<Building> buildings = buildingsDAO.getBuildings();
            for (Building b : buildings) {
                tableModel.addRow(new Object[]{
                        b.getBuildingId(),
                        b.getBuildingName(),
                        b.getCity(),
                        b.getStreet(),
                        b.getFloorsCount(),
                        b.getContactPerson(),
                        b.getClientId()
                });
            }
        } catch (SQLException ex) {
            showError("Failed to load buildings: " + ex.getMessage());
        }
    }

    private Building readBuildingFromForm() {
        String idText = txtBuildingId.getText().trim();
        String name = txtBuildingName.getText().trim();
        String city = txtCity.getText().trim();
        String street = txtStreet.getText().trim();
        String floorsText = txtFloorsCount.getText().trim();
        String contact = txtContactPerson.getText().trim();
        ClientItem selectedClient = (ClientItem) cmbClient.getSelectedItem();

        if (idText.isEmpty() || name.isEmpty() || city.isEmpty() || street.isEmpty() || floorsText.isEmpty()) {
            throw new IllegalArgumentException("Please fill in all required fields.");
        }
        if (selectedClient == null) {
            throw new IllegalArgumentException("Please select a valid client.");
        }

        int buildingId;
        int floorsCount;
        try {
            buildingId = Integer.parseInt(idText);
            floorsCount = Integer.parseInt(floorsText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Building ID and Floors Count must be valid numbers.");
        }

        if (name.length() < 2) {
            throw new IllegalArgumentException("Building Name must be at least 2 characters.");
        }
        if (floorsCount <= 0) {
            throw new IllegalArgumentException("Floors Count must be greater than 0.");
        }

        return new Building(
                buildingId,
                name,
                city,
                street,
                floorsCount,
                contact.isEmpty() ? null : contact,
                selectedClient.getId()
        );
    }

    private void handleAdd() {
        try {
            Building building = readBuildingFromForm();
            if (buildingsDAO.addBuilding(building)) {
                JOptionPane.showMessageDialog(this, "Building added successfully.");
                loadBuildingsTable();
                clearForm();
            }
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            showError("Database error while adding building: " + ex.getMessage());
        }
    }

    private void handleUpdate() {
        try {
            Building building = readBuildingFromForm();
            if (buildingsDAO.updateBuilding(building)) {
                JOptionPane.showMessageDialog(this, "Building updated successfully.");
                loadBuildingsTable();
                clearForm();
            } else {
                showError("No building found with ID: " + building.getBuildingId());
            }
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            showError("Database error while updating building: " + ex.getMessage());
        }
    }

    private void handleDelete() {
        String idText = txtBuildingId.getText().trim();
        if (idText.isEmpty()) {
            showError("Please select a building to delete.");
            return;
        }

        int buildingId;
        try {
            buildingId = Integer.parseInt(idText);
        } catch (NumberFormatException ex) {
            showError("Invalid Building ID.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete Building ID " + buildingId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (buildingsDAO.deleteBuilding(buildingId)) {
                    JOptionPane.showMessageDialog(this, "Building deleted successfully.");
                    loadBuildingsTable();
                    clearForm();
                } else {
                    showError("Building not found.");
                }
            } catch (SQLException ex) {
                showError("Cannot delete building (it may be linked to elevators or installation projects): " + ex.getMessage());
            }
        }
    }

    private void selectClientInCombo(int clientId) {
        for (int i = 0; i < cmbClient.getItemCount(); i++) {
            ClientItem item = cmbClient.getItemAt(i);
            if (item.getId() == clientId) {
                cmbClient.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        txtBuildingId.setText("");
        txtBuildingName.setText("");
        txtCity.setText("");
        txtStreet.setText("");
        txtFloorsCount.setText("");
        txtContactPerson.setText("");
        txtBuildingId.setEditable(true);
        tblBuildings.clearSelection();
        if (cmbClient.getItemCount() > 0) {
            cmbClient.setSelectedIndex(0);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class ClientItem {
        private final int id;
        private final String name;

        public ClientItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return id + " - " + name;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Connection conn = DBConnection.getConnection();
                new BuildingsForm(conn).setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Database connection failed: " + ex.getMessage(),
                        "Connection Error",
                        JOptionPane.ERROR_MESSAGE
                );
                ex.printStackTrace();
            }
        });
    }
}