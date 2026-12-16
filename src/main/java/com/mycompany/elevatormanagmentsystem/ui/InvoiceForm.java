package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.dao.InvoiceDAO;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.Invoice;
import com.mycompany.elevatormanagmentsystem.ui.components.ReportExportUtil;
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
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.MediaPrintableArea;
import javax.print.attribute.standard.MediaSizeName;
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

        JButton exportBtn = new JButton("Export CSV");
        exportBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        exportBtn.setBackground(Color.WHITE);
        exportBtn.setForeground(SIDEBAR_BG);
        exportBtn.setFocusPainted(false);
        exportBtn.setPreferredSize(new Dimension(125, 38));
        exportBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exportBtn.putClientProperty("JButton.buttonType", "roundRect");
        exportBtn.addActionListener(e ->
            ReportExportUtil.exportTableToCSV(this, table, "Invoices_Report")
        );

        JButton addButton = new JButton("+  Add Invoice");
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addButton.setBackground(PRIMARY_BLUE);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setPreferredSize(new Dimension(155, 38));
        addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButton.putClientProperty("JButton.buttonType", "roundRect");
        addButton.addActionListener(e -> openInvoiceDialog(null));

        JPanel rightToolbarBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightToolbarBtns.setOpaque(false);
        rightToolbarBtns.add(exportBtn);
        rightToolbarBtns.add(addButton);

        toolbar.add(searchBox, BorderLayout.CENTER);
        toolbar.add(rightToolbarBtns, BorderLayout.EAST);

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
        table.getColumnModel().getColumn(9).setMinWidth(92);
        table.getColumnModel().getColumn(9).setMaxWidth(92);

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
        String sql = "SELECT ClientID, FirstName || ' ' || LastName AS FullName FROM Clients";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientNamesMap.put(rs.getInt("ClientID"), rs.getString("FullName"));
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

        String invoiceCode = formatInvoiceCode(selectedInvoice.getInvoiceId());
        String clientName = getClientDisplay(selectedInvoice.getClientId());
        String clientPhone = "—";
        String clientAddress = "—";
        String referenceDetails = selectedInvoice.getInvoiceType() + " Services";

        if (connection != null) {
            String detailsSql = """
                SELECT c.FirstName || ' ' || c.LastName AS FullName,
                       c.Phone,
                       c.City || ' - ' || c.Street AS Address,
                       COALESCE(
                           'Project #' || ip.ProjectID || ': ' || ip.ProjectName || ' (' || b1.BuildingName || ')',
                           'Maintenance #' || mv.MaintenanceID || ': ' || mv.MaintenanceType || ' - Elevator #' || mv.ElevatorID || ' (' || b2.BuildingName || ')',
                           ?
                       ) AS RefInfo
                FROM Clients c
                LEFT JOIN Installation_Projects ip ON ip.ProjectID = ?
                LEFT JOIN Buildings b1 ON ip.BuildingID = b1.BuildingID
                LEFT JOIN Maintenance_and_Visits mv ON mv.MaintenanceID = ?
                LEFT JOIN Elevators e ON mv.ElevatorID = e.ElevatorID
                LEFT JOIN Buildings b2 ON e.BuildingID = b2.BuildingID
                WHERE c.ClientID = ?
                """;
            try (PreparedStatement ps = connection.prepareStatement(detailsSql)) {
                ps.setString(1, referenceDetails);
                ps.setObject(2, selectedInvoice.getProjectId());
                ps.setObject(3, selectedInvoice.getMaintenanceId());
                ps.setInt(4, selectedInvoice.getClientId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        clientName = rs.getString("FullName");
                        clientPhone = rs.getString("Phone");
                        clientAddress = rs.getString("Address");
                        referenceDetails = rs.getString("RefInfo");
                    }
                }
            } catch (SQLException ignored) {
            }
        }

        String issueDate = selectedInvoice.getIssueDate() != null ? selectedInvoice.getIssueDate().format(DATE_FMT) : "—";
        String invoiceType = selectedInvoice.getInvoiceType() != null ? selectedInvoice.getInvoiceType() : "Service";
        String status = resolveStatusText(selectedInvoice);

        BigDecimal total = selectedInvoice.getTotalAmount() != null ? selectedInvoice.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal paid = selectedInvoice.getPaidAmount() != null ? selectedInvoice.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal remaining = selectedInvoice.getRemainingBalance() != null
                ? selectedInvoice.getRemainingBalance()
                : total.subtract(paid);

        String statusColor = "Paid".equalsIgnoreCase(status) ? "#15803D"
                : ("Partially Paid".equalsIgnoreCase(status) ? "#B45309" : "#DC2626");
        String statusBg = "Paid".equalsIgnoreCase(status) ? "#DCFCE7"
                : ("Partially Paid".equalsIgnoreCase(status) ? "#FEF3C7" : "#FEE2E2");

        String html = String.format("""
            <html>
            <head>
            <style>
                body {
                    font-family: 'Segoe UI', Arial, sans-serif;
                    color: #1E293B;
                    margin: 0;
                    padding: 10px 14px;
                    background-color: #FFFFFF;
                }
                .header-table {
                    width: 100%%;
                    border-collapse: collapse;
                    border-bottom: 2.5px solid #123F77;
                }
                .company-name {
                    font-size: 16px;
                    font-weight: bold;
                    color: #123F77;
                    letter-spacing: 0.3px;
                    margin: 0 0 2px 0;
                    white-space: nowrap;
                }
                .company-sub {
                    font-size: 10px;
                    color: #5F738C;
                    line-height: 1.35;
                }
                .inv-title {
                    font-size: 20px;
                    font-weight: bold;
                    color: #2463AF;
                    text-align: right;
                    margin: 0 0 2px 0;
                }
                .inv-code {
                    font-size: 11.5px;
                    font-weight: bold;
                    color: #123F77;
                    text-align: right;
                    white-space: nowrap;
                }
                .info-box {
                    width: 100%%;
                    border-collapse: collapse;
                    margin-top: 12px;
                    background-color: #F4F8FE;
                    border: 1px solid #CEDDF0;
                }
                .info-box td {
                    padding: 10px 12px;
                    vertical-align: top;
                }
                .section-cap {
                    font-size: 9px;
                    font-weight: bold;
                    color: #5F738C;
                    text-transform: uppercase;
                    margin-bottom: 2px;
                }
                .client-title {
                    font-size: 13.5px;
                    font-weight: bold;
                    color: #123F77;
                    margin-bottom: 2px;
                }
                .client-sub {
                    font-size: 10.5px;
                    color: #475569;
                    line-height: 1.35;
                }
                .items-table {
                    width: 100%%;
                    border-collapse: collapse;
                    margin-top: 14px;
                    border: 1px solid #CEDDF0;
                }
                .items-table th {
                    background-color: #123F77;
                    color: #FFFFFF;
                    font-size: 11px;
                    font-weight: bold;
                    padding: 8px 12px;
                    text-align: left;
                }
                .items-table td {
                    padding: 10px 12px;
                    font-size: 11.5px;
                    border-bottom: 1px solid #E2ECF9;
                }
                .totals-table {
                    width: 260px;
                    border-collapse: collapse;
                    margin-top: 12px;
                    border: 1px solid #CEDDF0;
                }
                .totals-table td {
                    padding: 6px 10px;
                    font-size: 11px;
                    border-bottom: 1px solid #E2ECF9;
                }
                .grand-left {
                    background-color: #E2ECF9;
                    border-left: 4px solid #123F77;
                    font-size: 12px;
                    font-weight: bold;
                    color: #123F77;
                    padding: 9px 10px;
                    white-space: nowrap;
                }
                .grand-right {
                    background-color: #E2ECF9;
                    font-size: 12.5px;
                    font-weight: bold;
                    color: #123F77;
                    padding: 9px 10px;
                    text-align: right;
                    white-space: nowrap;
                }
                .footer {
                    margin-top: 18px;
                    padding-top: 8px;
                    border-top: 1px solid #E2ECF9;
                    text-align: center;
                    font-size: 9.5px;
                    color: #5F738C;
                }
            </style>
            </head>
            <body>
                <table class="header-table">
                    <tr>
                        <td style="width: 72%%; padding-bottom: 8px; vertical-align: top;">
                            <div class="company-name">ELEVATOR MANAGEMENT SYSTEM</div>
                            <div class="company-sub">Installation &bull; Modernization &bull; Preventive Maintenance</div>
                            <div class="company-sub">Nablus, Palestine &bull; Tel: 09-2345678</div>
                        </td>
                        <td style="width: 28%%; padding-bottom: 8px; vertical-align: top; text-align: right;">
                            <div class="inv-title">INVOICE</div>
                            <div class="inv-code">Invoice #: %s</div>
                        </td>
                    </tr>
                </table>

                <table class="info-box">
                    <tr>
                        <td style="width: 58%%;">
                            <div class="section-cap">Billed To</div>
                            <div class="client-title">%s</div>
                            <div class="client-sub">Phone: %s &nbsp;|&nbsp; Address: %s</div>
                        </td>
                        <td style="width: 42%%; text-align: right;">
                            <div style="font-size: 10.5px; margin-bottom: 3px; white-space: nowrap;">
                                <span style="color:#5F738C; font-weight:bold;">Issue Date: </span>
                                <span style="font-weight:bold; color:#123F77;">%s</span>
                            </div>
                            <div style="font-size: 10.5px; margin-bottom: 4px; white-space: nowrap;">
                                <span style="color:#5F738C; font-weight:bold;">Invoice Type: </span>
                                <span style="font-weight:bold; color:#123F77;">%s</span>
                            </div>
                            <div style="white-space: nowrap;">
                                <span style="color:#5F738C; font-size:10.5px; font-weight:bold;">Status: </span>
                                <span style="background-color:%s; color:%s; font-size:10px; font-weight:bold; padding:2px 8px;">%s</span>
                            </div>
                        </td>
                    </tr>
                </table>

                <table class="items-table">
                    <thead>
                        <tr>
                            <th style="width: 78%%;">Description / Project &amp; Maintenance Reference</th>
                            <th style="width: 22%%; text-align: right; white-space: nowrap;">Total Amount</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td>
                                <strong style="color:#123F77;">%s Services</strong> &mdash;
                                <span style="font-size: 10.5px; color: #475569;">%s</span>
                            </td>
                            <td style="text-align: right; font-weight: bold; font-size: 12px; white-space: nowrap;">%s</td>
                        </tr>
                    </tbody>
                </table>

                <table style="width: 100%%; border-collapse: collapse;">
                    <tr>
                        <td style="vertical-align: bottom; font-size: 10px; color: #5F738C; padding-top: 12px;">
                            Payment Method: Official Receipt / Bank Transfer
                        </td>
                        <td style="width: 260px; text-align: right;">
                            <table class="totals-table">
                                <tr>
                                    <td style="color:#5F738C; font-weight:bold;">Subtotal:</td>
                                    <td style="text-align:right; font-weight:bold; white-space:nowrap;">%s</td>
                                </tr>
                                <tr>
                                    <td style="color:#15803D; font-weight:bold;">Paid Amount:</td>
                                    <td style="text-align:right; color:#15803D; font-weight:bold; white-space:nowrap;">%s</td>
                                </tr>
                                <tr>
                                    <td style="color:#5F738C; font-weight:bold;">Remaining Balance:</td>
                                    <td style="text-align:right; font-weight:bold; white-space:nowrap;">%s</td>
                                </tr>
                                <tr>
                                    <td class="grand-left">GRAND TOTAL:</td>
                                    <td class="grand-right">%s</td>
                                </tr>
                            </table>
                        </td>
                    </tr>
                </table>

                <div class="footer">
                    Thank you for your business &bull; Computer-generated official invoice
                </div>
            </body>
            </html>
            """,
            invoiceCode,
            clientName, clientPhone, clientAddress,
            issueDate, invoiceType,
            statusBg, statusColor, status.toUpperCase(Locale.ROOT),
            invoiceType, referenceDetails, CURRENCY_FMT.format(total),
            CURRENCY_FMT.format(total),
            CURRENCY_FMT.format(paid),
            CURRENCY_FMT.format(remaining),
            CURRENCY_FMT.format(total)
        );

        JEditorPane editorPane = new JEditorPane("text/html", html);
        editorPane.setEditable(false);
        editorPane.setCaretPosition(0);

        JDialog previewDialog = new JDialog(this, "Invoice Print Preview - " + invoiceCode, true);
        previewDialog.setSize(820, 560);
        previewDialog.setLocationRelativeTo(this);
        previewDialog.setLayout(new BorderLayout());

        JScrollPane scrollPane = new JScrollPane(editorPane);
        scrollPane.setBorder(new EmptyBorder(12, 14, 12, 14));
        scrollPane.getViewport().setBackground(CONTENT_BG);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottomBar.setBackground(CONTENT_BG);

        JButton btnPrintNow = new JButton("Print / Save PDF", new PrintIcon(14, 14, Color.WHITE));
        btnPrintNow.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnPrintNow.setBackground(PRIMARY_BLUE);
        btnPrintNow.setForeground(Color.WHITE);
        btnPrintNow.setFocusPainted(false);
        btnPrintNow.setPreferredSize(new Dimension(165, 36));
        btnPrintNow.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPrintNow.addActionListener(e -> {
            try {
                PrintRequestAttributeSet attrs = new HashPrintRequestAttributeSet();
                attrs.add(MediaSizeName.ISO_A4);
                attrs.add(new MediaPrintableArea(
                        10f, 10f, 190f, 277f, MediaPrintableArea.MM));
                editorPane.print(null, null, true, null, attrs, true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(previewDialog, "Print error: " + ex.getMessage(),
                        "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnClose = new JButton("Close");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnClose.setBackground(Color.WHITE);
        btnClose.setForeground(SIDEBAR_BG);
        btnClose.setFocusPainted(false);
        btnClose.setPreferredSize(new Dimension(95, 36));
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> previewDialog.dispose());

        bottomBar.add(btnClose);
        bottomBar.add(btnPrintNow);

        previewDialog.add(scrollPane, BorderLayout.CENTER);
        previewDialog.add(bottomBar, BorderLayout.SOUTH);
        previewDialog.setVisible(true);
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
        } else {
            try {
                txtId.setText(formatInvoiceCode(invoiceDAO.getNextInvoiceId()));
                txtId.setEditable(false);
            } catch (SQLException ex) {
                txtId.setEditable(true);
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
                    JOptionPane.showMessageDialog(
                            this,
                            isEdit ? "Invoice updated successfully!" : "Invoice added successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE
                    );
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

            Color stampColor = switch (status.toLowerCase(Locale.ROOT)) {
                case "paid" -> new Color(26, 168, 92);
                case "partially paid" -> new Color(217, 119, 6);
                default -> DANGER_RED;
            };

            int cx = getWidth() / 2 + 12;
            int cy = getHeight() / 2;
            AffineTransform old = g2.getTransform();
            g2.translate(cx, cy);
            g2.rotate(Math.toRadians(-12));

            g2.setColor(new Color(stampColor.getRed(), stampColor.getGreen(), stampColor.getBlue(), 24));
            g2.fillRoundRect(-78, -20, 156, 40, 10, 10);

            g2.setColor(stampColor);
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawRoundRect(-78, -20, 156, 40, 10, 10);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            FontMetrics fm = g2.getFontMetrics();
            String label = status.toUpperCase(Locale.ROOT);
            g2.drawString(label, -fm.stringWidth(label) / 2, fm.getAscent() / 2 - 2);

            g2.setTransform(old);
            g2.dispose();
        }
    }

    private static class PaymentStatusPillRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String status = value != null ? value.toString() : "Unpaid";
            lbl.setText(status);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));

            Color fg = switch (status.toLowerCase(Locale.ROOT)) {
                case "paid" -> new Color(0, 153, 68);
                case "partially paid" -> new Color(180, 95, 6);
                default -> new Color(204, 0, 0);
            };
            lbl.setForeground(fg);
            lbl.setBackground(isSelected ? TABLE_HEADER_BG : Color.WHITE);
            return lbl;
        }
    }

    private class ActionCellRenderer extends JPanel implements TableCellRenderer {
        ActionCellRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 6, 6));
            setOpaque(true);
            JButton btnEdit = createMiniActionBtn(new EditPenIcon(14, 14, Color.WHITE), PRIMARY_BLUE);
            JButton btnDel = createMiniActionBtn(new TrashIcon(14, 14, Color.WHITE), DANGER_RED);
            add(btnEdit);
            add(btnDel);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? TABLE_HEADER_BG : Color.WHITE);
            return this;
        }
    }

    private class ActionCellEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel;
        private int currentRow;

        ActionCellEditor() {
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
            panel.setOpaque(true);
            panel.setBackground(TABLE_HEADER_BG);

            JButton btnEdit = createMiniActionBtn(new EditPenIcon(14, 14, Color.WHITE), PRIMARY_BLUE);
            JButton btnDel = createMiniActionBtn(new TrashIcon(14, 14, Color.WHITE), DANGER_RED);

            btnEdit.addActionListener(e -> {
                fireEditingStopped();
                if (currentRow >= 0 && currentRow < displayedInvoices.size()) {
                    openInvoiceDialog(displayedInvoices.get(currentRow));
                }
            });

            btnDel.addActionListener(e -> {
                fireEditingStopped();
                if (currentRow >= 0 && currentRow < displayedInvoices.size()) {
                    deleteInvoiceAt(currentRow);
                }
            });

            panel.add(btnEdit);
            panel.add(btnDel);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.currentRow = row;
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }

    private JButton createMiniActionBtn(Icon icon, Color bgColor) {
        JButton b = new JButton(icon);
        b.setPreferredSize(new Dimension(32, 28));
        b.setBackground(bgColor);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder());
        b.putClientProperty("JButton.buttonType", "roundRect");
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void deleteInvoiceAt(int row) {
        Invoice target = displayedInvoices.get(row);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete invoice " + formatInvoiceCode(target.getInvoiceId()) + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (invoiceDAO.deleteInvoice(target.getInvoiceId())) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Invoice deleted successfully.",
                            "Deleted",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    loadInvoices();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting invoice:\n" + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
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
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawOval(x + 2, y + 2, 9, 9);
            g2.drawLine(x + 10, y + 10, x + 14, y + 14);
            g2.dispose();
        }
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
            g2.fillRoundRect(x + 3, y + 2, w - 6, h - 4, 4, 4);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 7, y + h / 3, x + w - 7, y + h / 3);
            g2.drawLine(x + 7, y + h / 2, x + w - 7, y + h / 2);
            g2.drawLine(x + 7, y + (2 * h) / 3, x + w - 10, y + (2 * h) / 3);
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
            g2.fillRect(x + 3, y + 1, w - 6, 3);
            g2.fillRoundRect(x + 1, y + 4, w - 2, 6, 2, 2);
            g2.setColor(Color.WHITE);
            g2.fillRect(x + 4, y + 8, w - 8, 5);
            g2.setColor(color);
            g2.drawRect(x + 4, y + 8, w - 8, 5);
            g2.dispose();
        }
    }

    private static class EditPenIcon implements Icon {
        private final int w, h;
        private final Color color;
        EditPenIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            Polygon body = new Polygon(
                new int[]{x + 3, x + w - 5, x + w - 2, x + 6},
                new int[]{y + h - 6, y + 2, y + 5, y + h - 3},
                4
            );
            g2.fillPolygon(body);
            Polygon tip = new Polygon(
                new int[]{x + 2, x + 3, x + 6},
                new int[]{y + h - 2, y + h - 6, y + h - 3},
                3
            );
            g2.fillPolygon(tip);
            g2.dispose();
        }
    }

    private static class TrashIcon implements Icon {
        private final int w, h;
        private final Color color;
        TrashIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawRect(x + 5, y + 1, w - 10, 2);
            g2.drawLine(x + 2, y + 3, x + w - 2, y + 3);
            g2.drawRoundRect(x + 3, y + 4, w - 6, h - 6, 2, 2);
            g2.drawLine(x + 6, y + 6, x + 6, y + h - 4);
            g2.drawLine(x + w - 6, y + 6, x + w - 6, y + h - 4);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new InvoiceForm().setVisible(true));
    }
}