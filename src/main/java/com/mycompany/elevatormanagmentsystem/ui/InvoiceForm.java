package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.dao.InvoiceDAO;
import com.mycompany.elevatormanagmentsystem.model.Invoice;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

public class InvoiceForm extends JFrame {

    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private List<Invoice> allInvoices = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JLabel countLabel;

    private static final Color SIDEBAR_BG = new Color(18, 63, 119);
    private static final Color SIDEBAR_ACTIVE = new Color(36, 99, 175);
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);
    private static final Color CONTENT_BG = new Color(240, 245, 252);
    private static final Color TABLE_HEADER_BG = new Color(226, 236, 249);
    private static final Color BORDER_BLUE = new Color(206, 221, 240);
    private static final Color DANGER_RED = new Color(220, 53, 69);

    public InvoiceForm() {
        setTitle("Elevator Management System");
        setSize(1150, 700);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        loadInvoices();
    }

    private void applyWindowMatch(JFrame target) {
        target.setSize(getSize());
        target.setLocation(getLocation());
        if ((getExtendedState() & JFrame.MAXIMIZED_BOTH) == JFrame.MAXIMIZED_BOTH) {
            target.setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, 0));

        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(SIDEBAR_BG);
        logoPanel.setBorder(new EmptyBorder(25, 15, 25, 15));
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));

        JLabel iconLabel = new JLabel("🏢", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        iconLabel.setForeground(Color.WHITE);
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("<html><center>Elevator<br>Management<br>System</center></html>", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        logoPanel.add(iconLabel);
        logoPanel.add(Box.createVerticalStrut(8));
        logoPanel.add(titleLabel);

        JPanel menuPanel = new JPanel();
        menuPanel.setBackground(SIDEBAR_BG);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(new EmptyBorder(10, 12, 10, 12));

        String[] items = {"Dashboard", "Employees", "Projects", "Elevators", "Maintenance", "Spare Parts", "Invoices"};
        for (String item : items) {
            JButton btn = createSidebarButton(item, item.equals("Invoices"));
            if (item.equals("Employees")) {
                btn.addActionListener(e -> {
                    EmployeeForm next = new EmployeeForm();
                    applyWindowMatch(next);
                    next.setVisible(true);
                    dispose();
                });
            } else if (item.equals("Elevators")) {
                btn.addActionListener(e -> {
                    ElevatorForm next = new ElevatorForm();
                    applyWindowMatch(next);
                    next.setVisible(true);
                    dispose();
                });
            } else if (item.equals("Maintenance")) {
                btn.addActionListener(e -> {
                    MaintenanceVisitForm next = new MaintenanceVisitForm();
                    applyWindowMatch(next);
                    next.setVisible(true);
                    dispose();
                });
            } else if (item.equals("Spare Parts")) {
                btn.addActionListener(e -> {
                    SparePartForm next = new SparePartForm();
                    applyWindowMatch(next);
                    next.setVisible(true);
                    dispose();
                });
            }
            menuPanel.add(btn);
            menuPanel.add(Box.createVerticalStrut(6));
        }

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(SIDEBAR_BG);
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBorder(new EmptyBorder(10, 12, 20, 12));
        bottomPanel.add(createSidebarButton("Settings", false));
        bottomPanel.add(Box.createVerticalStrut(6));
        JButton logoutBtn = createSidebarButton("Logout", false);
        logoutBtn.addActionListener(e -> System.exit(0));
        bottomPanel.add(logoutBtn);

        sidebar.add(logoPanel, BorderLayout.NORTH);
        sidebar.add(menuPanel, BorderLayout.CENTER);
        sidebar.add(bottomPanel, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createSidebarButton(String text, boolean active) {
        JButton btn = new JButton("  " + text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(active ? SIDEBAR_ACTIVE : SIDEBAR_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        return btn;
    }

    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setBackground(CONTENT_BG);
        main.setBorder(new EmptyBorder(25, 28, 25, 28));

        JPanel topSection = new JPanel(new BorderLayout(0, 15));
        topSection.setOpaque(false);

        JLabel headerTitle = new JLabel("🧾  Invoices Management");
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerTitle.setForeground(SIDEBAR_BG);

        JPanel toolbar = new JPanel(new BorderLayout(16, 0));
        toolbar.setOpaque(false);

        JPanel searchBox = new JPanel(new BorderLayout(8, 0));
        searchBox.setBackground(Color.WHITE);
        searchBox.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));

        JLabel searchIcon = new JLabel(new SearchGlassIcon(16, 16, PRIMARY_BLUE));
        searchField = new JTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search by Invoice ID, Client ID, Type, or Status...");
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setForeground(SIDEBAR_BG);
        searchField.setBorder(BorderFactory.createEmptyBorder());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTable(); }
        });
        searchBox.add(searchIcon, BorderLayout.WEST);
        searchBox.add(searchField, BorderLayout.CENTER);

        JButton addButton = new JButton("Add Invoice  +");
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addButton.setBackground(PRIMARY_BLUE);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setPreferredSize(new Dimension(175, 40));
        addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButton.putClientProperty("JButton.buttonType", "roundRect");
        addButton.addActionListener(e -> openInvoiceDialog(null));

        toolbar.add(searchBox, BorderLayout.CENTER);
        toolbar.add(addButton, BorderLayout.EAST);

        topSection.add(headerTitle, BorderLayout.NORTH);
        topSection.add(toolbar, BorderLayout.SOUTH);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(new LineBorder(BORDER_BLUE, 1, true));

        String[] columns = {
            "Invoice ID", "Issue Date", "Total", "Paid",
            "Remaining", "Type", "Status", "Client ID", "Ref ID", "Actions"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 9;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(46);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setShowVerticalLines(false);
        table.setGridColor(CONTENT_BG);
        table.setSelectionBackground(TABLE_HEADER_BG);
        table.setSelectionForeground(SIDEBAR_BG);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(SIDEBAR_BG);
        header.setPreferredSize(new Dimension(0, 42));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setForeground(SIDEBAR_BG);
                return c;
            }
        };
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < 6; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        table.getColumnModel().getColumn(7).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(8).setCellRenderer(centerRenderer);

        table.getColumnModel().getColumn(0).setPreferredWidth(85);
        table.getColumnModel().getColumn(1).setPreferredWidth(105);
        table.getColumnModel().getColumn(2).setPreferredWidth(95);
        table.getColumnModel().getColumn(3).setPreferredWidth(95);
        table.getColumnModel().getColumn(4).setPreferredWidth(95);
        table.getColumnModel().getColumn(5).setPreferredWidth(115);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);
        table.getColumnModel().getColumn(7).setPreferredWidth(80);
        table.getColumnModel().getColumn(8).setPreferredWidth(85);

        table.getColumnModel().getColumn(6).setCellRenderer(new PaymentStatusCellRenderer());
        table.getColumnModel().getColumn(9).setCellRenderer(new ActionCellRenderer());
        table.getColumnModel().getColumn(9).setCellEditor(new ActionCellEditor());
        table.getColumnModel().getColumn(9).setMaxWidth(115);
        table.getColumnModel().getColumn(9).setMinWidth(115);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_BLUE),
                new EmptyBorder(12, 16, 12, 16)
        ));
        countLabel = new JLabel("Showing 0 entries");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        countLabel.setForeground(PRIMARY_BLUE);
        footer.add(countLabel, BorderLayout.WEST);

        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(footer, BorderLayout.SOUTH);

        main.add(topSection, BorderLayout.NORTH);
        main.add(tableCard, BorderLayout.CENTER);
        return main;
    }

    private void loadInvoices() {
        try {
            allInvoices = invoiceDAO.getAllInvoices();
            filterTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading invoices:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            filterTable();
        }
    }

    private void filterTable() {
        String query = searchField.getText().trim().toLowerCase();
        List<Invoice> filtered = new ArrayList<>();
        for (Invoice inv : allInvoices) {
            boolean matchesId = String.valueOf(inv.getInvoiceId()).contains(query);
            boolean matchesClient = String.valueOf(inv.getClientId()).contains(query);
            boolean matchesType = inv.getInvoiceType() != null && inv.getInvoiceType().toLowerCase().contains(query);
            boolean matchesStatus = inv.getPaymentStatus() != null && inv.getPaymentStatus().toLowerCase().contains(query);
            if (query.isEmpty() || matchesId || matchesClient || matchesType || matchesStatus) {
                filtered.add(inv);
            }
        }
        renderTable(filtered);
    }

    private String resolveStatusText(Invoice inv) {
        if (inv.getPaymentStatus() != null && !inv.getPaymentStatus().isBlank()) {
            return inv.getPaymentStatus();
        }
        BigDecimal total = inv.getTotalAmount() != null ? inv.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal paid = inv.getPaidAmount() != null ? inv.getPaidAmount() : BigDecimal.ZERO;
        if (paid.compareTo(BigDecimal.ZERO) == 0) {
            return "Unpaid";
        } else if (paid.compareTo(total) == 0 && total.compareTo(BigDecimal.ZERO) > 0) {
            return "Paid";
        }
        return "Partially Paid";
    }

    private void renderTable(List<Invoice> list) {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        tableModel.setRowCount(0);
        int unpaidOrPartial = 0;

        for (Invoice inv : list) {
            String status = resolveStatusText(inv);
            if (!"Paid".equalsIgnoreCase(status)) {
                unpaidOrPartial++;
            }

            BigDecimal total = inv.getTotalAmount() != null ? inv.getTotalAmount() : BigDecimal.ZERO;
            BigDecimal paid = inv.getPaidAmount() != null ? inv.getPaidAmount() : BigDecimal.ZERO;
            BigDecimal remaining = inv.getRemainingBalance() != null
                    ? inv.getRemainingBalance()
                    : total.subtract(paid);

            String refIdStr = "-";
            if ("Installation".equalsIgnoreCase(inv.getInvoiceType()) && inv.getProjectId() != null) {
                refIdStr = "P#" + inv.getProjectId();
            } else if ("Maintenance".equalsIgnoreCase(inv.getInvoiceType()) && inv.getMaintenanceId() != null) {
                refIdStr = "M#" + inv.getMaintenanceId();
            }

            tableModel.addRow(new Object[]{
                inv.getInvoiceId(),
                inv.getIssueDate() != null ? inv.getIssueDate().toString() : "",
                String.format("$%.2f", total),
                String.format("$%.2f", paid),
                String.format("$%.2f", remaining),
                inv.getInvoiceType(),
                status,
                inv.getClientId(),
                refIdStr,
                ""
            });
        }
        countLabel.setText("Showing " + list.size() + " entries (" + unpaidOrPartial + " unpaid/partially paid)");
    }

    private void openInvoiceDialog(Invoice existing) {
        boolean isEdit = (existing != null);
        JDialog dialog = new JDialog(this, isEdit ? "Edit Invoice" : "Add Invoice", true);
        dialog.setSize(440, 410);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridLayout(8, 2, 10, 10));
        formPanel.setBackground(CONTENT_BG);
        formPanel.setBorder(new EmptyBorder(18, 20, 12, 20));

        JTextField txtId = new JTextField();
        JTextField txtIssueDate = new JTextField(LocalDate.now().toString());
        JTextField txtTotal = new JTextField();
        JTextField txtPaid = new JTextField("0.00");
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"Installation", "Maintenance"});
        JTextField txtClientId = new JTextField();
        JTextField txtProjectId = new JTextField();
        JTextField txtMaintenanceId = new JTextField();

        if (isEdit) {
            txtId.setText(String.valueOf(existing.getInvoiceId()));
            txtId.setEditable(false);
            txtIssueDate.setText(existing.getIssueDate() != null ? existing.getIssueDate().toString() : LocalDate.now().toString());
            txtTotal.setText(existing.getTotalAmount() != null ? existing.getTotalAmount().toPlainString() : "0.00");
            txtPaid.setText(existing.getPaidAmount() != null ? existing.getPaidAmount().toPlainString() : "0.00");
            if (existing.getInvoiceType() != null) {
                cmbType.setSelectedItem(existing.getInvoiceType());
            }
            txtClientId.setText(String.valueOf(existing.getClientId()));
            if (existing.getProjectId() != null) {
                txtProjectId.setText(String.valueOf(existing.getProjectId()));
            }
            if (existing.getMaintenanceId() != null) {
                txtMaintenanceId.setText(String.valueOf(existing.getMaintenanceId()));
            }
        }

        Runnable updateSourceFields = () -> {
            boolean isInstallation = "Installation".equals(cmbType.getSelectedItem());
            txtProjectId.setEnabled(isInstallation);
            if (!isInstallation) {
                txtProjectId.setText("");
            }
            txtMaintenanceId.setEnabled(!isInstallation);
            if (isInstallation) {
                txtMaintenanceId.setText("");
            }
        };
        cmbType.addActionListener(e -> updateSourceFields.run());
        updateSourceFields.run();

        formPanel.add(new JLabel("Invoice ID:"));
        formPanel.add(txtId);
        formPanel.add(new JLabel("Issue Date (YYYY-MM-DD):"));
        formPanel.add(txtIssueDate);
        formPanel.add(new JLabel("Total Amount ($):"));
        formPanel.add(txtTotal);
        formPanel.add(new JLabel("Paid Amount ($):"));
        formPanel.add(txtPaid);
        formPanel.add(new JLabel("Invoice Type:"));
        formPanel.add(cmbType);
        formPanel.add(new JLabel("Client ID:"));
        formPanel.add(txtClientId);
        formPanel.add(new JLabel("Project ID:"));
        formPanel.add(txtProjectId);
        formPanel.add(new JLabel("Maintenance ID:"));
        formPanel.add(txtMaintenanceId);

        JButton btnSave = new JButton("Save");
        btnSave.setBackground(PRIMARY_BLUE);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setBackground(TABLE_HEADER_BG);
        btnCancel.setForeground(SIDEBAR_BG);
        btnCancel.setFocusPainted(false);
        btnCancel.addActionListener(e -> dialog.dispose());

        btnSave.addActionListener(e -> {
            try {
                int id = Integer.parseInt(txtId.getText().trim());
                LocalDate date = LocalDate.parse(txtIssueDate.getText().trim());
                BigDecimal total = new BigDecimal(txtTotal.getText().trim());
                BigDecimal paid = new BigDecimal(txtPaid.getText().trim());
                String type = (String) cmbType.getSelectedItem();
                int clientId = Integer.parseInt(txtClientId.getText().trim());

                if (total.compareTo(BigDecimal.ZERO) < 0 || paid.compareTo(BigDecimal.ZERO) < 0 || paid.compareTo(total) > 0) {
                    JOptionPane.showMessageDialog(dialog, "Total and Paid must be >= 0, and Paid cannot exceed Total.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Integer projectId = null;
                Integer maintenanceId = null;
                if ("Installation".equals(type)) {
                    if (txtProjectId.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "Project ID is required for Installation invoices.",
                                "Validation Error", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    projectId = Integer.parseInt(txtProjectId.getText().trim());
                } else {
                    if (txtMaintenanceId.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(dialog, "Maintenance ID is required for Maintenance invoices.",
                                "Validation Error", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    maintenanceId = Integer.parseInt(txtMaintenanceId.getText().trim());
                }

                BigDecimal remaining = total.subtract(paid);
                String status;
                if (paid.compareTo(BigDecimal.ZERO) == 0) {
                    status = "Unpaid";
                } else if (paid.compareTo(total) == 0 && total.compareTo(BigDecimal.ZERO) > 0) {
                    status = "Paid";
                } else {
                    status = "Partially Paid";
                }

                Invoice inv = new Invoice(
                        id,
                        date,
                        total,
                        paid,
                        remaining,
                        type,
                        status,
                        clientId,
                        projectId,
                        maintenanceId
                );

                boolean ok = isEdit ? invoiceDAO.updateInvoice(inv) : invoiceDAO.addInvoice(inv);
                if (ok) {
                    dialog.dispose();
                    loadInvoices();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers for IDs and amounts.",
                        "Input Error", JOptionPane.WARNING_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Issue Date must be in YYYY-MM-DD format.",
                        "Input Error", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Database error:\n" + ex.getMessage(),
                        "SQL Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(CONTENT_BG);
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);

        dialog.setLayout(new BorderLayout());
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private static class PaymentStatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String status = value != null ? value.toString() : "";
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));

            if ("Paid".equalsIgnoreCase(status)) {
                lbl.setForeground(new Color(21, 128, 61));
            } else if ("Partially Paid".equalsIgnoreCase(status)) {
                lbl.setForeground(new Color(180, 83, 9));
            } else {
                lbl.setForeground(new Color(185, 28, 28));
            }
            return lbl;
        }
    }

    private class ActionCellRenderer extends JPanel implements TableCellRenderer {
        ActionCellRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 6, 8));
            setOpaque(true);
            add(createMiniBtn("✎", PRIMARY_BLUE));
            add(createMiniIconBtn(new TrashBinIcon(14, 14, Color.WHITE, DANGER_RED), DANGER_RED));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            return this;
        }
    }

    private class ActionCellEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 8));
        private int currentRow;

        ActionCellEditor() {
            panel.setBackground(Color.WHITE);
            JButton editBtn = createMiniBtn("✎", PRIMARY_BLUE);
            JButton delBtn = createMiniIconBtn(new TrashBinIcon(14, 14, Color.WHITE, DANGER_RED), DANGER_RED);

            editBtn.addActionListener(e -> {
                fireEditingStopped();
                int id = ((Number) tableModel.getValueAt(currentRow, 0)).intValue();
                try {
                    Invoice inv = invoiceDAO.getInvoiceById(id);
                    if (inv != null) {
                        openInvoiceDialog(inv);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(InvoiceForm.this, ex.getMessage());
                }
            });

            delBtn.addActionListener(e -> {
                fireEditingStopped();
                int id = ((Number) tableModel.getValueAt(currentRow, 0)).intValue();
                int confirm = JOptionPane.showConfirmDialog(InvoiceForm.this,
                        "Are you sure you want to delete Invoice ID " + id + "?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        if (invoiceDAO.deleteInvoice(id)) {
                            loadInvoices();
                        }
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(InvoiceForm.this, "Cannot delete:\n" + ex.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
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
        btn.setPreferredSize(new Dimension(32, 28));
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setFocusPainted(false);
        return btn;
    }

    private JButton createMiniIconBtn(Icon icon, Color bg) {
        JButton btn = new JButton(icon);
        btn.setBackground(bg);
        btn.setPreferredSize(new Dimension(32, 28));
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setFocusPainted(false);
        return btn;
    }

    private static class TrashBinIcon implements Icon {
        private final int w, h;
        private final Color fgColor;
        private final Color cutoutColor;

        TrashBinIcon(int w, int h, Color fgColor, Color cutoutColor) {
            this.w = w;
            this.h = h;
            this.fgColor = fgColor;
            this.cutoutColor = cutoutColor;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(fgColor);
            g2.fillRoundRect(x + 4, y + 1, w - 8, 2, 1, 1);
            g2.fillRoundRect(x + 1, y + 3, w - 2, 2, 1, 1);

            int bodyX = x + 3;
            int bodyY = y + 6;
            int bodyW = w - 6;
            int bodyH = h - 7;
            g2.fillRoundRect(bodyX, bodyY, bodyW, bodyH, 2, 2);

            g2.setColor(cutoutColor);
            g2.fillRect(bodyX + 2, bodyY + 2, Math.max(2, bodyW - 4), Math.max(2, bodyH - 4));

            g2.dispose();
        }
    }

    private static class SearchGlassIcon implements Icon {
        private final int w, h;
        private final Color color;
        SearchGlassIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        public int getIconWidth() { return w; }
        public int getIconHeight() { return h; }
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

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new InvoiceForm().setVisible(true));
    }
}