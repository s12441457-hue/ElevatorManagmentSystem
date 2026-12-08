
package com.mycompany.elevatormanagmentsystem.ui;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;


import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.dao.InstallationProjectsDAO;
import com.mycompany.elevatormanagmentsystem.model.InstallationProject;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class InstallationProjectsForm extends JFrame {

    private final Connection connection;
    private final InstallationProjectsDAO projectDAO;

    private JTextField projectIdField;
    private JTextField projectNameField;
    private JTextField startDateField;
    private JTextField expectedEndDateField;

    private JComboBox<String> statusCombo;
    private JComboBox<EmployeeItem> engineerCombo;
    private JComboBox<BuildingItem> buildingCombo;

    private JTable projectsTable;
    private DefaultTableModel tableModel;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton refreshButton;

    private final Color SIDEBAR_COLOR = new Color(28, 78, 128);
    private final Color ACTIVE_COLOR = new Color(46, 107, 166);
    private final Color BACKGROUND_COLOR = new Color(243, 246, 250);
    private final Color PRIMARY_COLOR = new Color(46, 107, 166);
    private final Color DANGER_COLOR = new Color(190, 65, 65);

    public InstallationProjectsForm(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null."
            );
        }

        this.connection = connection;
        this.projectDAO = new InstallationProjectsDAO(connection);

        setTitle("Installation Projects Management");
        setSize(1250, 750);
        setMinimumSize(new Dimension(1100, 650));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initializeComponents();
        loadEmployees();
        loadBuildings();
        loadProjects();
    }

    private void initializeComponents() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);

        mainPanel.add(createSidebar(), BorderLayout.WEST);
        mainPanel.add(createContentPanel(), BorderLayout.CENTER);

        setContentPane(mainPanel);
    }

    // ================= SIDEBAR =================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(30, 15, 20, 15));

        JLabel title = new JLabel("ELEVATOR SYSTEM");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(45));

        sidebar.add(createSidebarItem("Dashboard", false));
        sidebar.add(createSidebarItem("Clients", false));
        sidebar.add(createSidebarItem("Buildings", false));
        sidebar.add(createSidebarItem("Installation Projects", true));
        sidebar.add(createSidebarItem("Elevators", false));
        sidebar.add(createSidebarItem("Maintenance", false));
        sidebar.add(createSidebarItem("Employees", false));
        sidebar.add(createSidebarItem("Spare Parts", false));
        sidebar.add(createSidebarItem("Invoices", false));

        return sidebar;
    }

    private JLabel createSidebarItem(String text, boolean active) {

        JLabel item = new JLabel(text);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        item.setForeground(Color.WHITE);
        item.setOpaque(true);
        item.setBackground(active ? ACTIVE_COLOR : SIDEBAR_COLOR);
        item.setBorder(new EmptyBorder(13, 15, 13, 10));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        return item;
    }

    // ================= CONTENT =================

    private JPanel createContentPanel() {

        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBackground(BACKGROUND_COLOR);
        content.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel heading = new JLabel("Installation Projects Management");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 25));
        heading.setForeground(new Color(35, 55, 75));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(heading, BorderLayout.WEST);

        content.add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);

        centerPanel.add(createFormPanel(), BorderLayout.WEST);
        centerPanel.add(createTablePanel(), BorderLayout.CENTER);

        content.add(centerPanel, BorderLayout.CENTER);

        return content;
    }

    // ================= FORM PANEL =================

    private JPanel createFormPanel() {

        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(350, 0));
        panel.setBackground(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Project Information");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(35, 55, 75));

        panel.add(title);
        panel.add(Box.createVerticalStrut(18));

        projectIdField = createTextField();
        projectNameField = createTextField();
        startDateField = createTextField();
        expectedEndDateField = createTextField();

        statusCombo = new JComboBox<>(
                new String[]{"In Progress", "Completed"}
        );

        engineerCombo = new JComboBox<>();
        buildingCombo = new JComboBox<>();

        addField(panel, "Project ID", projectIdField);
        addField(panel, "Project Name", projectNameField);
        addField(panel, "Start Date (yyyy-MM-dd)", startDateField);
        addField(panel, "Expected End Date (yyyy-MM-dd)",
                expectedEndDateField);
        addField(panel, "Status", statusCombo);
        addField(panel, "Lead Engineer", engineerCombo);
        addField(panel, "Building", buildingCombo);

        panel.add(Box.createVerticalStrut(15));

        addButton = createButton("Add Project", PRIMARY_COLOR);
        updateButton = createButton("Update Project", PRIMARY_COLOR);
        deleteButton = createButton("Delete Project", DANGER_COLOR);
        clearButton = createButton("Clear", new Color(110, 120, 130));
        refreshButton = createButton("Refresh", new Color(110, 120, 130));

        panel.add(addButton);
        panel.add(Box.createVerticalStrut(8));
        panel.add(updateButton);
        panel.add(Box.createVerticalStrut(8));
        panel.add(deleteButton);
        panel.add(Box.createVerticalStrut(8));
        panel.add(clearButton);
        panel.add(Box.createVerticalStrut(8));
        panel.add(refreshButton);

        addButton.addActionListener(e -> addProject());
        updateButton.addActionListener(e -> updateProject());
        deleteButton.addActionListener(e -> deleteProject());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> refreshData());

        return panel;
    }

    private JTextField createTextField() {

        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        return field;
    }

    private void addField(JPanel panel, String labelText,
                          JComponent component) {

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(65, 75, 85));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(component);
        panel.add(Box.createVerticalStrut(10));
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        return button;
    }

    // ================= TABLE PANEL =================

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Projects List");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(35, 55, 75));

        panel.add(title, BorderLayout.NORTH);

        String[] columns = {
            "Project ID",
            "Project Name",
            "Start Date",
            "Expected End Date",
            "Status",
            "Lead Engineer",
            "Building"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        projectsTable = new JTable(tableModel);
        projectsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        projectsTable.setRowHeight(40);
        projectsTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        projectsTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        projectsTable.getTableHeader().setBackground(
                new Color(225, 235, 245)
        );

        projectsTable.getTableHeader().setForeground(
                new Color(35, 55, 75)
        );

        projectsTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                displaySelectedProject();
            }
        });

        JScrollPane scrollPane = new JScrollPane(projectsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ================= LOAD COMBO BOXES =================

    private void loadEmployees() {

        engineerCombo.removeAllItems();

        String sql =
                "SELECT EmployeeID, "
                + "TRIM(CONCAT(FirstName, ' ', "
                + "COALESCE(MiddleName, ''), ' ', LastName)) "
                + "AS EmployeeName "
                + "FROM Employees ORDER BY EmployeeID";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                engineerCombo.addItem(
                        new EmployeeItem(
                                rs.getInt("EmployeeID"),
                                rs.getString("EmployeeName")
                        )
                );
            }

        } catch (SQLException ex) {
            showError("Could not load employees: " + ex.getMessage());
        }
    }

    private void loadBuildings() {

        buildingCombo.removeAllItems();

        String sql =
                "SELECT BuildingID, BuildingName "
                + "FROM Buildings ORDER BY BuildingID";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                buildingCombo.addItem(
                        new BuildingItem(
                                rs.getInt("BuildingID"),
                                rs.getString("BuildingName")
                        )
                );
            }

        } catch (SQLException ex) {
            showError("Could not load buildings: " + ex.getMessage());
        }
    }

    // ================= LOAD PROJECTS =================

    private void loadProjects() {

        tableModel.setRowCount(0);

        try {

            List<InstallationProject> projects =
                    projectDAO.getProjects();

            for (InstallationProject project : projects) {

                String engineerName =
                        getEmployeeName(project.getLeadEngineerId());

                String buildingName =
                        getBuildingName(project.getBuildingId());

                tableModel.addRow(new Object[]{
                    project.getProjectId(),
                    project.getProjectName(),
                    project.getStartDate(),
                    project.getExpectedEndDate(),
                    project.getStatus(),
                    engineerName,
                    buildingName
                });
            }

        } catch (SQLException ex) {
            showError("Could not load projects: " + ex.getMessage());
        }
    }

    private String getEmployeeName(int employeeId) {

        for (int i = 0; i < engineerCombo.getItemCount(); i++) {

            EmployeeItem item = engineerCombo.getItemAt(i);

            if (item.getId() == employeeId) {
                return item.getName();
            }
        }

        return "Employee ID: " + employeeId;
    }

    private String getBuildingName(int buildingId) {

        for (int i = 0; i < buildingCombo.getItemCount(); i++) {

            BuildingItem item = buildingCombo.getItemAt(i);

            if (item.getId() == buildingId) {
                return item.getName();
            }
        }

        return "Building ID: " + buildingId;
    }

    // ================= ADD PROJECT =================

    private void addProject() {

        try {

            InstallationProject project = getProjectFromFields();

            boolean added = projectDAO.addProject(project);

            if (added) {
                JOptionPane.showMessageDialog(
                        this,
                        "Project added successfully."
                );

                loadProjects();
                clearFields();
            }

        } catch (IllegalArgumentException ex) {

            showError(ex.getMessage());

        } catch (SQLException ex) {

            showDatabaseError(ex);
        }
    }

    // ================= UPDATE PROJECT =================

    private void updateProject() {

        if (projectsTable.getSelectedRow() == -1) {
            showError("Please select a project from the table first.");
            return;
        }

        try {

            InstallationProject project = getProjectFromFields();

            boolean updated = projectDAO.updateProject(project);

            if (updated) {

                JOptionPane.showMessageDialog(
                        this,
                        "Project updated successfully."
                );

                loadProjects();
                clearFields();
            } else {
                showError("Project was not found.");
            }

        } catch (IllegalArgumentException ex) {

            showError(ex.getMessage());

        } catch (SQLException ex) {

            showDatabaseError(ex);
        }
    }

    // ================= DELETE PROJECT =================

    private void deleteProject() {

        if (projectsTable.getSelectedRow() == -1) {
            showError("Please select a project from the table first.");
            return;
        }

        int projectId;

        try {
            projectId = Integer.parseInt(projectIdField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Invalid Project ID.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this project?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean deleted = projectDAO.deleteProject(projectId);

            if (deleted) {

                JOptionPane.showMessageDialog(
                        this,
                        "Project deleted successfully."
                );

                loadProjects();
                clearFields();
            } else {
                showError("Project was not found.");
            }

        } catch (SQLException ex) {

            showDatabaseError(ex);
        }
    }

    // ================= GET DATA FROM FIELDS =================

    private InstallationProject getProjectFromFields() {

        int projectId;

        try {
            projectId = Integer.parseInt(
                    projectIdField.getText().trim()
            );
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Project ID must be a valid number."
            );
        }

        String projectName = projectNameField.getText().trim();

        LocalDate startDate;
        LocalDate expectedEndDate;

        try {

            startDate = LocalDate.parse(
                    startDateField.getText().trim()
            );

        } catch (DateTimeParseException ex) {

            throw new IllegalArgumentException(
                    "Start Date must use yyyy-MM-dd format."
            );
        }

        try {

            expectedEndDate = LocalDate.parse(
                    expectedEndDateField.getText().trim()
            );

        } catch (DateTimeParseException ex) {

            throw new IllegalArgumentException(
                    "Expected End Date must use yyyy-MM-dd format."
            );
        }

        String status = (String) statusCombo.getSelectedItem();

        EmployeeItem employee =
                (EmployeeItem) engineerCombo.getSelectedItem();

        BuildingItem building =
                (BuildingItem) buildingCombo.getSelectedItem();

        if (employee == null) {
            throw new IllegalArgumentException(
                    "Please select a Lead Engineer."
            );
        }

        if (building == null) {
            throw new IllegalArgumentException(
                    "Please select a Building."
            );
        }

        return new InstallationProject(
                projectId,
                projectName,
                startDate,
                expectedEndDate,
                status,
                employee.getId(),
                building.getId()
        );
    }

    // ================= DISPLAY SELECTED PROJECT =================

    private void displaySelectedProject() {

        int selectedRow = projectsTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        int modelRow = projectsTable.convertRowIndexToModel(selectedRow);

        projectIdField.setText(
                tableModel.getValueAt(modelRow, 0).toString()
        );

        projectNameField.setText(
                tableModel.getValueAt(modelRow, 1).toString()
        );

        startDateField.setText(
                tableModel.getValueAt(modelRow, 2).toString()
        );

        expectedEndDateField.setText(
                tableModel.getValueAt(modelRow, 3).toString()
        );

        statusCombo.setSelectedItem(
                tableModel.getValueAt(modelRow, 4).toString()
        );

        InstallationProject project;

        try {

            int projectId = Integer.parseInt(projectIdField.getText());

            project = projectDAO.getProjectById(projectId);

            if (project != null) {

                selectEmployee(project.getLeadEngineerId());
                selectBuilding(project.getBuildingId());
            }

        } catch (SQLException ex) {

            showError("Could not display project: " + ex.getMessage());
        }
    }

    private void selectEmployee(int employeeId) {

        for (int i = 0; i < engineerCombo.getItemCount(); i++) {

            if (engineerCombo.getItemAt(i).getId() == employeeId) {
                engineerCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectBuilding(int buildingId) {

        for (int i = 0; i < buildingCombo.getItemCount(); i++) {

            if (buildingCombo.getItemAt(i).getId() == buildingId) {
                buildingCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    // ================= CLEAR AND REFRESH =================

    private void clearFields() {

        projectIdField.setText("");
        projectNameField.setText("");
        startDateField.setText("");
        expectedEndDateField.setText("");

        statusCombo.setSelectedIndex(0);

        if (engineerCombo.getItemCount() > 0) {
            engineerCombo.setSelectedIndex(0);
        }

        if (buildingCombo.getItemCount() > 0) {
            buildingCombo.setSelectedIndex(0);
        }

        projectsTable.clearSelection();
    }

    private void refreshData() {

        loadEmployees();
        loadBuildings();
        loadProjects();
        clearFields();
    }

    // ================= ERROR HANDLING =================

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void showDatabaseError(SQLException ex) {

        String message =
                "Database operation failed.\n"
                + ex.getMessage();

        if ("23503".equals(ex.getSQLState())) {

            message +=
                    "\n\nThis operation may be blocked by a related "
                    + "record in another table.";
        }

        showError(message);
    }

    // ================= COMBO BOX ITEM CLASSES =================

    private static class EmployeeItem {

        private final int id;
        private final String name;

        public EmployeeItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return id + " - " + name;
        }
    }

    private static class BuildingItem {

        private final int id;
        private final String name;

        public BuildingItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return id + " - " + name;
        }
    }

 public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> {
            try {
                // غيّر getConnection() إذا كان اسم الدالة مختلفاً داخل ملف DBConnection
                Connection conn = DBConnection.getConnection(); 
                new InstallationProjectsForm(conn).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "خطأ في الاتصال بقاعدة البيانات: " + e.getMessage());
            }
        });
    }
}