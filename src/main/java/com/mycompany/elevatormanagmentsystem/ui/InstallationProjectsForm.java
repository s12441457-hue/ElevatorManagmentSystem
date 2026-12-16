package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.dao.InstallationProjectsDAO;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.InstallationProject;
import com.mycompany.elevatormanagmentsystem.ui.components.SidebarPanel;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

public class InstallationProjectsForm extends JFrame {

    private final Connection connection;
    private final InstallationProjectsDAO projectDAO;
    private List<InstallationProject> allProjects = new ArrayList<>();

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;

    private JLabel lblTotalProjects;
    private JLabel lblCompletedProjects;
    private JLabel lblInProgressProjects;

    private JLabel formHeaderTitle;
    private JTextField txtProjectId;
    private JTextField txtProjectName;
    private JTextField txtStartDate;
    private JTextField txtEndDate;
    private JComboBox<String> cmbStatus;
    private JComboBox<EmployeeItem> cmbEngineer;
    private JComboBox<BuildingItem> cmbBuilding;
    private JButton btnSave;
    private boolean isEditMode = false;

    private static final Color SIDEBAR_BG = new Color(18, 63, 119);
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);
    private static final Color CONTENT_BG = new Color(240, 245, 252);
    private static final Color TABLE_HEADER_BG = new Color(226, 236, 249);
    private static final Color BORDER_BLUE = new Color(206, 221, 240);
    private static final Color DANGER_RED = new Color(220, 53, 69);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public InstallationProjectsForm() {
        this(getSafeConnection());
    }

    public InstallationProjectsForm(Connection connection) {
        this.connection = connection;
        this.projectDAO = new InstallationProjectsDAO(this.connection);

        setTitle("Elevator Management System");
        setSize(1220, 750);
        setMinimumSize(new Dimension(1020, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(new SidebarPanel(this, "Projects", this.connection), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        loadEmployees();
        loadBuildings();
        loadProjects();
        prepareAddForm();
    }

    private static Connection getSafeConnection() {
        try {
            return DBConnection.getConnection();
        } catch (SQLException ex) {
            return null;
        }
    }

    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 14));
        main.setBackground(CONTENT_BG);
        main.setBorder(new EmptyBorder(16, 22, 18, 22));

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);

        topSection.add(createHeaderBanner(), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(14, 0));
        toolbar.setOpaque(false);

        JPanel searchBox = new JPanel(new BorderLayout(8, 0));
        searchBox.setBackground(Color.WHITE);
        searchBox.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        JLabel searchIcon = new JLabel(new SearchGlassIcon(16, 16, PRIMARY_BLUE));
        searchField = new JTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search by project name, ID, engineer, or building...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setForeground(SIDEBAR_BG);
        searchField.setBorder(BorderFactory.createEmptyBorder());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTable(); }
        });
        searchBox.add(searchIcon, BorderLayout.WEST);
        searchBox.add(searchField, BorderLayout.CENTER);

        JButton addButton = new JButton("+  Add Project");
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addButton.setBackground(PRIMARY_BLUE);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setPreferredSize(new Dimension(150, 38));
        addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButton.putClientProperty("JButton.buttonType", "roundRect");
        addButton.addActionListener(e -> prepareAddForm());

        toolbar.add(searchBox, BorderLayout.CENTER);
        toolbar.add(addButton, BorderLayout.EAST);

        topSection.add(toolbar, BorderLayout.SOUTH);

        JPanel centerBody = new JPanel(new BorderLayout(16, 0));
        centerBody.setOpaque(false);

        JPanel leftColumn = new JPanel(new BorderLayout(0, 12));
        leftColumn.setOpaque(false);
        leftColumn.add(createTableCard(), BorderLayout.CENTER);
        leftColumn.add(createBottomSection(), BorderLayout.SOUTH);

        centerBody.add(leftColumn, BorderLayout.CENTER);
        centerBody.add(createRightFormCard(), BorderLayout.EAST);

        main.add(topSection, BorderLayout.NORTH);
        main.add(centerBody, BorderLayout.CENTER);
        return main;
    }

    private JPanel createHeaderBanner() {
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );
                GradientPaint gp = new GradientPaint(
                        0, 0, TABLE_HEADER_BG,
                        getWidth(), 0, PRIMARY_BLUE
                );
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };

        banner.setOpaque(false);
        banner.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(12, 18, 12, 18)
        ));

        JPanel titleGroup = new JPanel(new BorderLayout(14, 2));
        titleGroup.setOpaque(false);

        JLabel iconLbl = new JLabel(new BriefcaseIcon(34, 30, PRIMARY_BLUE));

        JLabel titleLbl = new JLabel("Installation Projects");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(SIDEBAR_BG);

        JLabel subLbl = new JLabel("Track elevator installation schedules, lead engineers, and project progress");
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLbl.setForeground(PRIMARY_BLUE);

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.add(titleLbl);
        textStack.add(subLbl);

        titleGroup.add(iconLbl, BorderLayout.WEST);
        titleGroup.add(textStack, BorderLayout.CENTER);

        banner.add(titleGroup, BorderLayout.WEST);
        return banner;
    }

    private JPanel createTableCard() {
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(new LineBorder(BORDER_BLUE, 1, true));

        String[] columns = {
            "ID", "Project Name", "Start Date", "End Date",
            "Status", "Lead Engineer", "Building", "Actions"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(42);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.setGridColor(CONTENT_BG);
        table.setSelectionBackground(TABLE_HEADER_BG);
        table.setSelectionForeground(SIDEBAR_BG);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(SIDEBAR_BG);
        header.setPreferredSize(new Dimension(0, 40));

        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < 7; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        table.getColumnModel().getColumn(0).setPreferredWidth(68);
        table.getColumnModel().getColumn(1).setPreferredWidth(165);
        table.getColumnModel().getColumn(2).setPreferredWidth(92);
        table.getColumnModel().getColumn(3).setPreferredWidth(92);
        table.getColumnModel().getColumn(4).setPreferredWidth(105);
        table.getColumnModel().getColumn(5).setPreferredWidth(85);
        table.getColumnModel().getColumn(6).setPreferredWidth(75);

        table.getColumnModel().getColumn(4).setCellRenderer(new StatusBadgeRenderer());
        table.getColumnModel().getColumn(7).setCellRenderer(new ActionCellRenderer());
        table.getColumnModel().getColumn(7).setCellEditor(new ActionCellEditor());
        table.getColumnModel().getColumn(7).setMinWidth(82);
        table.getColumnModel().getColumn(7).setMaxWidth(82);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        tableCard.add(scrollPane, BorderLayout.CENTER);
        return tableCard;
    }

    private JPanel createBottomSection() {
        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);

        JPanel cardsGrid = new JPanel(new GridLayout(1, 3, 12, 0));
        cardsGrid.setOpaque(false);
        cardsGrid.setPreferredSize(new Dimension(0, 78));

        lblTotalProjects = new JLabel("0");
        lblCompletedProjects = new JLabel("0");
        lblInProgressProjects = new JLabel("0");

        cardsGrid.add(createStatCard(new BriefcaseIcon(28, 26, PRIMARY_BLUE), lblTotalProjects, "Total Projects"));
        cardsGrid.add(createStatCard(new CheckCircleIcon(28, 28, new Color(34, 150, 83)), lblCompletedProjects, "Completed"));
        cardsGrid.add(createStatCard(new ClockProgressIcon(28, 28, PRIMARY_BLUE), lblInProgressProjects, "In Progress"));

        JPanel skylineStrip = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                GradientPaint sky = new GradientPaint(0, 0, new Color(115, 175, 235), w, 0, new Color(46, 118, 198));
                g2.setPaint(sky);
                g2.fillRoundRect(0, 0, w, h, 14, 14);

                g2.setColor(new Color(22, 68, 128, 175));
                g2.fillRect(w / 2 - 125, 28, 48, h - 28);
                g2.fillRect(w / 2 - 70, 12, 58, h - 12);
                g2.fillRect(w / 2 - 4, 20, 52, h - 20);
                g2.fillRect(w / 2 + 56, 36, 44, h - 36);

                g2.setColor(new Color(210, 232, 255, 150));
                for (int wy = 20; wy < h - 6; wy += 8) {
                    g2.fillRect(w / 2 - 63, wy, 44, 2);
                    if (wy >= 34) {
                        g2.fillRect(w / 2 - 118, wy, 34, 2);
                    }
                    if (wy >= 26) {
                        g2.fillRect(w / 2 + 3, wy, 38, 2);
                    }
                    if (wy >= 42) {
                        g2.fillRect(w / 2 + 62, wy, 32, 2);
                    }
                }
                g2.dispose();
            }
        };
        skylineStrip.setOpaque(false);
        skylineStrip.setPreferredSize(new Dimension(0, 95));

        bottom.add(cardsGrid, BorderLayout.NORTH);
        bottom.add(skylineStrip, BorderLayout.SOUTH);
        return bottom;
    }

    private JPanel createStatCard(Icon icon, JLabel numberLabel, String subtitle) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(10, 16, 10, 12)
        ));

        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        numberLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        numberLabel.setForeground(SIDEBAR_BG);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLbl.setForeground(new Color(90, 110, 138));

        textPanel.add(numberLabel);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(subLbl);

        card.add(iconLbl, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createRightFormCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(285, 0));
        card.setBorder(new LineBorder(BORDER_BLUE, 1, true));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        header.setBackground(PRIMARY_BLUE);
        formHeaderTitle = new JLabel("Project Details", new InfoCircleIcon(16, 16, Color.WHITE), SwingConstants.LEFT);
        formHeaderTitle.setIconTextGap(8);
        formHeaderTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formHeaderTitle.setForeground(Color.WHITE);
        header.add(formHeaderTitle);

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setBackground(Color.WHITE);
        fieldsPanel.setBorder(new EmptyBorder(12, 14, 12, 14));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtProjectId = new JTextField();
        txtProjectId.putClientProperty("JTextField.placeholderText", "e.g. 1 or P-001");
        txtProjectName = new JTextField();
        txtStartDate = new JTextField();
        txtStartDate.putClientProperty("JTextField.placeholderText", "dd/mm/yyyy");
        txtEndDate = new JTextField();
        txtEndDate.putClientProperty("JTextField.placeholderText", "dd/mm/yyyy");
        cmbStatus = new JComboBox<>(new String[]{"In Progress", "Completed"});
        cmbEngineer = new JComboBox<>();
        cmbBuilding = new JComboBox<>();

        int row = 0;
        addFormRow(fieldsPanel, gbc, row++, "Project ID:", txtProjectId);
        addFormRow(fieldsPanel, gbc, row++, "Project Name:", txtProjectName);
        addFormRow(fieldsPanel, gbc, row++, "Start Date:", txtStartDate);
        addFormRow(fieldsPanel, gbc, row++, "End Date:", txtEndDate);
        addFormRow(fieldsPanel, gbc, row++, "Status:", cmbStatus);
        addFormRow(fieldsPanel, gbc, row++, "Lead Engineer:", cmbEngineer);
        addFormRow(fieldsPanel, gbc, row++, "Building:", cmbBuilding);

        gbc.gridy = row;
        gbc.weighty = 1.0;
        fieldsPanel.add(Box.createGlue(), gbc);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_BLUE),
                new EmptyBorder(10, 12, 10, 12)
        ));

        btnSave = new JButton("Save", new SaveDiskIcon(14, 14, Color.WHITE));
        btnSave.setIconTextGap(6);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSave.setBackground(PRIMARY_BLUE);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.setPreferredSize(new Dimension(0, 36));
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.putClientProperty("JButton.buttonType", "roundRect");
        btnSave.addActionListener(e -> saveProject());

        JButton btnCancel = new JButton("Cancel", new CancelCrossIcon(12, 12, SIDEBAR_BG));
        btnCancel.setIconTextGap(6);
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCancel.setBackground(TABLE_HEADER_BG);
        btnCancel.setForeground(SIDEBAR_BG);
        btnCancel.setFocusPainted(false);
        btnCancel.setPreferredSize(new Dimension(0, 36));
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancel.putClientProperty("JButton.buttonType", "roundRect");
        btnCancel.addActionListener(e -> prepareAddForm());

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);

        card.add(header, BorderLayout.NORTH);
        card.add(fieldsPanel, BorderLayout.CENTER);
        card.add(btnPanel, BorderLayout.SOUTH);
        return card;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.38;
        gbc.weighty = 0;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(SIDEBAR_BG);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.62;
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setPreferredSize(new Dimension(145, 30));
        panel.add(field, gbc);
    }

    private void loadEmployees() {
        cmbEngineer.removeAllItems();
        if (connection == null) return;
        String sql = "SELECT EmployeeID, TRIM(CONCAT(FirstName, ' ', LastName)) AS FullName "
                + "FROM Employees ORDER BY EmployeeID";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                cmbEngineer.addItem(new EmployeeItem(rs.getInt("EmployeeID"), rs.getString("FullName")));
            }
        } catch (SQLException ex) {
            showError("Could not load employees:\n" + ex.getMessage());
        }
    }

    private void loadBuildings() {
        cmbBuilding.removeAllItems();
        if (connection == null) return;
        String sql = "SELECT BuildingID, BuildingName FROM Buildings ORDER BY BuildingID";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                cmbBuilding.addItem(new BuildingItem(rs.getInt("BuildingID"), rs.getString("BuildingName")));
            }
        } catch (SQLException ex) {
            showError("Could not load buildings:\n" + ex.getMessage());
        }
    }

    private void loadProjects() {
        try {
            allProjects = projectDAO.getProjects();
            updateStats();
            filterTable();
        } catch (SQLException ex) {
            showError("Could not load projects:\n" + ex.getMessage());
        }
    }

    private void updateStats() {
        int total = allProjects.size();
        int completed = 0;
        int inProgress = 0;
        for (InstallationProject p : allProjects) {
            if ("Completed".equalsIgnoreCase(p.getStatus())) {
                completed++;
            } else {
                inProgress++;
            }
        }
        lblTotalProjects.setText(String.valueOf(total));
        lblCompletedProjects.setText(String.valueOf(completed));
        lblInProgressProjects.setText(String.valueOf(inProgress));
    }

    private void filterTable() {
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<InstallationProject> filtered = new ArrayList<>();
        for (InstallationProject p : allProjects) {
            String code = formatProjectCode(p.getProjectId()).toLowerCase(Locale.ROOT);
            String name = p.getProjectName() != null ? p.getProjectName().toLowerCase(Locale.ROOT) : "";
            String eng = formatEmpCode(p.getLeadEngineerId()).toLowerCase(Locale.ROOT);
            String bld = formatBldCode(p.getBuildingId()).toLowerCase(Locale.ROOT);
            if (query.isEmpty() || code.contains(query) || name.contains(query)
                    || eng.contains(query) || bld.contains(query)) {
                filtered.add(p);
            }
        }
        renderTable(filtered);
    }

    private void renderTable(List<InstallationProject> list) {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        tableModel.setRowCount(0);
        for (InstallationProject p : list) {
            tableModel.addRow(new Object[]{
                formatProjectCode(p.getProjectId()),
                p.getProjectName(),
                p.getStartDate() != null ? p.getStartDate().format(DATE_FMT) : "—",
                p.getExpectedEndDate() != null ? p.getExpectedEndDate().format(DATE_FMT) : "—",
                p.getStatus(),
                formatEmpCode(p.getLeadEngineerId()),
                formatBldCode(p.getBuildingId()),
                ""
            });
        }
    }

    private void prepareAddForm() {
        isEditMode = false;
        formHeaderTitle.setText("Project Details");
        btnSave.setText("Save");

        try {
            txtProjectId.setText(String.valueOf(projectDAO.getNextProjectId()));
            txtProjectId.setEditable(false);
        } catch (SQLException ex) {
            txtProjectId.setText("");
            txtProjectId.setEditable(true);
        }

        txtProjectName.setText("");
        txtStartDate.setText("");
        txtEndDate.setText("");
        cmbStatus.setSelectedIndex(0);
        if (cmbEngineer.getItemCount() > 0) cmbEngineer.setSelectedIndex(0);
        if (cmbBuilding.getItemCount() > 0) cmbBuilding.setSelectedIndex(0);
        txtProjectName.requestFocus();
    }

    private void populateFormForEdit(InstallationProject p) {
        isEditMode = true;
        formHeaderTitle.setText("Edit " + formatProjectCode(p.getProjectId()));
        btnSave.setText("Update");
        txtProjectId.setText(String.valueOf(p.getProjectId()));
        txtProjectId.setEditable(false);
        txtProjectName.setText(p.getProjectName());
        txtStartDate.setText(p.getStartDate().format(DATE_FMT));
        txtEndDate.setText(p.getExpectedEndDate().format(DATE_FMT));
        cmbStatus.setSelectedItem(p.getStatus());

        for (int i = 0; i < cmbEngineer.getItemCount(); i++) {
            if (cmbEngineer.getItemAt(i).getId() == p.getLeadEngineerId()) {
                cmbEngineer.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cmbBuilding.getItemCount(); i++) {
            if (cmbBuilding.getItemAt(i).getId() == p.getBuildingId()) {
                cmbBuilding.setSelectedIndex(i);
                break;
            }
        }
    }

    private void saveProject() {
        try {
            int projectId = parseProjectId(txtProjectId.getText());
            String projectName = txtProjectName.getText().trim();
            LocalDate startDate = parseFlexibleDate(txtStartDate.getText().trim(), "Start Date");
            LocalDate endDate = parseFlexibleDate(txtEndDate.getText().trim(), "End Date");
            String status = (String) cmbStatus.getSelectedItem();

            EmployeeItem eng = (EmployeeItem) cmbEngineer.getSelectedItem();
            BuildingItem bld = (BuildingItem) cmbBuilding.getSelectedItem();

            if (eng == null || bld == null) {
                showError("Please select both a Lead Engineer and a Building.");
                return;
            }

            InstallationProject project = new InstallationProject(
                    projectId, projectName, startDate, endDate, status, eng.getId(), bld.getId()
            );

            boolean ok = isEditMode ? projectDAO.updateProject(project) : projectDAO.addProject(project);
            if (ok) {
                JOptionPane.showMessageDialog(
                        this,
                        isEditMode ? "Project updated successfully!" : "Project added successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
                loadProjects();
                prepareAddForm();
            }
        } catch (NumberFormatException ex) {
            showError("Project ID must be a valid positive number.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            String state = ex.getSQLState();
            String msg = switch (state != null ? state : "") {
                case "23505" -> "Project ID already exists.";
                case "23503" -> "Selected Lead Engineer or Building does not exist.";
                case "23514" -> "Database constraint violated (End Date must be on or after Start Date).";
                default -> "Database error:\n" + ex.getMessage();
            };
            showError(msg);
        }
    }

    private LocalDate parseFlexibleDate(String raw, String fieldLabel) {
        if (raw.isEmpty()) {
            throw new IllegalArgumentException(fieldLabel + " is required.");
        }
        try {
            return raw.contains("/") ? LocalDate.parse(raw, DATE_FMT) : LocalDate.parse(raw);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(fieldLabel + " must be in format dd/MM/yyyy (e.g., 01/01/2025).");
        }
    }

    private int parseProjectId(String raw) {
        String cleaned = raw.trim().toUpperCase(Locale.ROOT);
        if (cleaned.startsWith("P-")) {
            cleaned = cleaned.substring(2).trim();
        }
        return Integer.parseInt(cleaned);
    }

    private String formatProjectCode(int id) {
        return String.format("P-%03d", id);
    }

    private String formatEmpCode(int id) {
        return String.format("E-%03d", id);
    }

    private String formatBldCode(int id) {
        return String.format("B-%03d", id);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String status = value != null ? value.toString() : "";
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));

            if ("Completed".equalsIgnoreCase(status)) {
                lbl.setForeground(new Color(21, 128, 61));
            } else {
                lbl.setForeground(PRIMARY_BLUE);
            }
            return lbl;
        }
    }

    private class ActionCellRenderer extends JPanel implements TableCellRenderer {
        ActionCellRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 4, 8));
            setOpaque(true);
            add(createMiniBtn("✎", PRIMARY_BLUE));
            add(createMiniIconBtn(new TrashBinIcon(12, 12, Color.WHITE), DANGER_RED));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            return this;
        }
    }

    private class ActionCellEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 8));
        private int currentRow;

        ActionCellEditor() {
            panel.setBackground(Color.WHITE);
            JButton editBtn = createMiniBtn("✎", PRIMARY_BLUE);
            JButton delBtn = createMiniIconBtn(new TrashBinIcon(12, 12, Color.WHITE), DANGER_RED);

            editBtn.addActionListener(e -> {
                String code = String.valueOf(tableModel.getValueAt(currentRow, 0));
                fireEditingStopped();
                try {
                    int id = parseProjectId(code);
                    InstallationProject p = projectDAO.getProjectById(id);
                    if (p != null) {
                        populateFormForEdit(p);
                    }
                } catch (SQLException ex) {
                    showError(ex.getMessage());
                }
            });

            delBtn.addActionListener(e -> {
                String code = String.valueOf(tableModel.getValueAt(currentRow, 0));
                fireEditingStopped();
                int id = parseProjectId(code);
                int confirm = JOptionPane.showConfirmDialog(InstallationProjectsForm.this,
                        "Are you sure you want to delete Project " + formatProjectCode(id) + "?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        if (projectDAO.deleteProject(id)) {
                            JOptionPane.showMessageDialog(
                                    InstallationProjectsForm.this,
                                    "Project deleted successfully.",
                                    "Deleted",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                            loadProjects();
                            prepareAddForm();
                        }
                    } catch (SQLException ex) {
                        String msg = "23503".equals(ex.getSQLState())
                                ? "Cannot delete this project because elevators are linked to it."
                                : "Cannot delete:\n" + ex.getMessage();
                        showError(msg);
                    }
                }
            });

            panel.add(editBtn);
            panel.add(delBtn);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.currentRow = row;
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }

    private JButton createMiniBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setPreferredSize(new Dimension(26, 25));
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setFocusPainted(false);
        return btn;
    }

    private JButton createMiniIconBtn(Icon icon, Color bg) {
        JButton btn = new JButton(icon);
        btn.setBackground(bg);
        btn.setPreferredSize(new Dimension(26, 25));
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setFocusPainted(false);
        return btn;
    }

    private static class EmployeeItem {
        private final int id;
        private final String name;

        EmployeeItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        int getId() { return id; }

        @Override
        public String toString() {
            return name + " (E-" + String.format("%03d", id) + ")";
        }
    }

    private static class BuildingItem {
        private final int id;
        private final String name;

        BuildingItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        int getId() { return id; }

        @Override
        public String toString() {
            return name + " (B-" + String.format("%03d", id) + ")";
        }
    }

    private static class BriefcaseIcon implements Icon {
        private final int w, h;
        private final Color color;
        BriefcaseIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x + w / 2 - 5, y + 2, 10, 5, 3, 3);
            g2.fillRoundRect(x + 2, y + 6, w - 4, h - 8, 5, 5);
            g2.setColor(Color.WHITE);
            g2.fillRect(x + 2, y + h / 2 + 1, w - 4, 2);
            g2.fillRect(x + w / 2 - 2, y + h / 2 - 1, 4, 5);
            g2.dispose();
        }
    }

    private static class CheckCircleIcon implements Icon {
        private final int w, h;
        private final Color color;
        CheckCircleIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x + 2, y + 2, w - 4, h - 4);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 8, y + h / 2, x + 12, y + h / 2 + 4);
            g2.drawLine(x + 12, y + h / 2 + 4, x + w - 8, y + 9);
            g2.dispose();
        }
    }

    private static class ClockProgressIcon implements Icon {
        private final int w, h;
        private final Color color;
        ClockProgressIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawOval(x + 2, y + 2, w - 4, h - 4);
            int cx = x + w / 2;
            int cy = y + h / 2;
            g2.drawLine(cx, cy, cx, cy - 6);
            g2.drawLine(cx, cy, cx + 5, cy + 2);
            g2.dispose();
        }
    }

    private static class InfoCircleIcon implements Icon {
        private final int w, h;
        private final Color color;
        InfoCircleIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x + 1, y + 1, w - 2, h - 2);
            g2.setColor(PRIMARY_BLUE);
            g2.fillOval(x + w / 2 - 1, y + 4, 2, 2);
            g2.fillRect(x + w / 2 - 1, y + 7, 2, 5);
            g2.dispose();
        }
    }

    private static class SearchGlassIcon implements Icon {
        private final int w, h;
        private final Color color;
        SearchGlassIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawOval(x + 2, y + 2, 9, 9);
            g2.drawLine(x + 10, y + 10, x + 14, y + 14);
            g2.dispose();
        }
    }

    private static class SaveDiskIcon implements Icon {
        private final int w, h;
        private final Color color;
        SaveDiskIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x + 1, y + 1, w - 2, h - 2, 2, 2);
            g2.fillRect(x + 4, y + 1, w - 8, 4);
            g2.dispose();
        }
    }

    private static class CancelCrossIcon implements Icon {
        private final int w, h;
        private final Color color;
        CancelCrossIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 2, y + 2, x + w - 2, y + h - 2);
            g2.drawLine(x + w - 2, y + 2, x + 2, y + h - 2);
            g2.dispose();
        }
    }

    private static class TrashBinIcon implements Icon {
        private final int w, h;
        private final Color color;
        TrashBinIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 2, y + 3, x + w - 2, y + 3);
            g2.drawLine(x + 4, y + 1, x + w - 4, y + 1);
            g2.drawRect(x + 3, y + 4, w - 6, h - 5);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> {
            try {
                Connection conn = DBConnection.getConnection();
                new InstallationProjectsForm(conn).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Database connection error: " + e.getMessage());
            }
        });
    }
}
