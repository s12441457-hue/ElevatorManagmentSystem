package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.dao.InvoiceDAO;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.Invoice;
import com.mycompany.elevatormanagmentsystem.ui.components.SidebarPanel;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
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

public class InvoiceForm extends JFrame {

    private final Connection connection;
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private List<Invoice> allInvoices = new ArrayList<>();
    private List<Invoice> displayedInvoices = new ArrayList<>();
    private final Map<Integer, String> clientNamesMap = new HashMap<>();

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;

    private JLabel lblSumId;
    private JLabel lblSumClient;
    private JLabel lblSumDate;
    private JLabel lblSumType;
    private JLabel lblSumTotal;
    private JLabel lblSumPaid;
    private JLabel lblSumRemaining;
    private StampPanel stampPanel;
    private Invoice selectedInvoice;

    private static final Color SIDEBAR_BG = new Color(18, 63, 119);
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);
    private static final Color CONTENT_BG = new Color(240, 245, 252);
    private static final Color TABLE_HEADER_BG = new Color(226, 236, 249);
    private static final Color BORDER_BLUE = new Color(206, 221, 240);
    private static final Color DANGER_RED = new Color(220, 53, 69);

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat CURRENCY_FMT = NumberFormat.getCurrencyInstance(Locale.US);

    public InvoiceForm() {
        this(getSafeConnection());
    }

    public InvoiceForm(Connection connection) {
        this.connection = connection;

        setTitle("Elevator Management System");
        setSize(1200, 740);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(new SidebarPanel(this, "Invoices", this.connection), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        loadClientNames();
        loadInvoices();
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
        searchField.putClientProperty("JTextField.placeholderText", "Search by invoice number, client, type, or status...");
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

        JButton addButton = new JButton("+  Add Invoice");
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addButton.setBackground(PRIMARY_BLUE);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setPreferredSize(new Dimension(155, 38));
        addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButton.putClientProperty("JButton.buttonType", "roundRect");
        addButton.addActionListener(e -> openInvoiceDialog(null));

        toolbar.add(searchBox, BorderLayout.CENTER);
        toolbar.add(addButton, BorderLayout.EAST);

        topSection.add(toolbar, BorderLayout.SOUTH);

        JPanel centerStack = new JPanel(new BorderLayout(0, 14));
        centerStack.setOpaque(false);
        centerStack.add(createTableCard(), BorderLayout.CENTER);
        centerStack.add(createSummaryCard(), BorderLayout.SOUTH);

        main.add(topSection, BorderLayout.NORTH);
        main.add(centerStack, BorderLayout.CENTER);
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

        JLabel iconLbl = new JLabel(new InvoiceDocIcon(32, 34, PRIMARY_BLUE));

        JLabel titleLbl = new JLabel("Invoices Management");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(SIDEBAR_BG);

        JLabel subLbl = new JLabel("Manage installation & maintenance billing, payments, and balances");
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
            "ID", "Issue Date", "Client", "Invoice Type", "Total Amount",
            "Paid Amount", "Remaining", "Status", "Source", "Actions"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 9;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(42);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.setGridColor(CONTENT_BG);
        table.setSelectionBackground(TABLE_HEADER_BG);
        table.setSelectionForeground(SIDEBAR_BG);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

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

        table.getColumnModel().getColumn(0).setPreferredWidth(78);
        table.getColumnModel().getColumn(1).setPreferredWidth(92);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(98);
        table.getColumnModel().getColumn(5).setPreferredWidth(95);
        table.getColumnModel().getColumn(6).setPreferredWidth(90);
        table.getColumnModel().getColumn(7).setPreferredWidth(115);
        table.getColumnModel().getColumn(8).setPreferredWidth(72);

        table.getColumnModel().getColumn(7).setCellRenderer(new PaymentStatusPillRenderer());
        table.getColumnModel().getColumn(9).setCellRenderer(new ActionCellRenderer());
        table.getColumnModel().getColumn(9).setCellEditor(new ActionCellEditor());
        table.getColumnModel().getColumn(9).setMinWidth(82);
        table.getColumnModel().getColumn(9).setMaxWidth(82);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < displayedInvoices.size()) {
                    updateSummaryCard(displayedInvoices.get(row));
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        tableCard.add(scrollPane, BorderLayout.CENTER);
        return tableCard;
    }

    private JPanel createSummaryCard() {
        JPanel card = new JPanel(new BorderLayout(16, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Color.WHITE, getWidth(), getHeight(), TABLE_HEADER_BG);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(0, 190));
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(14, 20, 14, 20)
        ));

        JLabel summaryHeader = new JLabel("Invoice Summary", new InvoiceDocIcon(20, 22, PRIMARY_BLUE), SwingConstants.LEFT);
        summaryHeader.setIconTextGap(10);
        summaryHeader.setFont(new Font("Segoe UI", Font.BOLD, 17));
        summaryHeader.setForeground(SIDEBAR_BG);

        JPanel detailsGrid = new JPanel(new GridLayout(4, 4, 14, 8));
        detailsGrid.setOpaque(false);

        lblSumId = createValueLabel("—");
        lblSumClient = createValueLabel("—");
        lblSumDate = createValueLabel("—");
        lblSumType = createValueLabel("—");
        lblSumTotal = createValueLabel("$0.00");
        lblSumPaid = createValueLabel("$0.00");
        lblSumRemaining = createValueLabel("$0.00");

        detailsGrid.add(createFieldCaption("Invoice ID:"));
        detailsGrid.add(lblSumId);
        detailsGrid.add(createFieldCaption("Total Amount:"));
        detailsGrid.add(lblSumTotal);

        detailsGrid.add(createFieldCaption("Client:"));
        detailsGrid.add(lblSumClient);
        detailsGrid.add(createFieldCaption("Paid Amount:"));
        detailsGrid.add(lblSumPaid);

        detailsGrid.add(createFieldCaption("Issue Date:"));
        detailsGrid.add(lblSumDate);
        detailsGrid.add(createFieldCaption("Remaining Balance:"));
        detailsGrid.add(lblSumRemaining);

        detailsGrid.add(createFieldCaption("Invoice Type:"));
        detailsGrid.add(lblSumType);
        detailsGrid.add(new JLabel(""));
        detailsGrid.add(new JLabel(""));

        // الجهة اليمنى: الختم المائل + أزرار View Details و Print
        JPanel rightZone = new JPanel(new BorderLayout(0, 8));
        rightZone.setOpaque(false);
        rightZone.setPreferredSize(new Dimension(285, 0));

        stampPanel = new StampPanel();

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBtns.setOpaque(false);

        JButton btnView = new JButton("View Details", new EyeIcon(15, 12, Color.WHITE));
        btnView.setIconTextGap(6);
        btnView.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnView.setBackground(SIDEBAR_BG);
        btnView.setForeground(Color.WHITE);
        btnView.setFocusPainted(false);
        btnView.setPreferredSize(new Dimension(122, 34));
        btnView.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnView.putClientProperty("JButton.buttonType", "roundRect");
        btnView.addActionListener(e -> {
            if (selectedInvoice != null) {
                openInvoiceDialog(selectedInvoice);
            }
        });

        JButton btnPrint = new JButton("Print", new PrintIcon(14, 14, SIDEBAR_BG));
        btnPrint.setIconTextGap(6);
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnPrint.setBackground(Color.WHITE);
        btnPrint.setForeground(SIDEBAR_BG);
        btnPrint.setFocusPainted(false);
        btnPrint.setPreferredSize(new Dimension(88, 34));
        btnPrint.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPrint.putClientProperty("JButton.buttonType", "roundRect");
        btnPrint.addActionListener(e -> showPrintablePreview());

        actionBtns.add(btnView);
        actionBtns.add(btnPrint);

        rightZone.add(stampPanel, BorderLayout.CENTER);
        rightZone.add(actionBtns, BorderLayout.SOUTH);

        card.add(summaryHeader, BorderLayout.NORTH);
        card.add(detailsGrid, BorderLayout.CENTER);
        card.add(rightZone, BorderLayout.EAST);

        return card;
    }

    private JLabel createFieldCaption(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(new Color(80, 100, 128));
        return lbl;
    }

    private JLabel createValueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(SIDEBAR_BG);
        return lbl;
    }


    private void loadClientNames() {
        clientNamesMap.clear();
        if (connection == null) return;
        String sql = "SELECT ClientID, ClientName FROM Clients";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientNamesMap.put(rs.getInt("ClientID"), rs.getString("ClientName"));
            }
        } catch (SQLException ignored) {
        }
    }

    private String getClientDisplay(int clientId) {
        String name = clientNamesMap.get(clientId);
        return (name != null && !name.isBlank()) ? name : "Client #" + clientId;
    }

    private void loadInvoices() {
        try {
            loadClientNames();
            allInvoices = invoiceDAO.getAllInvoices();
            filterTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading invoices:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            filterTable();
        }
    }

    private void filterTable() {
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        displayedInvoices = new ArrayList<>();
        for (Invoice inv : allInvoices) {
            String code = formatInvoiceCode(inv.getInvoiceId()).toLowerCase(Locale.ROOT);
            String idStr = String.valueOf(inv.getInvoiceId());
            String clientStr = getClientDisplay(inv.getClientId()).toLowerCase(Locale.ROOT);
            String typeStr = inv.getInvoiceType() != null ? inv.getInvoiceType().toLowerCase(Locale.ROOT) : "";
            String statusStr = resolveStatusText(inv).toLowerCase(Locale.ROOT);

            if (query.isEmpty() || code.contains(query) || idStr.contains(query)
                    || clientStr.contains(query) || typeStr.contains(query) || statusStr.contains(query)) {
                displayedInvoices.add(inv);
            }
        }
        renderTable(displayedInvoices);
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

        for (Invoice inv : list) {
            String status = resolveStatusText(inv);
            BigDecimal total = inv.getTotalAmount() != null ? inv.getTotalAmount() : BigDecimal.ZERO;
            BigDecimal paid = inv.getPaidAmount() != null ? inv.getPaidAmount() : BigDecimal.ZERO;
            BigDecimal remaining = inv.getRemainingBalance() != null
                    ? inv.getRemainingBalance()
                    : total.subtract(paid);

            String sourceStr = "—";
            if ("Installation".equalsIgnoreCase(inv.getInvoiceType()) && inv.getProjectId() != null) {
                sourceStr = String.format("P-%03d", inv.getProjectId());
            } else if ("Maintenance".equalsIgnoreCase(inv.getInvoiceType()) && inv.getMaintenanceId() != null) {
                sourceStr = String.format("M-%03d", inv.getMaintenanceId());
            }

            tableModel.addRow(new Object[]{
                formatInvoiceCode(inv.getInvoiceId()),
                inv.getIssueDate() != null ? inv.getIssueDate().format(DATE_FMT) : "—",
                getClientDisplay(inv.getClientId()),
                inv.getInvoiceType(),
                CURRENCY_FMT.format(total),
                CURRENCY_FMT.format(paid),
                CURRENCY_FMT.format(remaining),
                status,
                sourceStr,
                ""
            });
        }

        if (!list.isEmpty()) {
            table.setRowSelectionInterval(0, 0);
            updateSummaryCard(list.get(0));
        } else {
            updateSummaryCard(null);
        }
    }

    private void updateSummaryCard(Invoice inv) {
        this.selectedInvoice = inv;
        if (inv == null) {
            lblSumId.setText("—");
            lblSumClient.setText("—");
            lblSumDate.setText("—");
            lblSumType.setText("—");
            lblSumTotal.setText("$0.00");
            lblSumPaid.setText("$0.00");
            lblSumRemaining.setText("$0.00");
            stampPanel.setStatus("");
            return;
        }

        BigDecimal total = inv.getTotalAmount() != null ? inv.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal paid = inv.getPaidAmount() != null ? inv.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal remaining = inv.getRemainingBalance() != null
                ? inv.getRemainingBalance()
                : total.subtract(paid);
        String status = resolveStatusText(inv);

        lblSumId.setText(formatInvoiceCode(inv.getInvoiceId()));
        lblSumClient.setText(getClientDisplay(inv.getClientId()));
        lblSumDate.setText(inv.getIssueDate() != null ? inv.getIssueDate().format(DATE_FMT) : "—");
        lblSumType.setText(inv.getInvoiceType());
        lblSumTotal.setText(CURRENCY_FMT.format(total));
        lblSumPaid.setText(CURRENCY_FMT.format(paid));
        lblSumRemaining.setText(CURRENCY_FMT.format(remaining));
        stampPanel.setStatus(status);
    }

    private void showPrintablePreview() {
        if (selectedInvoice == null) {
            JOptionPane.showMessageDialog(this, "Please select an invoice first.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String text = String.format(
                "INVOICE RECEIPT\n"
                + "==============================\n"
                + "Invoice ID: %s\n"
                + "Issue Date: %s\n"
                + "Client: %s (ID: %d)\n"
                + "Type: %s\n"
                + "Total Amount: %s\n"
                + "Paid Amount: %s\n"
                + "Remaining Balance: %s\n"
                + "Payment Status: %s\n",
                formatInvoiceCode(selectedInvoice.getInvoiceId()),
                selectedInvoice.getIssueDate() != null ? selectedInvoice.getIssueDate().format(DATE_FMT) : "—",
                getClientDisplay(selectedInvoice.getClientId()),
                selectedInvoice.getClientId(),
                selectedInvoice.getInvoiceType(),
                lblSumTotal.getText(),
                lblSumPaid.getText(),
                lblSumRemaining.getText(),
                resolveStatusText(selectedInvoice)
        );
        JTextArea area = new JTextArea(text);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Print Preview - " + formatInvoiceCode(selectedInvoice.getInvoiceId()),
                JOptionPane.PLAIN_MESSAGE);
    }


    private void openInvoiceDialog(Invoice existing) {
        boolean isEdit = (existing != null);
        JDialog dialog = new JDialog(this, isEdit ? "Edit Invoice" : "Add Invoice", true);
        dialog.setSize(450, 430);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridLayout(8, 2, 10, 10));
        formPanel.setBackground(CONTENT_BG);
        formPanel.setBorder(new EmptyBorder(18, 20, 12, 20));

        JTextField txtId = new JTextField();
        JTextField txtIssueDate = new JTextField(LocalDate.now().format(DATE_FMT));
        JTextField txtTotal = new JTextField();
        JTextField txtPaid = new JTextField("0.00");
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"Installation", "Maintenance"});
        JTextField txtClientId = new JTextField();
        JTextField txtProjectId = new JTextField();
        JTextField txtMaintenanceId = new JTextField();

        if (isEdit) {
            txtId.setText(String.valueOf(existing.getInvoiceId()));
            txtId.setEditable(false);
            txtIssueDate.setText(existing.getIssueDate() != null ? existing.getIssueDate().format(DATE_FMT) : LocalDate.now().format(DATE_FMT));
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
        formPanel.add(new JLabel("Issue Date (dd/MM/yyyy):"));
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
                int id = parseInvoiceId(txtId.getText());
                String dateStr = txtIssueDate.getText().trim();
                LocalDate date = dateStr.contains("/") ? LocalDate.parse(dateStr, DATE_FMT) : LocalDate.parse(dateStr);
                BigDecimal total = new BigDecimal(txtTotal.getText().trim());
                BigDecimal paid = new BigDecimal(txtPaid.getText().trim());
                String type = (String) cmbType.getSelectedItem();
                int clientId = Integer.parseInt(txtClientId.getText().trim());

                if (id <= 0 || clientId <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Invoice ID and Client ID must be positive numbers.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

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
                        id, date, total, paid, remaining,
                        type, status, clientId, projectId, maintenanceId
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
                JOptionPane.showMessageDialog(dialog, "Issue Date must be in dd/MM/yyyy format (e.g., 01/05/2025).",
                        "Input Error", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                String state = ex.getSQLState();
                String msg = switch (state != null ? state : "") {
                    case "23505" -> "Invoice ID already exists.";
                    case "23503" -> "Invalid Client ID, Project ID, or Maintenance ID (record does not exist).";
                    case "23514", "P0001" -> "Database constraint or client-ownership rule violated:\n" + ex.getMessage();
                    default -> "Database error:\n" + ex.getMessage();
                };
                JOptionPane.showMessageDialog(dialog, msg, "SQL Error", JOptionPane.ERROR_MESSAGE);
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

    private int parseInvoiceId(String raw) {
        String cleaned = raw.trim().toUpperCase(Locale.ROOT);
        if (cleaned.startsWith("INV-")) {
            cleaned = cleaned.substring(4).trim();
        }
        return Integer.parseInt(cleaned);
    }

    private String formatInvoiceCode(int id) {
        return String.format("INV-%03d", id);
    }


    private static class StampPanel extends JPanel {
        private String status = "";

        StampPanel() {
            setOpaque(false);
        }

        void setStatus(String status) {
            this.status = status != null ? status : "";
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (status.isEmpty()) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color stampColor;
            if ("Paid".equalsIgnoreCase(status)) {
                stampColor = new Color(34, 150, 83);
            } else if ("Partially Paid".equalsIgnoreCase(status)) {
                stampColor = new Color(36, 99, 175);
            } else {
                stampColor = new Color(210, 50, 65);
            }

            int cx = getWidth() / 2;
            int cy = getHeight() / 2 ;

            AffineTransform old = g2.getTransform();
            g2.rotate(Math.toRadians(-11), cx, cy);

            String text = status.toUpperCase(Locale.ROOT);
            Font font = new Font("Segoe UI", Font.BOLD, text.length() > 10 ? 15 : 18);
            g2.setFont(font);
            FontMetrics fm = g2.getFontMetrics();
            int boxW = fm.stringWidth(text) + 38;
            int boxH = fm.getHeight() + 14;
            int bx = cx - boxW / 2;
            int by = cy - boxH / 2;

            g2.setColor(new Color(stampColor.getRed(), stampColor.getGreen(), stampColor.getBlue(), 22));
            g2.fillRoundRect(bx, by, boxW, boxH, 10, 10);

            g2.setColor(stampColor);
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawRoundRect(bx, by, boxW, boxH, 10, 10);

            g2.drawString(text, cx - fm.stringWidth(text) / 2, cy + fm.getAscent() / 2 - 3);
            g2.setTransform(old);
            g2.dispose();
        }
    }

    private static class PaymentStatusPillRenderer extends DefaultTableCellRenderer {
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
                    int id = parseInvoiceId(code);
                    Invoice inv = invoiceDAO.getInvoiceById(id);
                    if (inv != null) {
                        openInvoiceDialog(inv);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(InvoiceForm.this, ex.getMessage());
                }
            });

            delBtn.addActionListener(e -> {
                String code = String.valueOf(tableModel.getValueAt(currentRow, 0));
                fireEditingStopped();
                int id = parseInvoiceId(code);
                int confirm = JOptionPane.showConfirmDialog(InvoiceForm.this,
                        "Are you sure you want to delete Invoice " + formatInvoiceCode(id) + "?",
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


    private static class InvoiceDocIcon implements Icon {
        private final int w, h;
        private final Color color;
        InvoiceDocIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillRoundRect(x + 3, y + 1, w - 6, h - 2, 4, 4);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int left = x + 7;
            int right = x + w - 7;
            g2.drawLine(left, y + h / 3, right, y + h / 3);
            g2.drawLine(left, y + h / 2 + 1, right, y + h / 2 + 1);
            g2.drawLine(left, y + (2 * h) / 3 + 2, right - 4, y + (2 * h) / 3 + 2);
            g2.dispose();
        }
    }

    private static class EyeIcon implements Icon {
        private final int w, h;
        private final Color color;
        EyeIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawArc(x + 1, y + 1, w - 2, h, 0, 180);
            g2.drawArc(x + 1, y - 1, w - 2, h, 180, 180);
            g2.fillOval(x + w / 2 - 2, y + h / 2 - 2, 4, 4);
            g2.dispose();
        }
    }

    private static class PrintIcon implements Icon {
        private final int w, h;
        private final Color color;
        PrintIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRect(x + 3, y + 1, w - 6, 4);
            g2.fillRoundRect(x + 1, y + 5, w - 2, 5, 2, 2);
            g2.setColor(Color.WHITE);
            g2.fillRect(x + 4, y + 8, w - 8, 5);
            g2.setColor(color);
            g2.drawRect(x + 4, y + 8, w - 8, 5);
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

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new InvoiceForm().setVisible(true));
    }
}