package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.dao.ElevatorDAO;
import com.mycompany.elevatormanagmentsystem.dao.EmployeeDAO;
import com.mycompany.elevatormanagmentsystem.dao.MaintenanceVisitDAO;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.Elevator;
import com.mycompany.elevatormanagmentsystem.model.Employee;
import com.mycompany.elevatormanagmentsystem.model.MaintenanceVisit;
import com.mycompany.elevatormanagmentsystem.ui.components.ReportExportUtil;
import com.mycompany.elevatormanagmentsystem.ui.components.SidebarPanel;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

public class MaintenanceVisitForm extends JFrame {

    private final Connection connection;
    private final MaintenanceVisitDAO maintenanceDAO = new MaintenanceVisitDAO();
    private final ElevatorDAO elevatorDAO = new ElevatorDAO();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    private List<MaintenanceVisit> allVisits = new ArrayList<>();
    private List<MaintenanceVisit> displayedVisits = new ArrayList<>();
    private final Map<Integer, String> elevatorLabels = new HashMap<>();
    private final Map<Integer, String> technicianLabels = new HashMap<>();

    private static final Color SIDEBAR_BG = new Color(18, 63, 119);
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);
    private static final Color CONTENT_BG = new Color(240, 245, 252);
    private static final Color TABLE_HEADER_BG = new Color(226, 236, 249);
    private static final Color BORDER_BLUE = new Color(206, 221, 240);
    private static final Color DANGER_RED = new Color(220, 53, 69);

    private static final DateTimeFormatter DISPLAY_DATE_FMT =
            DateTimeFormatter.ofPattern("MM/dd/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    private JLabel lblTotalVisits;
    private JLabel lblCompleted;
    private JLabel lblUpcoming;
    private JLabel lblTotalCost;

    private JTextField searchField;
    private JLabel formTitleLabel;
    private JTextField maintenanceIdField;
    private JTextField startDateField;
    private JTextField endDateField;
    private JTextField visitDateField;
    private JComboBox<String> maintenanceTypeCombo;
    private JComboBox<Elevator> elevatorComboBox;
    private JComboBox<Employee> employeeComboBox;
    private JTextField costField;
    private JTextArea technicalReportArea;
    private JButton btnSave;
    private JButton btnDelete;
    private boolean isEditMode = false;

    private JTable maintenanceTable;
    private DefaultTableModel tableModel;

    public MaintenanceVisitForm() {
        this(getSafeConnection());
    }

    public MaintenanceVisitForm(Connection connection) {
        this.connection = connection;

        setTitle("Elevator Management System");
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(new SidebarPanel(this, "Maintenance", this.connection), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        loadComboBoxes();
        loadMaintenanceVisits();
        clearForm();
    }

    private static Connection getSafeConnection() {
        try {
            return DBConnection.getConnection();
        } catch (SQLException ex) {
            return null;
        }
    }

    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 12));
        main.setBackground(CONTENT_BG);
        main.setBorder(new EmptyBorder(16, 22, 16, 22));

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);

        topSection.add(createHeaderBanner(), BorderLayout.NORTH);
        topSection.add(createStatsRow(), BorderLayout.CENTER);

        JPanel centerSection = new JPanel(new BorderLayout(0, 12));
        centerSection.setOpaque(false);
        centerSection.add(createTableCard(), BorderLayout.CENTER);
        centerSection.add(createBottomFormCard(), BorderLayout.SOUTH);

        main.add(topSection, BorderLayout.NORTH);
        main.add(centerSection, BorderLayout.CENTER);
        return main;
    }

    private JPanel createHeaderBanner() {
        JPanel banner = new JPanel(new BorderLayout(16, 0)) {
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
                new EmptyBorder(11, 18, 11, 18)
        ));

        JPanel titleGroup = new JPanel(new BorderLayout(14, 2));
        titleGroup.setOpaque(false);

        JLabel iconLbl = new JLabel(new WrenchIcon(32, 32, SIDEBAR_BG));
        JLabel titleLbl = new JLabel("Maintenance & Visits");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(SIDEBAR_BG);

        JLabel subLbl = new JLabel("Schedule preventive inspections, emergency repairs, and technician visits");
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLbl.setForeground(PRIMARY_BLUE);

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
        textStack.add(titleLbl);
        textStack.add(subLbl);

        titleGroup.add(iconLbl, BorderLayout.WEST);
        titleGroup.add(textStack, BorderLayout.CENTER);

        JPanel searchBox = new JPanel(new BorderLayout(8, 0));
        searchBox.setBackground(Color.WHITE);
        searchBox.setPreferredSize(new Dimension(250, 36));
        searchBox.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));
        JLabel searchIcon = new JLabel(new SearchGlassIcon(15, 15, PRIMARY_BLUE));
        searchField = new JTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search ID, elevator, type, tech...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchField.setForeground(SIDEBAR_BG);
        searchField.setBorder(BorderFactory.createEmptyBorder());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTable(); }
        });
        searchBox.add(searchIcon, BorderLayout.WEST);
        searchBox.add(searchField, BorderLayout.CENTER);

        JButton exportBtn = new JButton("Export CSV");
        exportBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        exportBtn.setBackground(Color.WHITE);
        exportBtn.setForeground(SIDEBAR_BG);
        exportBtn.setFocusPainted(false);
        exportBtn.setPreferredSize(new Dimension(112, 36));
        exportBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exportBtn.putClientProperty("JButton.buttonType", "roundRect");
        exportBtn.addActionListener(e ->
            ReportExportUtil.exportTableToCSV(this, maintenanceTable, "Maintenance_Visits_Report")
        );

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightControls.setOpaque(false);
        rightControls.add(searchBox);
        rightControls.add(exportBtn);

        JPanel rightSearchWrap = new JPanel(new GridBagLayout());
        rightSearchWrap.setOpaque(false);
        rightSearchWrap.add(rightControls);

        banner.add(titleGroup, BorderLayout.WEST);
        banner.add(rightSearchWrap, BorderLayout.EAST);
        return banner;
    }

    private JPanel createStatsRow() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 14, 0));
        grid.setOpaque(false);
        grid.setPreferredSize(new Dimension(0, 76));

        lblTotalVisits = new JLabel("0");
        lblCompleted = new JLabel("0");
        lblUpcoming = new JLabel("0");
        lblTotalCost = new JLabel("$0.00");

        grid.add(createStatCard(
                new CalendarIcon(28, 28, PRIMARY_BLUE), lblTotalVisits, "Total Visits"));
        grid.add(createStatCard(
                new CheckCircleIcon(28, 28, new Color(34, 160, 92)), lblCompleted, "Completed"));
        grid.add(createStatCard(
                new ClockIcon(28, 28, PRIMARY_BLUE), lblUpcoming, "Upcoming"));
        grid.add(createStatCard(
                new DollarCircleIcon(28, 28, new Color(34, 160, 92)), lblTotalCost, "Total Cost"));

        return grid;
    }

    private JPanel createStatCard(Icon icon, JLabel valueLabel, String subtitle) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(10, 16, 10, 14)));

        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);
        iconLbl.setPreferredSize(new Dimension(34, 34));

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(SIDEBAR_BG);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLbl.setForeground(PRIMARY_BLUE);

        textCol.add(valueLabel);
        textCol.add(Box.createVerticalStrut(2));
        textCol.add(subLbl);

        card.add(iconLbl, BorderLayout.WEST);
        card.add(textCol, BorderLayout.CENTER);
        return card;
    }

    private JPanel createTableCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(BORDER_BLUE, 1, true));

        String[] columns = {
            "Maintenance ID", "Elevator", "Visit Date", "Type", "Technician", "Cost"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        maintenanceTable = new JTable(tableModel);
        maintenanceTable.setRowHeight(36);
        maintenanceTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        maintenanceTable.setShowVerticalLines(false);
        maintenanceTable.setGridColor(CONTENT_BG);
        maintenanceTable.setSelectionBackground(TABLE_HEADER_BG);
        maintenanceTable.setSelectionForeground(SIDEBAR_BG);
        maintenanceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = maintenanceTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(SIDEBAR_BG);
        header.setPreferredSize(new Dimension(0, 38));

        ((DefaultTableCellRenderer) header.getDefaultRenderer())
                .setHorizontalAlignment(SwingConstants.CENTER);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                c.setForeground(SIDEBAR_BG);
                return c;
            }
        };
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 0; i < columns.length; i++) {
            maintenanceTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        maintenanceTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int viewRow = maintenanceTable.getSelectedRow();
                if (viewRow >= 0) {
                    int modelRow = maintenanceTable.convertRowIndexToModel(viewRow);
                    fillFormFromTable(modelRow);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(maintenanceTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);

        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel createBottomFormCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(12, 16, 12, 16)));

        formTitleLabel = new JLabel(
                "Add Maintenance Record",
                new PlusCircleIcon(17, 17, PRIMARY_BLUE),
                SwingConstants.LEFT);
        formTitleLabel.setIconTextGap(8);
        formTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        formTitleLabel.setForeground(SIDEBAR_BG);

        JPanel bodyGrid = new JPanel(new BorderLayout(16, 0));
        bodyGrid.setOpaque(false);

        JPanel fieldsGrid = new JPanel(new GridLayout(2, 4, 14, 8));
        fieldsGrid.setOpaque(false);

        maintenanceIdField = new JTextField();
        maintenanceIdField.putClientProperty("JTextField.placeholderText", "1005");

        startDateField = new JTextField();
        startDateField.putClientProperty("JTextField.placeholderText", "MM/dd/yyyy");

        endDateField = new JTextField();
        endDateField.putClientProperty("JTextField.placeholderText", "MM/dd/yyyy");

        visitDateField = new JTextField();
        visitDateField.putClientProperty("JTextField.placeholderText", "MM/dd/yyyy");

        maintenanceTypeCombo = new JComboBox<>(
                new String[]{"Preventive", "Emergency", "Inspection", "Corrective"});
        maintenanceTypeCombo.setEditable(true);

        elevatorComboBox = new JComboBox<>();
        employeeComboBox = new JComboBox<>();
        configureComboRenderers();

        costField = new JTextField();
        costField.putClientProperty("JTextField.placeholderText", "250.00");

        fieldsGrid.add(createLabeledField("Maintenance ID:", maintenanceIdField));
        fieldsGrid.add(createLabeledField("Start Date:", createDateInput(startDateField)));
        fieldsGrid.add(createLabeledField("Visit Date:", createDateInput(visitDateField)));
        fieldsGrid.add(createLabeledField("Elevator:", elevatorComboBox));

        fieldsGrid.add(createLabeledField("Cost:", createCurrencyInput(costField)));
        fieldsGrid.add(createLabeledField("End Date:", createDateInput(endDateField)));
        fieldsGrid.add(createLabeledField("Maintenance Type:", maintenanceTypeCombo));
        fieldsGrid.add(createLabeledField("Assigned Technician:", employeeComboBox));

        JPanel reportPanel = new JPanel(new BorderLayout(0, 4));
        reportPanel.setOpaque(false);
        reportPanel.setPreferredSize(new Dimension(220, 0));

        JLabel lblReport = new JLabel("Technical Report:");
        lblReport.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblReport.setForeground(SIDEBAR_BG);

        technicalReportArea = new JTextArea(3, 18);
        technicalReportArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        technicalReportArea.setLineWrap(true);
        technicalReportArea.setWrapStyleWord(true);
        technicalReportArea.putClientProperty(
                "JTextArea.placeholderText", "Enter report details...");

        JScrollPane reportScroll = new JScrollPane(technicalReportArea);
        reportScroll.setBorder(new LineBorder(BORDER_BLUE, 1, true));

        reportPanel.add(lblReport, BorderLayout.NORTH);
        reportPanel.add(reportScroll, BorderLayout.CENTER);

        bodyGrid.add(fieldsGrid, BorderLayout.CENTER);
        bodyGrid.add(reportPanel, BorderLayout.EAST);

        JPanel actionsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        actionsBar.setOpaque(false);

        btnSave = new JButton("Save", new SaveDiskIcon(14, 14, Color.WHITE));
        btnSave.setIconTextGap(6);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSave.setBackground(SIDEBAR_BG);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.setPreferredSize(new Dimension(110, 34));
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.putClientProperty("JButton.buttonType", "roundRect");
        btnSave.addActionListener(e -> saveVisit());

        JButton btnCancel = new JButton(
                "Cancel", new CancelCrossIcon(12, 12, SIDEBAR_BG));
        btnCancel.setIconTextGap(6);
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCancel.setBackground(TABLE_HEADER_BG);
        btnCancel.setForeground(SIDEBAR_BG);
        btnCancel.setFocusPainted(false);
        btnCancel.setPreferredSize(new Dimension(110, 34));
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancel.putClientProperty("JButton.buttonType", "roundRect");
        btnCancel.addActionListener(e -> clearForm());

        btnDelete = new JButton(
                "Delete", new TrashBinIcon(13, 13, Color.WHITE));
        btnDelete.setIconTextGap(6);
        btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnDelete.setBackground(DANGER_RED);
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFocusPainted(false);
        btnDelete.setPreferredSize(new Dimension(105, 34));
        btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDelete.putClientProperty("JButton.buttonType", "roundRect");
        btnDelete.setVisible(false);
        btnDelete.addActionListener(e -> deleteVisit());

        actionsBar.add(btnSave);
        actionsBar.add(btnCancel);
        actionsBar.add(btnDelete);

        card.add(formTitleLabel, BorderLayout.NORTH);
        card.add(bodyGrid, BorderLayout.CENTER);
        card.add(actionsBar, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createCurrencyInput(JTextField field) {
        JPanel wrapper = new JPanel(new BorderLayout(4, 0));
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(0, 8, 0, 6)));

        JLabel currencyLbl = new JLabel("$");
        currencyLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        currencyLbl.setForeground(SIDEBAR_BG);

        field.setBorder(BorderFactory.createEmptyBorder());
        field.setOpaque(false);

        wrapper.add(currencyLbl, BorderLayout.WEST);
        wrapper.add(field, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createDateInput(JTextField field) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(new LineBorder(BORDER_BLUE, 1, true));

        field.setBorder(new EmptyBorder(0, 8, 0, 6));
        field.setOpaque(false);

        JButton calBtn = new JButton(
                new MiniCalendarIcon(15, 15, SIDEBAR_BG));
        calBtn.setPreferredSize(new Dimension(28, 26));
        calBtn.setBackground(CONTENT_BG);
        calBtn.setFocusPainted(false);
        calBtn.setBorder(new MatteBorder(0, 1, 0, 0, BORDER_BLUE));
        calBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        calBtn.addActionListener(e -> showDateQuickMenu(calBtn, field));

        wrapper.add(field, BorderLayout.CENTER);
        wrapper.add(calBtn, BorderLayout.EAST);
        return wrapper;
    }

    private void showDateQuickMenu(Component invoker, JTextField targetField) {
        JPopupMenu menu = new JPopupMenu();
        LocalDate today = LocalDate.now();

        JMenuItem todayItem = new JMenuItem(
                "Today (" + today.format(DISPLAY_DATE_FMT) + ")");
        todayItem.addActionListener(ev -> {
            targetField.setText(today.format(DISPLAY_DATE_FMT));
            targetField.requestFocus();
        });

        JMenuItem tomorrowItem = new JMenuItem(
                "Tomorrow (" + today.plusDays(1).format(DISPLAY_DATE_FMT) + ")");
        tomorrowItem.addActionListener(ev -> {
            targetField.setText(today.plusDays(1).format(DISPLAY_DATE_FMT));
            targetField.requestFocus();
        });

        JMenuItem clearItem = new JMenuItem("Clear Date");
        clearItem.addActionListener(ev -> {
            targetField.setText("");
            targetField.requestFocus();
        });

        menu.add(todayItem);
        menu.add(tomorrowItem);
        menu.addSeparator();
        menu.add(clearItem);
        menu.show(invoker, 0, invoker.getHeight());
    }

    private JPanel createLabeledField(String labelText, JComponent input) {
        JPanel box = new JPanel(new BorderLayout(0, 3));
        box.setOpaque(false);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(SIDEBAR_BG);

        input.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        input.setPreferredSize(new Dimension(0, 28));

        box.add(lbl, BorderLayout.NORTH);
        box.add(input, BorderLayout.CENTER);
        return box;
    }

    private void configureComboRenderers() {
        elevatorComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof Elevator el) {
                    setText(formatElevatorCode(el.getElevatorId()) + " - " + el.getModel());
                }
                return this;
            }
        });

        employeeComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof Employee emp) {
                    String fullName =
                            (emp.getFirstName() != null ? emp.getFirstName() : "")
                            + (emp.getLastName() != null ? " " + emp.getLastName() : "");
                    setText(fullName.trim() + " (" + emp.getJobTitle() + ")");
                }
                return this;
            }
        });
    }

    private String formatElevatorCode(int id) {
        return String.format("E-%02d", id);
    }

    private void loadComboBoxes() {
        try {
            elevatorLabels.clear();
            List<Elevator> elevators = elevatorDAO.getAllElevators();
            DefaultComboBoxModel<Elevator> elevatorModel = new DefaultComboBoxModel<>();

            for (Elevator el : elevators) {
                elevatorModel.addElement(el);
                elevatorLabels.put(el.getElevatorId(), formatElevatorCode(el.getElevatorId()));
            }
            elevatorComboBox.setModel(elevatorModel);

            technicianLabels.clear();
            List<Employee> employees = employeeDAO.getAllEmployees();
            DefaultComboBoxModel<Employee> empModel = new DefaultComboBoxModel<>();

            for (Employee emp : employees) {
                String fullName =
                        ((emp.getFirstName() != null ? emp.getFirstName() : "")
                        + (emp.getLastName() != null ? " " + emp.getLastName() : "")).trim();

                technicianLabels.put(
                        emp.getEmployeeId(),
                        fullName.isEmpty() ? ("#" + emp.getEmployeeId()) : fullName);

                if (emp.getJobTitle() != null
                        && emp.getJobTitle().toLowerCase(Locale.ROOT).contains("technician")) {
                    empModel.addElement(emp);
                }
            }
            employeeComboBox.setModel(empModel);

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private boolean ensureEmployeeInComboBox(int employeeId) {
        for (int i = 0; i < employeeComboBox.getItemCount(); i++) {
            Employee item = employeeComboBox.getItemAt(i);
            if (item.getEmployeeId() == employeeId) {
                employeeComboBox.setSelectedIndex(i);
                return true;
            }
        }

        try {
            Employee emp = employeeDAO.getEmployeeById(employeeId);
            if (emp == null) {
                employeeComboBox.setSelectedItem(null);
                showValidationError(
                        "Assigned technician #" + employeeId
                        + " was not found. Please select a valid technician before saving.");
                return false;
            }

            DefaultComboBoxModel<Employee> model =
                    (DefaultComboBoxModel<Employee>) employeeComboBox.getModel();
            model.addElement(emp);
            employeeComboBox.setSelectedItem(emp);
            return true;

        } catch (SQLException ex) {
            employeeComboBox.setSelectedItem(null);
            showDatabaseError(ex);
            return false;
        }
    }

    private LocalDate parseDateFlexible(String raw) throws DateTimeParseException {
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return LocalDate.parse(trimmed, DISPLAY_DATE_FMT);
    }

    private MaintenanceVisit getVisitFromForm() {
        String idText = maintenanceIdField.getText().trim();
        String costText = costField.getText().trim().replace("$", "").trim();

        String typeText = maintenanceTypeCombo.getSelectedItem() != null
                ? maintenanceTypeCombo.getSelectedItem().toString().trim()
                : "";

        String visitDateText = visitDateField.getText().trim();

        if (idText.isEmpty() || costText.isEmpty()
                || typeText.isEmpty() || visitDateText.isEmpty()) {
            throw new IllegalArgumentException(
                    "Maintenance ID, Cost, Maintenance Type, and Visit Date are required.");
        }

        int id = Integer.parseInt(idText);
        BigDecimal cost = new BigDecimal(costText);

        if (id <= 0) {
            throw new IllegalArgumentException("Maintenance ID must be greater than zero.");
        }

        if (cost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Cost cannot be negative.");
        }

        LocalDate startDate = parseDateFlexible(startDateField.getText());
        LocalDate endDate = parseDateFlexible(endDateField.getText());
        LocalDate visitDate = parseDateFlexible(visitDateText);

        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End Date cannot be earlier than Start Date.");
        }

        Elevator selectedElevator = (Elevator) elevatorComboBox.getSelectedItem();
        Employee selectedEmployee = (Employee) employeeComboBox.getSelectedItem();

        if (selectedElevator == null) {
            throw new IllegalArgumentException("Please select an elevator.");
        }

        if (selectedEmployee == null) {
            throw new IllegalArgumentException("Please select an assigned technician.");
        }

        String report = technicalReportArea.getText().trim();

        return new MaintenanceVisit(
                id,
                startDate,
                endDate,
                cost,
                typeText,
                visitDate,
                report.isEmpty() ? null : report,
                selectedElevator.getElevatorId(),
                selectedEmployee.getEmployeeId());
    }

    private void saveVisit() {
        try {
            MaintenanceVisit visit = getVisitFromForm();

            boolean ok = isEditMode
                    ? maintenanceDAO.updateMaintenanceVisit(visit)
                    : maintenanceDAO.addMaintenanceVisit(visit);

            if (ok) {
                JOptionPane.showMessageDialog(
                        this,
                        isEditMode
                                ? "Maintenance record updated successfully!"
                                : "Maintenance record saved successfully!");
                loadMaintenanceVisits();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "The operation was not completed.",
                        "Operation Failed",
                        JOptionPane.WARNING_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            showValidationError("Please enter valid numeric values for Maintenance ID and Cost.");
        } catch (DateTimeParseException ex) {
            showValidationError("Please enter valid dates in format MM/dd/yyyy.");
        } catch (IllegalArgumentException ex) {
            showValidationError(ex.getMessage());
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void deleteVisit() {
        String idText = maintenanceIdField.getText().trim();
        if (idText.isEmpty()) {
            showValidationError("Please select or enter a Maintenance ID to delete.");
            return;
        }

        try {
            int id = Integer.parseInt(idText);
            if (id <= 0) {
                showValidationError("Maintenance ID must be greater than zero.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete Maintenance ID " + id + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean deleted = maintenanceDAO.deleteMaintenanceVisit(id);
                if (deleted) {
                    JOptionPane.showMessageDialog(this, "Maintenance record deleted successfully!");
                    loadMaintenanceVisits();
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(this, "No maintenance record found with this ID.");
                }
            }

        } catch (NumberFormatException ex) {
            showValidationError("Maintenance ID must be a valid integer.");
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void loadMaintenanceVisits() {
        try {
            allVisits = maintenanceDAO.getAllMaintenanceVisits();
            if (allVisits == null) {
                allVisits = new ArrayList<>();
            }
            updateStats();
            filterTable();
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void filterTable() {
        String query = searchField != null ? searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
        displayedVisits = new ArrayList<>();

        for (MaintenanceVisit v : allVisits) {
            String idStr = String.valueOf(v.getMaintenanceId());
            String elevText = elevatorLabels.getOrDefault(
                    v.getElevatorId(), formatElevatorCode(v.getElevatorId())).toLowerCase(Locale.ROOT);
            String techText = technicianLabels.getOrDefault(
                    v.getAssignedTechnicianId(), "#" + v.getAssignedTechnicianId()).toLowerCase(Locale.ROOT);
            String typeText = v.getMaintenanceType() != null ? v.getMaintenanceType().toLowerCase(Locale.ROOT) : "";

            if (query.isEmpty() || idStr.contains(query) || elevText.contains(query)
                    || techText.contains(query) || typeText.contains(query)) {
                displayedVisits.add(v);
            }
        }

        tableModel.setRowCount(0);
        for (MaintenanceVisit v : displayedVisits) {
            String elevText = elevatorLabels.getOrDefault(
                    v.getElevatorId(), formatElevatorCode(v.getElevatorId()));
            String techText = technicianLabels.getOrDefault(
                    v.getAssignedTechnicianId(), "#" + v.getAssignedTechnicianId());
            String dateText = v.getVisitDate() != null
                    ? v.getVisitDate().format(DISPLAY_DATE_FMT) : "—";
            String costText = v.getCost() != null
                    ? String.format("$%.2f", v.getCost()) : "$0.00";

            tableModel.addRow(new Object[]{
                v.getMaintenanceId(),
                elevText,
                dateText,
                v.getMaintenanceType(),
                techText,
                costText
            });
        }
    }

    private void updateStats() {
        int total = allVisits.size();
        int completed = 0;
        int upcoming = 0;

        BigDecimal sumCost = BigDecimal.ZERO;
        LocalDate today = LocalDate.now();

        for (MaintenanceVisit v : allVisits) {
            if (v.getCost() != null) {
                sumCost = sumCost.add(v.getCost());
            }
            if (v.getEndDate() != null) {
                completed++;
            } else if (v.getVisitDate() != null && !v.getVisitDate().isBefore(today)) {
                upcoming++;
            }
        }

        lblTotalVisits.setText(String.valueOf(total));
        lblCompleted.setText(String.valueOf(completed));
        lblUpcoming.setText(String.valueOf(upcoming));
        lblTotalCost.setText(String.format("$%,.2f", sumCost));
    }

    private void fillFormFromTable(int modelRow) {
        if (modelRow < 0 || modelRow >= displayedVisits.size()) {
            return;
        }

        MaintenanceVisit v = displayedVisits.get(modelRow);

        isEditMode = true;
        formTitleLabel.setText("Edit Maintenance Record #" + v.getMaintenanceId());
        btnSave.setText("Update");
        btnDelete.setVisible(true);

        maintenanceIdField.setText(String.valueOf(v.getMaintenanceId()));
        maintenanceIdField.setEditable(false);

        startDateField.setText(
                v.getStartDate() != null ? v.getStartDate().format(DISPLAY_DATE_FMT) : "");
        endDateField.setText(
                v.getEndDate() != null ? v.getEndDate().format(DISPLAY_DATE_FMT) : "");
        visitDateField.setText(
                v.getVisitDate() != null ? v.getVisitDate().format(DISPLAY_DATE_FMT) : "");

        maintenanceTypeCombo.setSelectedItem(
                v.getMaintenanceType() != null ? v.getMaintenanceType() : "Preventive");

        costField.setText(v.getCost() != null ? v.getCost().toPlainString() : "");
        technicalReportArea.setText(v.getTechnicalReport() != null ? v.getTechnicalReport() : "");

        boolean elevatorFound = false;
        for (int i = 0; i < elevatorComboBox.getItemCount(); i++) {
            Elevator elevator = elevatorComboBox.getItemAt(i);
            if (elevator.getElevatorId() == v.getElevatorId()) {
                elevatorComboBox.setSelectedIndex(i);
                elevatorFound = true;
                break;
            }
        }

        if (!elevatorFound) {
            elevatorComboBox.setSelectedItem(null);
            showValidationError(
                    "The elevator assigned to this record was not found. "
                    + "Please select a valid elevator before saving.");
        }

        ensureEmployeeInComboBox(v.getAssignedTechnicianId());
    }

    private void clearForm() {
        isEditMode = false;

        formTitleLabel.setText("Add Maintenance Record");
        btnSave.setText("Save");
        btnDelete.setVisible(false);

        try {
            maintenanceIdField.setText(String.valueOf(maintenanceDAO.getNextMaintenanceId()));
            maintenanceIdField.setEditable(false);
        } catch (SQLException ex) {
            maintenanceIdField.setText("");
            maintenanceIdField.setEditable(true);
        }

        startDateField.setText("");
        endDateField.setText("");
        visitDateField.setText("");
        costField.setText("");
        technicalReportArea.setText("");

        if (maintenanceTypeCombo.getItemCount() > 0) {
            maintenanceTypeCombo.setSelectedIndex(0);
        }
        if (elevatorComboBox.getItemCount() > 0) {
            elevatorComboBox.setSelectedIndex(0);
        } else {
            elevatorComboBox.setSelectedItem(null);
        }
        if (employeeComboBox.getItemCount() > 0) {
            employeeComboBox.setSelectedIndex(0);
        } else {
            employeeComboBox.setSelectedItem(null);
        }

        maintenanceTable.clearSelection();
    }

    private void showValidationError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    private void showDatabaseError(SQLException ex) {
        String state = ex.getSQLState();
        String msg = switch (state != null ? state : "") {
            case "23505" -> "Maintenance ID already exists.";
            case "23503" -> "Operation blocked by foreign key constraint (check Elevator ID, Technician ID, or linked invoices/parts).";
            case "23514" -> "Database constraint violated (check Cost >= 0 or End Date >= Start Date).";
            default -> "Database Error:\n" + ex.getMessage();
        };
        JOptionPane.showMessageDialog(this, msg, "SQL Error", JOptionPane.ERROR_MESSAGE);
    }

    private abstract static class BaseIcon implements Icon {
        protected final int w;
        protected final int h;
        protected final Color color;

        BaseIcon(int w, int h, Color color) {
            this.w = w;
            this.h = h;
            this.color = color;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        protected Graphics2D prepare(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            return g2;
        }
    }

    private static class SearchGlassIcon extends BaseIcon {
        SearchGlassIcon(int w, int h, Color color) { super(w, h, color); }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = prepare(g);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawOval(x + 2, y + 2, 9, 9);
            g2.drawLine(x + 10, y + 10, x + 14, y + 14);
            g2.dispose();
        }
    }

    private static class MiniCalendarIcon extends BaseIcon {
        MiniCalendarIcon(int w, int h, Color color) { super(w, h, color); }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = prepare(g);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x + 1, y + 3, w - 2, h - 4, 2, 2);
            g2.drawLine(x + 1, y + 6, x + w - 1, y + 6);
            g2.drawLine(x + 4, y + 1, x + 4, y + 4);
            g2.drawLine(x + w - 4, y + 1, x + w - 4, y + 4);
            g2.fillRect(x + 4, y + 8, 2, 2);
            g2.fillRect(x + 8, y + 8, 2, 2);
            g2.dispose();
        }
    }

    private static class WrenchIcon extends BaseIcon {
        WrenchIcon(int w, int h, Color color) {
            super(w, h, color);
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = prepare(g);
            double s = Math.min(w, h) / 28.0;

            java.awt.geom.AffineTransform old = g2.getTransform();
            g2.translate(x + w / 2.0, y + h / 2.0);
            g2.scale(s, s);
            g2.rotate(Math.toRadians(-45));

            g2.setColor(color);
            g2.fillRoundRect(-13, -3, 18, 6, 6, 6);

            java.awt.geom.Area head = new java.awt.geom.Area(
                    new java.awt.geom.Ellipse2D.Double(1, -7.5, 14, 15)
            );

            java.awt.geom.Area jawCut = new java.awt.geom.Area(
                    new java.awt.geom.RoundRectangle2D.Double(7, -3.5, 9, 7, 3, 3)
            );
            head.subtract(jawCut);
            g2.fill(head);

            g2.setColor(TABLE_HEADER_BG);
            g2.fill(new java.awt.geom.Ellipse2D.Double(-11, -1.5, 3, 3));

            g2.setTransform(old);
            g2.dispose();
        }
    }

    private static class CalendarIcon extends BaseIcon {
        CalendarIcon(int w, int h, Color color) { super(w, h, color); }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = prepare(g);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x + 3, y + 6, w - 6, h - 9, 4, 4);
            g2.drawLine(x + 3, y + 12, x + w - 3, y + 12);
            g2.drawLine(x + 8, y + 3, x + 8, y + 8);
            g2.drawLine(x + w - 8, y + 3, x + w - 8, y + 8);
            g2.dispose();
        }
    }

    private static class CheckCircleIcon extends BaseIcon {
        CheckCircleIcon(int w, int h, Color color) { super(w, h, color); }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = prepare(g);
            g2.fillOval(x + 3, y + 3, w - 6, h - 6);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 8, y + 14, x + 12, y + 18);
            g2.drawLine(x + 12, y + 18, x + 20, y + 10);
            g2.dispose();
        }
    }

    private static class ClockIcon extends BaseIcon {
        ClockIcon(int w, int h, Color color) { super(w, h, color); }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = prepare(g);
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawOval(x + 3, y + 3, w - 6, h - 6);
            g2.drawLine(x + w / 2, y + 8, x + w / 2, y + h / 2);
            g2.drawLine(x + w / 2, y + h / 2, x + w - 9, y + h / 2);
            g2.dispose();
        }
    }

    private static class DollarCircleIcon extends BaseIcon {
        DollarCircleIcon(int w, int h, Color color) { super(w, h, color); }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = prepare(g);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
            FontMetrics fm = g2.getFontMetrics();
            String s = "$";
            g2.drawString(
                    s,
                    x + (w - fm.stringWidth(s)) / 2,
                    y + (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    private static class PlusCircleIcon extends BaseIcon {
        PlusCircleIcon(int w, int h, Color color) { super(w, h, color); }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = prepare(g);
            g2.fillOval(x + 1, y + 1, w - 2, h - 2);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + w / 2, y + 4, x + w / 2, y + h - 4);
            g2.drawLine(x + 4, y + h / 2, x + w - 4, y + h / 2);
            g2.dispose();
        }
    }

    private static class SaveDiskIcon extends BaseIcon {
        SaveDiskIcon(int w, int h, Color color) { super(w, h, color); }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = prepare(g);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x + 1, y + 1, w - 2, h - 2, 2, 2);
            g2.fillRect(x + 4, y + 1, w - 8, 4);
            g2.dispose();
        }
    }

    private static class CancelCrossIcon extends BaseIcon {
        CancelCrossIcon(int w, int h, Color color) { super(w, h, color); }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = prepare(g);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 2, y + 2, x + w - 2, y + h - 2);
            g2.drawLine(x + w - 2, y + 2, x + 2, y + h - 2);
            g2.dispose();
        }
    }

    private static class TrashBinIcon extends BaseIcon {
        TrashBinIcon(int w, int h, Color color) { super(w, h, color); }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = prepare(g);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 2, y + 3, x + w - 2, y + 3);
            g2.drawLine(x + 4, y + 1, x + w - 4, y + 1);
            g2.drawRect(x + 3, y + 4, w - 6, h - 5);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new MaintenanceVisitForm().setVisible(true));
    }
}