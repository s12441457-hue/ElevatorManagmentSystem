
package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.dao.BuildingsDAO;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.Building;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class BuildingsForm extends JFrame {

    // ================= COLORS =================

    private static final Color SIDEBAR_BG =
            new Color(28, 78, 128);

    private static final Color SIDEBAR_ACTIVE =
            new Color(46, 107, 166);

    private static final Color CONTENT_BG =
            new Color(243, 246, 250);

    private static final Color PRIMARY_BLUE =
            new Color(33, 97, 156);

    private static final Color DANGER_RED =
            new Color(220, 53, 69);

    private static final Color NEUTRAL_BTN =
            new Color(100, 116, 139);

    private static final Color BORDER_COLOR =
            new Color(225, 232, 240);

    private static final Color TEXT_COLOR =
            new Color(45, 55, 72);

    // ================= DATABASE =================

    private final Connection connection;
    private final BuildingsDAO buildingsDAO;

    // ================= FORM FIELDS =================

    private final JTextField txtBuildingId =
            new JTextField();

    private final JTextField txtBuildingName =
            new JTextField();

    private final JTextField txtCity =
            new JTextField();

    private final JTextField txtStreet =
            new JTextField();

    private final JTextField txtFloorsCount =
            new JTextField();

    private final JTextField txtContactPerson =
            new JTextField();

    private final JComboBox<ClientItem> cmbClient =
            new JComboBox<>();

    // ================= BUTTONS =================

    private final JButton btnAdd =
            new JButton("Add");

    private final JButton btnUpdate =
            new JButton("Update");

    private final JButton btnDelete =
            new JButton("Delete");

    private final JButton btnClear =
            new JButton("Clear");

    private final JButton btnRefresh =
            new JButton("Refresh");

    // ================= TABLE =================

    private final DefaultTableModel tableModel;

    private final JTable tblBuildings;

    // ================= CONSTRUCTOR =================

    public BuildingsForm(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null."
            );
        }

        this.connection = connection;
        this.buildingsDAO = new BuildingsDAO(connection);

        setTitle("Building Management - Elevator System");
        setSize(1240, 720);
        setMinimumSize(new Dimension(1020, 620));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        getContentPane().setBackground(CONTENT_BG);

        String[] columns = {
            "Building ID",
            "Building Name",
            "City",
            "Street",
            "Floors Count",
            "Contact Person",
            "Client ID"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column
            ) {
                return false;
            }
        };

        tblBuildings = new JTable(tableModel);

        styleTable();

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainContent(), BorderLayout.CENTER);

        registerEvents();

        loadClients();
        loadBuildingsTable();
    }

    // ================= SIDEBAR =================

    private JPanel buildSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(
                sidebar,
                BoxLayout.Y_AXIS
        ));

        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, 720));

        sidebar.setBorder(
                new EmptyBorder(25, 15, 20, 15)
        );

        JLabel logo = new JLabel("ELEVATOR SYSTEM");

        logo.setFont(new Font(
                "Segoe UI",
                Font.BOLD,
                19
        ));

        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);

        sidebar.add(Box.createVerticalStrut(40));

        addSidebarItem(sidebar, "Dashboard", false);
        addSidebarItem(sidebar, "Clients", false);
        addSidebarItem(sidebar, "Buildings", true);
        addSidebarItem(sidebar, "Projects", false);
        addSidebarItem(sidebar, "Elevators", false);
        addSidebarItem(sidebar, "Maintenance", false);
        addSidebarItem(sidebar, "Spare Parts", false);
        addSidebarItem(sidebar, "Invoices", false);
        addSidebarItem(sidebar, "Employees", false);

        sidebar.add(Box.createVerticalGlue());

        addSidebarItem(sidebar, "Logout", false);

        return sidebar;
    }

    private void addSidebarItem(
            JPanel sidebar,
            String text,
            boolean active
    ) {

        JLabel item = new JLabel("   " + text);

        item.setFont(new Font(
                "Segoe UI",
                active ? Font.BOLD : Font.PLAIN,
                14
        ));

        item.setForeground(Color.WHITE);

        item.setOpaque(true);

        item.setBackground(
                active ? SIDEBAR_ACTIVE : SIDEBAR_BG
        );

        item.setBorder(
                new EmptyBorder(11, 8, 11, 8)
        );

        item.setAlignmentX(Component.LEFT_ALIGNMENT);

        item.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42)
        );

        sidebar.add(item);
        sidebar.add(Box.createVerticalStrut(5));
    }

    // ================= MAIN CONTENT =================

    private JPanel buildMainContent() {

        JPanel main = new JPanel(new BorderLayout(20, 20));

        main.setBackground(CONTENT_BG);

        main.setBorder(
                new EmptyBorder(22, 24, 22, 24)
        );

        main.add(buildHeader(), BorderLayout.NORTH);
        main.add(buildCenterContent(), BorderLayout.CENTER);

        return main;
    }

    // ================= HEADER =================

    private JPanel buildHeader() {

        JPanel header = new JPanel();

        header.setLayout(new BoxLayout(
                header,
                BoxLayout.Y_AXIS
        ));

        header.setBackground(CONTENT_BG);

        JLabel title = new JLabel("Building Management");

        title.setFont(new Font(
                "Segoe UI",
                Font.BOLD,
                25
        ));

        title.setForeground(TEXT_COLOR);

        JLabel subtitle = new JLabel(
                "Manage buildings and their associated clients"
        );

        subtitle.setFont(new Font(
                "Segoe UI",
                Font.PLAIN,
                13
        ));

        subtitle.setForeground(NEUTRAL_BTN);

        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);

        return header;
    }

    // ================= CENTER CONTENT =================

    private JPanel buildCenterContent() {

        JPanel center = new JPanel(new BorderLayout(18, 0));

        center.setBackground(CONTENT_BG);

        center.add(buildFormCard(), BorderLayout.WEST);
        center.add(buildTableCard(), BorderLayout.CENTER);

        return center;
    }

    // ================= FORM CARD =================

    private JPanel buildFormCard() {

        JPanel card = createCard();

        card.setPreferredSize(new Dimension(340, 0));

        card.setLayout(new BorderLayout(0, 15));

        JLabel title = new JLabel("Building Details");

        title.setFont(new Font(
                "Segoe UI",
                Font.BOLD,
                18
        ));

        title.setForeground(TEXT_COLOR);

        JPanel fieldsPanel = new JPanel();

        fieldsPanel.setBackground(Color.WHITE);

        fieldsPanel.setLayout(new BoxLayout(
                fieldsPanel,
                BoxLayout.Y_AXIS
        ));

        addField(fieldsPanel, "Building ID", txtBuildingId);
        addField(fieldsPanel, "Building Name", txtBuildingName);
        addField(fieldsPanel, "Client", cmbClient);
        addField(fieldsPanel, "City", txtCity);
        addField(fieldsPanel, "Street", txtStreet);
        addField(fieldsPanel, "Floors Count", txtFloorsCount);
        addField(fieldsPanel, "Contact Person", txtContactPerson);

        JPanel buttonsPanel = new JPanel(
                new GridLayout(3, 2, 8, 8)
        );

        buttonsPanel.setBackground(Color.WHITE);

        styleButton(btnAdd, PRIMARY_BLUE);
        styleButton(btnUpdate, PRIMARY_BLUE);
        styleButton(btnDelete, DANGER_RED);
        styleButton(btnClear, NEUTRAL_BTN);
        styleButton(btnRefresh, NEUTRAL_BTN);

        buttonsPanel.add(btnAdd);
        buttonsPanel.add(btnUpdate);
        buttonsPanel.add(btnDelete);
        buttonsPanel.add(btnClear);
        buttonsPanel.add(btnRefresh);

        card.add(title, BorderLayout.NORTH);
        card.add(fieldsPanel, BorderLayout.CENTER);
        card.add(buttonsPanel, BorderLayout.SOUTH);

        return card;
    }

    // ================= TABLE CARD =================

    private JPanel buildTableCard() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(0, 15));

        JLabel title = new JLabel("Buildings List");

        title.setFont(new Font(
                "Segoe UI",
                Font.BOLD,
                18
        ));

        title.setForeground(TEXT_COLOR);

        JScrollPane scrollPane =
                new JScrollPane(tblBuildings);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(BORDER_COLOR)
        );

        scrollPane.getViewport().setBackground(Color.WHITE);

        card.add(title, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    // ================= CARD STYLE =================

    private JPanel createCard() {

        JPanel card = new JPanel();

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER_COLOR, 1, true),
                        new EmptyBorder(18, 18, 18, 18)
                )
        );

        return card;
    }

    // ================= FIELD STYLE =================

    private void addField(
            JPanel panel,
            String labelText,
            JComponent component
    ) {

        JLabel label = new JLabel(labelText);

        label.setFont(new Font(
                "Segoe UI",
                Font.BOLD,
                12
        ));

        label.setForeground(TEXT_COLOR);

        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        component.setFont(new Font(
                "Segoe UI",
                Font.PLAIN,
                13
        ));

        component.setPreferredSize(
                new Dimension(280, 32)
        );

        component.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 32)
        );

        component.setBorder(
                new CompoundBorder(
                        new LineBorder(
                                new Color(203, 213, 225),
                                1,
                                true
                        ),
                        new EmptyBorder(4, 8, 4, 8)
                )
        );

        component.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(component);
        panel.add(Box.createVerticalStrut(13));
    }

    // ================= BUTTON STYLE =================

    private void styleButton(
            JButton button,
            Color background
    ) {

        button.setFont(new Font(
                "Segoe UI",
                Font.BOLD,
                12
        ));

        button.setForeground(Color.WHITE);
        button.setBackground(background);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setPreferredSize(
                new Dimension(100, 36)
        );
    }

    // ================= TABLE STYLE =================

    private void styleTable() {

        tblBuildings.setFont(new Font(
                "Segoe UI",
                Font.PLAIN,
                12
        ));

        tblBuildings.setForeground(TEXT_COLOR);
        tblBuildings.setBackground(Color.WHITE);

        tblBuildings.setRowHeight(44);

        tblBuildings.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tblBuildings.setSelectionBackground(
                new Color(219, 234, 254)
        );

        tblBuildings.setSelectionForeground(TEXT_COLOR);

        tblBuildings.setShowGrid(true);

        tblBuildings.setGridColor(
                new Color(235, 239, 245)
        );

        JTableHeader header = tblBuildings.getTableHeader();

        header.setFont(new Font(
                "Segoe UI",
                Font.BOLD,
                12
        ));

        header.setBackground(
                new Color(232, 240, 249)
        );

        header.setForeground(TEXT_COLOR);

        header.setPreferredSize(
                new Dimension(0, 42)
        );

        header.setReorderingAllowed(false);
    }

    // ================= EVENTS =================

    private void registerEvents() {

        btnAdd.addActionListener(e -> handleAdd());

        btnUpdate.addActionListener(e -> handleUpdate());

        btnDelete.addActionListener(e -> handleDelete());

        btnClear.addActionListener(e -> clearForm());

        btnRefresh.addActionListener(e -> {
            loadClients();
            loadBuildingsTable();
        });

        tblBuildings.getSelectionModel()
                .addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int selectedRow =
                        tblBuildings.getSelectedRow();

                if (selectedRow != -1) {

                    int modelRow =
                            tblBuildings.convertRowIndexToModel(
                                    selectedRow
                            );

                    populateFormFromSelectedRow(modelRow);
                }
            }
        });
    }

    // ================= LOAD CLIENTS =================

    private void loadClients() {

        cmbClient.removeAllItems();

        String sql =
                "SELECT ClientID, "
                + "TRIM(CONCAT(FirstName, ' ', "
                + "COALESCE(MiddleName, ''), ' ', LastName)) "
                + "AS ClientName "
                + "FROM Clients ORDER BY ClientID";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                cmbClient.addItem(
                        new ClientItem(
                                rs.getInt("ClientID"),
                                rs.getString("ClientName")
                        )
                );
            }

            if (cmbClient.getItemCount() == 0) {

                showError(
                        "No clients found. Please add a client first."
                );
            }

        } catch (SQLException ex) {

            showError(
                    "Failed to load clients: " + ex.getMessage()
            );
        }
    }

    // ================= LOAD BUILDINGS =================

    private void loadBuildingsTable() {

        tableModel.setRowCount(0);

        try {

            List<Building> buildings =
                    buildingsDAO.getBuildings();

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

            showError(
                    "Failed to load buildings: " + ex.getMessage()
            );
        }
    }

    // ================= SELECT TABLE ROW =================

    private void populateFormFromSelectedRow(int row) {

        txtBuildingId.setText(
                tableModel.getValueAt(row, 0).toString()
        );

        txtBuildingName.setText(
                tableModel.getValueAt(row, 1).toString()
        );

        txtCity.setText(
                tableModel.getValueAt(row, 2).toString()
        );

        txtStreet.setText(
                tableModel.getValueAt(row, 3).toString()
        );

        txtFloorsCount.setText(
                tableModel.getValueAt(row, 4).toString()
        );

        Object contact =
                tableModel.getValueAt(row, 5);

        txtContactPerson.setText(
                contact != null ? contact.toString() : ""
        );

        int clientId = Integer.parseInt(
                tableModel.getValueAt(row, 6).toString()
        );

        selectClientInCombo(clientId);

        txtBuildingId.setEditable(false);
    }

    // ================= READ FORM DATA =================

    private Building readBuildingFromForm() {

        String idText = txtBuildingId.getText().trim();
        String name = txtBuildingName.getText().trim();
        String city = txtCity.getText().trim();
        String street = txtStreet.getText().trim();
        String floorsText = txtFloorsCount.getText().trim();
        String contact = txtContactPerson.getText().trim();

        ClientItem selectedClient =
                (ClientItem) cmbClient.getSelectedItem();

        if (idText.isEmpty()
                || name.isEmpty()
                || city.isEmpty()
                || street.isEmpty()
                || floorsText.isEmpty()) {

            throw new IllegalArgumentException(
                    "Please fill in all required fields."
            );
        }

        if (selectedClient == null) {

            throw new IllegalArgumentException(
                    "Please select a valid client."
            );
        }

        int buildingId;
        int floorsCount;

        try {

            buildingId = Integer.parseInt(idText);
            floorsCount = Integer.parseInt(floorsText);

        } catch (NumberFormatException ex) {

            throw new IllegalArgumentException(
                    "Building ID and Floors Count must be valid integers."
            );
        }

        if (buildingId <= 0) {
            throw new IllegalArgumentException(
                    "Building ID must be greater than 0."
            );
        }

        if (name.length() < 2 || name.length() > 100) {
            throw new IllegalArgumentException(
                    "Building Name must be between 2 and 100 characters."
            );
        }

        if (city.length() > 50) {
            throw new IllegalArgumentException(
                    "City must not exceed 50 characters."
            );
        }

        if (street.length() > 100) {
            throw new IllegalArgumentException(
                    "Street must not exceed 100 characters."
            );
        }

        if (floorsCount <= 0) {
            throw new IllegalArgumentException(
                    "Floors Count must be greater than 0."
            );
        }

        if (contact.length() > 100) {
            throw new IllegalArgumentException(
                    "Contact Person must not exceed 100 characters."
            );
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

    // ================= ADD =================

    private void handleAdd() {

        try {

            Building building = readBuildingFromForm();

            if (buildingsDAO.addBuilding(building)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Building added successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadBuildingsTable();
                clearForm();

            } else {

                showError("Building was not added.");
            }

        } catch (IllegalArgumentException ex) {

            showError(ex.getMessage());

        } catch (SQLException ex) {

            showError(
                    "Database error while adding building:\n"
                    + ex.getMessage()
            );
        }
    }

    // ================= UPDATE =================

    private void handleUpdate() {

        if (tblBuildings.getSelectedRow() == -1) {

            showError(
                    "Please select a building from the table to update."
            );

            return;
        }

        try {

            Building building = readBuildingFromForm();

            if (buildingsDAO.updateBuilding(building)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Building updated successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadBuildingsTable();
                clearForm();

            } else {

                showError(
                        "No building found with ID: "
                        + building.getBuildingId()
                );
            }

        } catch (IllegalArgumentException ex) {

            showError(ex.getMessage());

        } catch (SQLException ex) {

            showError(
                    "Database error while updating building:\n"
                    + ex.getMessage()
            );
        }
    }

    // ================= DELETE =================

    private void handleDelete() {

        if (tblBuildings.getSelectedRow() == -1) {

            showError(
                    "Please select a building from the table to delete."
            );

            return;
        }

        String idText = txtBuildingId.getText().trim();

        int buildingId;

        try {

            buildingId = Integer.parseInt(idText);

        } catch (NumberFormatException ex) {

            showError("Invalid Building ID.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete Building ID "
                + buildingId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (buildingsDAO.deleteBuilding(buildingId)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Building deleted successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadBuildingsTable();
                clearForm();

            } else {

                showError("Building not found.");
            }

        } catch (SQLException ex) {

            showError(
                    "Cannot delete building. "
                    + "It may be linked to elevators or installation projects:\n"
                    + ex.getMessage()
            );
        }
    }

    // ================= CLIENT COMBO =================

    private void selectClientInCombo(int clientId) {

        for (int i = 0; i < cmbClient.getItemCount(); i++) {

            ClientItem item = cmbClient.getItemAt(i);

            if (item.getId() == clientId) {

                cmbClient.setSelectedIndex(i);
                return;
            }
        }

        cmbClient.setSelectedIndex(-1);

        showError(
                "The client linked to this building was not found."
        );
    }

    // ================= CLEAR FORM =================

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
        } else {
            cmbClient.setSelectedIndex(-1);
        }
    }

    // ================= ERROR MESSAGE =================

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // ================= CLIENT ITEM =================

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

    // ================= MAIN =================

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            try {

                Connection conn =
                        DBConnection.getConnection();

                new BuildingsForm(conn).setVisible(true);

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        null,
                        "Database connection failed: "
                        + ex.getMessage(),
                        "Connection Error",
                        JOptionPane.ERROR_MESSAGE
                );

                ex.printStackTrace();
            }
        });
    }
}
