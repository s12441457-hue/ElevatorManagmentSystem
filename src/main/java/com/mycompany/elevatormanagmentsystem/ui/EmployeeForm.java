package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.dao.EmployeeDAO;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.Employee;
import com.mycompany.elevatormanagmentsystem.ui.components.SidebarPanel;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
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

public class EmployeeForm extends JFrame {

    private final Connection connection;
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private List<Employee> allEmployees = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;

    private JLabel lblTotalEmployees;
    private JLabel lblWithInsurance;
    private JLabel lblManagers;

    private JPanel rightFormCard;
    private JLabel formHeaderTitle;
    private JTextField txtId, txtFirst, txtMiddle, txtLast, txtSsn, txtSalary;
    private JTextField txtPhone, txtEmail, txtHireDate, txtCity, txtStreet;
    private JTextField txtInsuranceCo, txtPolicyNo;
    private JComboBox<String> cmbJobTitle;
    private JComboBox<String> cmbSupervisor;
    private JButton btnSave;
    private boolean isEditMode = false;

    private static final Color SIDEBAR_BG = new Color(18, 63, 119);
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);
    private static final Color CONTENT_BG = new Color(240, 245, 252);
    private static final Color TABLE_HEADER_BG = new Color(226, 236, 249);
    private static final Color BORDER_BLUE = new Color(206, 221, 240);
    private static final Color DANGER_RED = new Color(220, 53, 69);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public EmployeeForm() {
        this(getSafeConnection());
    }

    public EmployeeForm(Connection connection) {
        this.connection = connection;

        setTitle("Elevator Management System");
        setSize(1200, 740);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(new SidebarPanel(this, "Employees", this.connection), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        loadEmployees();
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
        searchField.putClientProperty("JTextField.placeholderText", "Search by name, SSN, job title, or ID...");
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

        JButton addButton = new JButton("+  Add Employee");
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addButton.setBackground(PRIMARY_BLUE);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setPreferredSize(new Dimension(155, 38));
        addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButton.putClientProperty("JButton.buttonType", "roundRect");
        addButton.addActionListener(e -> prepareAddForm());

        toolbar.add(searchBox, BorderLayout.CENTER);
        toolbar.add(addButton, BorderLayout.EAST);

        topSection.add(toolbar, BorderLayout.SOUTH);

        JPanel centerBody = new JPanel(new BorderLayout(16, 0));
        centerBody.setOpaque(false);

        JPanel leftColumn = new JPanel(new BorderLayout(0, 14));
        leftColumn.setOpaque(false);
        leftColumn.add(createTableCard(), BorderLayout.CENTER);
        leftColumn.add(createStatsRow(), BorderLayout.SOUTH);

        rightFormCard = createRightFormCard();

        centerBody.add(leftColumn, BorderLayout.CENTER);
        centerBody.add(rightFormCard, BorderLayout.EAST);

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

        JLabel iconLbl = new JLabel(new HeaderUsersIcon(34, 30, PRIMARY_BLUE));

        JLabel titleLbl = new JLabel("Employees Management");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(SIDEBAR_BG);

        JLabel subLbl = new JLabel("Manage staff profiles, roles, insurance, and supervision hierarchy");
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
            "ID", "Full Name", "Job Title", "Phone", "Email",
            "Hire Date", "Insurance Co.", "Policy No.", "Supervisor", "Actions"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 9;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(42);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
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
        for (int i = 0; i < 9; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(95);
        table.getColumnModel().getColumn(4).setPreferredWidth(115);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(80);
        table.getColumnModel().getColumn(7).setPreferredWidth(70);
        table.getColumnModel().getColumn(8).setPreferredWidth(65);

        table.getColumnModel().getColumn(9).setCellRenderer(new ActionCellRenderer());
        table.getColumnModel().getColumn(9).setCellEditor(new ActionCellEditor());
        table.getColumnModel().getColumn(9).setMinWidth(78);
        table.getColumnModel().getColumn(9).setMaxWidth(78);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        tableCard.add(scrollPane, BorderLayout.CENTER);
        return tableCard;
    }

    private JPanel createStatsRow() {
        JPanel container = new JPanel(new BorderLayout(10, 0));
        container.setOpaque(false);
        container.setPreferredSize(new Dimension(0, 86));

        JPanel cardsGrid = new JPanel(new GridLayout(1, 3, 10, 0));
        cardsGrid.setOpaque(false);

        lblTotalEmployees = new JLabel("0");
        lblWithInsurance = new JLabel("0");
        lblManagers = new JLabel("0");

        cardsGrid.add(createStatCard("👥", lblTotalEmployees, "Total Employees"));
        cardsGrid.add(createStatCard("🛡️", lblWithInsurance, "With Insurance"));
        cardsGrid.add(createStatCard("👷", lblManagers, "Managers"));

        JLabel teamIllustration = new JLabel(new TeamGroupIcon(100, 70, PRIMARY_BLUE), SwingConstants.CENTER);
        teamIllustration.setPreferredSize(new Dimension(100, 0));

        container.add(cardsGrid, BorderLayout.CENTER);
        container.add(teamIllustration, BorderLayout.EAST);
        return container;
    }

    private JPanel createStatCard(String icon, JLabel numberLabel, String subtitle) {
        JPanel card = new JPanel(new BorderLayout(8, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(12, 10, 12, 8)
        ));

        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        iconLbl.setForeground(PRIMARY_BLUE);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        numberLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        numberLabel.setForeground(SIDEBAR_BG);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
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
        card.setPreferredSize(new Dimension(275, 0));
        card.setBorder(new LineBorder(BORDER_BLUE, 1, true));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        header.setBackground(PRIMARY_BLUE);
        formHeaderTitle = new JLabel("Add Employee", new AddUserIcon(16, 16, Color.WHITE), SwingConstants.LEFT);
        formHeaderTitle.setIconTextGap(8);
        formHeaderTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formHeaderTitle.setForeground(Color.WHITE);
        header.add(formHeaderTitle);

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setBackground(Color.WHITE);
        fieldsPanel.setBorder(new EmptyBorder(10, 12, 10, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = new JTextField();
        txtFirst = new JTextField();
        txtMiddle = new JTextField();
        txtLast = new JTextField();
        txtSsn = new JTextField();
        cmbJobTitle = new JComboBox<>(new String[]{"Engineer", "Technician", "Manager", "Accountant", "Supervisor"});
        cmbJobTitle.setEditable(true);
        txtSalary = new JTextField();
        txtPhone = new JTextField();
        txtEmail = new JTextField();
        txtHireDate = new JTextField();
        txtHireDate.putClientProperty("JTextField.placeholderText", "dd/mm/yyyy");
        txtCity = new JTextField();
        txtStreet = new JTextField();
        txtInsuranceCo = new JTextField();
        txtPolicyNo = new JTextField();
        cmbSupervisor = new JComboBox<>(new String[]{"None"});

        int row = 0;
        addFormRow(fieldsPanel, gbc, row++, "Employee ID:", txtId);
        addFormRow(fieldsPanel, gbc, row++, "First Name:", txtFirst);
        addFormRow(fieldsPanel, gbc, row++, "Middle Name:", txtMiddle);
        addFormRow(fieldsPanel, gbc, row++, "Last Name:", txtLast);
        addFormRow(fieldsPanel, gbc, row++, "SSN:", txtSsn);
        addFormRow(fieldsPanel, gbc, row++, "Job Title:", cmbJobTitle);
        addFormRow(fieldsPanel, gbc, row++, "Salary:", txtSalary);
        addFormRow(fieldsPanel, gbc, row++, "Phone:", txtPhone);
        addFormRow(fieldsPanel, gbc, row++, "Email:", txtEmail);
        addFormRow(fieldsPanel, gbc, row++, "Hire Date:", txtHireDate);
        addFormRow(fieldsPanel, gbc, row++, "City:", txtCity);
        addFormRow(fieldsPanel, gbc, row++, "Street:", txtStreet);
        addFormRow(fieldsPanel, gbc, row++, "Insurance Co.:", txtInsuranceCo);
        addFormRow(fieldsPanel, gbc, row++, "Policy No.:", txtPolicyNo);
        addFormRow(fieldsPanel, gbc, row++, "Supervisor:", cmbSupervisor);

        JScrollPane formScroll = new JScrollPane(fieldsPanel);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getVerticalScrollBar().setUnitIncrement(12);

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
        btnSave.setPreferredSize(new Dimension(0, 34));
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.putClientProperty("JButton.buttonType", "roundRect");
        btnSave.addActionListener(e -> saveEmployee());

        JButton btnCancel = new JButton("Cancel", new CancelCrossIcon(12, 12, SIDEBAR_BG));
        btnCancel.setIconTextGap(6);
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCancel.setBackground(TABLE_HEADER_BG);
        btnCancel.setForeground(SIDEBAR_BG);
        btnCancel.setFocusPainted(false);
        btnCancel.setPreferredSize(new Dimension(0, 34));
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancel.putClientProperty("JButton.buttonType", "roundRect");
        btnCancel.addActionListener(e -> prepareAddForm());

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);

        card.add(header, BorderLayout.NORTH);
        card.add(formScroll, BorderLayout.CENTER);
        card.add(btnPanel, BorderLayout.SOUTH);
        return card;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.38;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(SIDEBAR_BG);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.62;
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setPreferredSize(new Dimension(130, 27));
        panel.add(field, gbc);
    }

    private void refreshSupervisorOptions(Integer currentEmployeeId) {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement("None");
        for (Employee e : allEmployees) {
            if (currentEmployeeId == null || e.getEmployeeId() != currentEmployeeId) {
                model.addElement(formatEmpCode(e.getEmployeeId()));
            }
        }
        cmbSupervisor.setModel(model);
    }

    private void prepareAddForm() {
        isEditMode = false;
        formHeaderTitle.setText("Add Employee");
        formHeaderTitle.setIcon(new AddUserIcon(16, 16, Color.WHITE));
        btnSave.setText("Save");
        btnSave.setIcon(new SaveDiskIcon(14, 14, Color.WHITE));

        try {
            txtId.setText(String.valueOf(employeeDAO.getNextEmployeeId()));
            txtId.setEditable(false);
        } catch (SQLException ex) {
            txtId.setText("");
            txtId.setEditable(true);
        }

        txtFirst.setText("");
        txtMiddle.setText("");
        txtLast.setText("");
        txtSsn.setText("");
        cmbJobTitle.setSelectedIndex(0);
        txtSalary.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtHireDate.setText("");
        txtCity.setText("");
        txtStreet.setText("");
        txtInsuranceCo.setText("");
        txtPolicyNo.setText("");
        refreshSupervisorOptions(null);
        cmbSupervisor.setSelectedIndex(0);
        txtFirst.requestFocus();
    }

    private void populateFormForEdit(Employee emp) {
        isEditMode = true;
        formHeaderTitle.setText("Edit Employee " + formatEmpCode(emp.getEmployeeId()));
        formHeaderTitle.setIcon(new EditPencilIcon(14, 14, Color.WHITE));
        btnSave.setText("Update");
        btnSave.setIcon(new SaveDiskIcon(14, 14, Color.WHITE));
        txtId.setText(String.valueOf(emp.getEmployeeId()));
        txtId.setEditable(false);
        txtFirst.setText(emp.getFirstName() != null ? emp.getFirstName() : "");
        txtMiddle.setText(emp.getMiddleName() != null ? emp.getMiddleName() : "");
        txtLast.setText(emp.getLastName() != null ? emp.getLastName() : "");
        txtSsn.setText(emp.getSsn() != null ? emp.getSsn() : "");
        cmbJobTitle.setSelectedItem(emp.getJobTitle() != null ? emp.getJobTitle() : "Engineer");
        txtSalary.setText(emp.getSalary() != null ? emp.getSalary().toPlainString() : "");
        txtPhone.setText(emp.getPhone() != null ? emp.getPhone() : "");
        txtEmail.setText(emp.getEmail() != null ? emp.getEmail() : "");
        txtHireDate.setText(emp.getHireDate() != null ? emp.getHireDate().format(DATE_FMT) : "");
        txtCity.setText(emp.getCity() != null ? emp.getCity() : "");
        txtStreet.setText(emp.getStreet() != null ? emp.getStreet() : "");
        txtInsuranceCo.setText(emp.getInsuranceCompany() != null ? emp.getInsuranceCompany() : "");
        txtPolicyNo.setText(emp.getInsurancePolicyNo() != null ? emp.getInsurancePolicyNo() : "");

        refreshSupervisorOptions(emp.getEmployeeId());
        if (emp.getSupervisorId() != null) {
            cmbSupervisor.setSelectedItem(formatEmpCode(emp.getSupervisorId()));
        } else {
            cmbSupervisor.setSelectedIndex(0);
        }
    }

    private int parseEmpId(String raw) throws NumberFormatException {
        String cleaned = raw.trim().toUpperCase(Locale.ROOT);
        if (cleaned.startsWith("E-")) {
            cleaned = cleaned.substring(2).trim();
        }
        return Integer.parseInt(cleaned);
    }

    private String formatEmpCode(int id) {
        return String.format("E-%03d", id);
    }

    private void saveEmployee() {
        try {
            int id = parseEmpId(txtId.getText());
            String first = txtFirst.getText().trim();
            String middle = txtMiddle.getText().trim();
            String last = txtLast.getText().trim();
            String ssn = txtSsn.getText().trim();
            String job = cmbJobTitle.getSelectedItem() != null ? cmbJobTitle.getSelectedItem().toString().trim() : "";
            BigDecimal salary = new BigDecimal(txtSalary.getText().trim());
            String phone = txtPhone.getText().trim();

            if (id <= 0 || salary.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Employee ID and Salary must be positive values.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (first.isEmpty() || last.isEmpty() || ssn.isEmpty() || job.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all required fields (ID, First Name, Last Name, SSN, Job Title, Salary, Phone).",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String dateStr = txtHireDate.getText().trim();
            LocalDate hireDate = null;
            if (!dateStr.isEmpty()) {
                hireDate = dateStr.contains("/") ? LocalDate.parse(dateStr, DATE_FMT) : LocalDate.parse(dateStr);
            }

            String selectedSup = cmbSupervisor.getSelectedItem() != null ? cmbSupervisor.getSelectedItem().toString() : "None";
            Integer supervisorId = "None".equalsIgnoreCase(selectedSup) ? null : parseEmpId(selectedSup);

            if (supervisorId != null && supervisorId == id) {
                JOptionPane.showMessageDialog(this, "An employee cannot be their own supervisor.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Employee emp = new Employee();
            emp.setEmployeeId(id);
            emp.setFirstName(first);
            emp.setMiddleName(middle.isEmpty() ? null : middle);
            emp.setLastName(last);
            emp.setSsn(ssn);
            emp.setJobTitle(job);
            emp.setSalary(salary);
            emp.setPhone(phone);
            emp.setEmail(txtEmail.getText().trim().isEmpty() ? null : txtEmail.getText().trim());
            emp.setHireDate(hireDate);
            emp.setCity(txtCity.getText().trim().isEmpty() ? null : txtCity.getText().trim());
            emp.setStreet(txtStreet.getText().trim().isEmpty() ? null : txtStreet.getText().trim());
            emp.setInsuranceCompany(txtInsuranceCo.getText().trim().isEmpty() ? null : txtInsuranceCo.getText().trim());
            emp.setInsurancePolicyNo(txtPolicyNo.getText().trim().isEmpty() ? null : txtPolicyNo.getText().trim());
            emp.setSupervisorId(supervisorId);

            boolean ok = isEditMode ? employeeDAO.updateEmployee(emp) : employeeDAO.addEmployee(emp);
            if (ok) {
                JOptionPane.showMessageDialog(
                        this,
                        isEditMode ? "Employee updated successfully!" : "Employee added successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
                loadEmployees();
                prepareAddForm();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please check numeric fields (Employee ID, Salary).",
                    "Input Error", JOptionPane.WARNING_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Hire Date must be in format dd/MM/yyyy (e.g., 01/03/2020).",
                    "Date Error", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            String state = ex.getSQLState();
            String msg = switch (state != null ? state : "") {
                case "23505" -> "Employee ID, SSN, or Insurance Policy No. already exists.";
                case "23503" -> "Selected Supervisor ID does not exist.";
                case "23514" -> "Database constraint violated (check salary or self-supervision rules).";
                default -> "Database error:\n" + ex.getMessage();
            };
            JOptionPane.showMessageDialog(this, msg, "SQL Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadEmployees() {
        try {
            allEmployees = employeeDAO.getAllEmployees();
            refreshSupervisorOptions(isEditMode && !txtId.getText().trim().isEmpty() ? parseEmpId(txtId.getText()) : null);
            updateStats();
            filterTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading employees:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStats() {
        int total = allEmployees.size();
        int insured = 0;
        int managers = 0;
        for (Employee e : allEmployees) {
            if (e.getInsuranceCompany() != null && !e.getInsuranceCompany().trim().isEmpty()) {
                insured++;
            }
            if (e.getJobTitle() != null && e.getJobTitle().toLowerCase(Locale.ROOT).contains("manager")) {
                managers++;
            }
        }
        lblTotalEmployees.setText(String.valueOf(total));
        lblWithInsurance.setText(String.valueOf(insured));
        lblManagers.setText(String.valueOf(managers));
    }

    private String formatFullName(Employee e) {
        String f = e.getFirstName() != null ? e.getFirstName() : "";
        String l = e.getLastName() != null ? " " + e.getLastName() : "";
        return (f + l).trim();
    }

    private void filterTable() {
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<Employee> filtered = new ArrayList<>();
        for (Employee e : allEmployees) {
            String fullName = formatFullName(e).toLowerCase(Locale.ROOT);
            String ssn = e.getSsn() != null ? e.getSsn().toLowerCase(Locale.ROOT) : "";
            String job = e.getJobTitle() != null ? e.getJobTitle().toLowerCase(Locale.ROOT) : "";
            String id = String.valueOf(e.getEmployeeId());
            String code = formatEmpCode(e.getEmployeeId()).toLowerCase(Locale.ROOT);
            if (query.isEmpty() || fullName.contains(query) || ssn.contains(query)
                    || job.contains(query) || id.contains(query) || code.contains(query)) {
                filtered.add(e);
            }
        }
        renderTable(filtered);
    }

    private void renderTable(List<Employee> list) {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        tableModel.setRowCount(0);
        for (Employee e : list) {
            tableModel.addRow(new Object[]{
                formatEmpCode(e.getEmployeeId()),
                formatFullName(e),
                e.getJobTitle(),
                e.getPhone(),
                e.getEmail() != null ? e.getEmail() : "—",
                e.getHireDate() != null ? e.getHireDate().format(DATE_FMT) : "—",
                e.getInsuranceCompany() != null && !e.getInsuranceCompany().isEmpty() ? e.getInsuranceCompany() : "—",
                e.getInsurancePolicyNo() != null && !e.getInsurancePolicyNo().isEmpty() ? e.getInsurancePolicyNo() : "—",
                e.getSupervisorId() != null ? formatEmpCode(e.getSupervisorId()) : "—",
                ""
            });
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
                String codeOrId = String.valueOf(tableModel.getValueAt(currentRow, 0));
                fireEditingStopped();
                try {
                    int id = parseEmpId(codeOrId);
                    Employee emp = employeeDAO.getEmployeeById(id);
                    if (emp != null) {
                        populateFormForEdit(emp);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(EmployeeForm.this, ex.getMessage());
                }
            });

            delBtn.addActionListener(e -> {
                String codeOrId = String.valueOf(tableModel.getValueAt(currentRow, 0));
                fireEditingStopped();
                int id = parseEmpId(codeOrId);
                int confirm = JOptionPane.showConfirmDialog(EmployeeForm.this,
                        "Are you sure you want to delete Employee " + formatEmpCode(id) + "?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        if (employeeDAO.deleteEmployee(id)) {
                            JOptionPane.showMessageDialog(
                                    EmployeeForm.this,
                                    "Employee deleted successfully.",
                                    "Deleted",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                            loadEmployees();
                            if (!isEditMode) {
                                prepareAddForm();
                            }
                        }
                    } catch (SQLException ex) {
                        String msg = "23503".equals(ex.getSQLState())
                                ? "Cannot delete this employee because they supervise other employees or are linked to projects/visits."
                                : "Cannot delete:\n" + ex.getMessage();
                        JOptionPane.showMessageDialog(EmployeeForm.this, msg,
                                "Delete Restricted", JOptionPane.ERROR_MESSAGE);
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

    private static class HeaderUsersIcon implements Icon {
        private final int w, h;
        private final Color color;

        HeaderUsersIcon(int w, int h, Color color) {
            this.w = w;
            this.h = h;
            this.color = color;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x + 4, y + 3, 10, 10);
            g2.fillArc(x + 1, y + 14, 16, 13, 0, 180);
            g2.fillOval(x + 18, y + 6, 9, 9);
            g2.fillArc(x + 16, y + 16, 14, 11, 0, 180);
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

    private static class AddUserIcon implements Icon {
        private final int w, h;
        private final Color color;
        AddUserIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x + 3, y + 2, 5, 5);
            g2.fillArc(x + 1, y + 8, 9, 7, 0, 180);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 12, y + 4, x + 12, y + 10);
            g2.drawLine(x + 9, y + 7, x + 15, y + 7);
            g2.dispose();
        }
    }

    private static class EditPencilIcon implements Icon {
        private final int w, h;
        private final Color color;
        EditPencilIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
            g2.drawLine(x + w - 3, y + 3, x + 5, y + h - 5);
            int[] px = {x + 5, x + 2, x + 7};
            int[] py = {y + h - 5, y + h - 2, y + h - 3};
            g2.fillPolygon(px, py, 3);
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

    private static class TeamGroupIcon implements Icon {
        private final int w, h;
        private final Color color;
        TeamGroupIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 130));
            g2.fillOval(x + 14, y + 18, 12, 12);
            g2.fillArc(x + 8, y + 32, 24, 22, 0, 180);
            g2.fillOval(x + 84, y + 18, 12, 12);
            g2.fillArc(x + 78, y + 32, 24, 22, 0, 180);

            g2.setColor(color);
            g2.fillOval(x + 47, y + 10, 16, 16);
            g2.fillArc(x + 39, y + 28, 32, 26, 0, 180);

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new EmployeeForm().setVisible(true));
    }
}