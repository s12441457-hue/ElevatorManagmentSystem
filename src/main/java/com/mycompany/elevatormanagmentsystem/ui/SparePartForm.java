package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.dao.SparePartDAO;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.SparePart;
import com.mycompany.elevatormanagmentsystem.ui.components.ReportExportUtil;
import com.mycompany.elevatormanagmentsystem.ui.components.SidebarPanel;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

public class SparePartForm extends JFrame {

    private final Connection connection;
    private final SparePartDAO sparePartDAO = new SparePartDAO();
    private List<SparePart> allParts = new ArrayList<>();

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JLabel countLabel;

    private JLabel lblTotalParts;
    private JLabel lblLowStock;
    private JLabel lblTotalValue;

    private static final Color SIDEBAR_BG = new Color(18, 63, 119);
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);
    private static final Color CONTENT_BG = new Color(240, 245, 252);
    private static final Color TABLE_HEADER_BG = new Color(226, 236, 249);
    private static final Color BORDER_BLUE = new Color(206, 221, 240);
    private static final Color DANGER_RED = new Color(220, 53, 69);

    public SparePartForm() {
        this(getSafeConnection());
    }

    public SparePartForm(Connection connection) {
        this.connection = connection;

        setTitle("Elevator Management System");
        setSize(1180, 720);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(new SidebarPanel(this, "Spare Parts", this.connection), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        loadSpareParts();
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
        main.setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel topSection = new JPanel(new BorderLayout(0, 14));
        topSection.setOpaque(false);

        topSection.add(createHeaderBanner(), BorderLayout.NORTH);
        topSection.add(createStatsRow(), BorderLayout.CENTER);
        topSection.add(createToolbar(), BorderLayout.SOUTH);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(new LineBorder(BORDER_BLUE, 1, true));

        String[] columns = {
            "Part ID", "Part Name", "Unit Price",
            "Stock Quantity", "Reorder Level", "Status", "Actions"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(44);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.setGridColor(CONTENT_BG);
        table.setSelectionBackground(TABLE_HEADER_BG);
        table.setSelectionForeground(SIDEBAR_BG);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(SIDEBAR_BG);
        header.setPreferredSize(new Dimension(0, 40));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                if (column == 2 || column == 3) {
                    lbl.setForeground(PRIMARY_BLUE);
                    lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                } else {
                    lbl.setForeground(SIDEBAR_BG);
                    lbl.setFont(new Font("Segoe UI", column == 0 ? Font.BOLD : Font.PLAIN, 13));
                }
                return lbl;
            }
        };

        for (int i = 0; i < 5; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        table.getColumnModel().getColumn(0).setPreferredWidth(95);
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(125);
        table.getColumnModel().getColumn(4).setPreferredWidth(125);
        table.getColumnModel().getColumn(5).setPreferredWidth(135);

        table.getColumnModel().getColumn(5).setCellRenderer(new StockStatusCellRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new ActionCellRenderer());
        table.getColumnModel().getColumn(6).setCellEditor(new ActionCellEditor());
        table.getColumnModel().getColumn(6).setMinWidth(100);
        table.getColumnModel().getColumn(6).setMaxWidth(100);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_BLUE),
                new EmptyBorder(10, 16, 10, 16)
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

        JLabel iconLbl = new JLabel(new CubeBoxIcon(32, 32, SIDEBAR_BG));

        JLabel titleLbl = new JLabel("Spare Parts Inventory");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(SIDEBAR_BG);

        JLabel subLbl = new JLabel("Monitor stock quantities, reorder thresholds, and total inventory value");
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

    private JPanel createStatsRow() {
        JPanel grid = new JPanel(new GridLayout(1, 3, 16, 0));
        grid.setOpaque(false);
        grid.setPreferredSize(new Dimension(0, 82));

        lblTotalParts = new JLabel("0");
        lblLowStock = new JLabel("0");
        lblTotalValue = new JLabel("$0");

        grid.add(createStatCard(new CubeBoxIcon(34, 34, PRIMARY_BLUE), lblTotalParts, "Total Parts"));
        grid.add(createStatCard(new WarningTriangleIcon(34, 34, new Color(245, 158, 11)), lblLowStock, "Low Stock"));
        grid.add(createStatCard(new DollarBadgeIcon(34, 34, new Color(22, 163, 74)), lblTotalValue, "Total Value"));

        return grid;
    }

    private JPanel createStatCard(Icon icon, JLabel valueLabel, String subtitle) {
        JPanel card = new JPanel(new BorderLayout(14, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(12, 18, 12, 16)
        ));

        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);
        iconLbl.setPreferredSize(new Dimension(40, 40));

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(SIDEBAR_BG);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLbl.setForeground(new Color(82, 102, 130));

        textCol.add(valueLabel);
        textCol.add(Box.createVerticalStrut(2));
        textCol.add(subLbl);

        card.add(iconLbl, BorderLayout.WEST);
        card.add(textCol, BorderLayout.CENTER);
        return card;
    }

    private JPanel createToolbar() {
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
        searchField.putClientProperty("JTextField.placeholderText", "Search by Part Name or ID...");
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

        JButton exportBtn = new JButton("Export CSV");
        exportBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        exportBtn.setBackground(Color.WHITE);
        exportBtn.setForeground(SIDEBAR_BG);
        exportBtn.setFocusPainted(false);
        exportBtn.setPreferredSize(new Dimension(120, 40));
        exportBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exportBtn.putClientProperty("JButton.buttonType", "roundRect");
        exportBtn.addActionListener(e ->
            ReportExportUtil.exportTableToCSV(this, table, "Spare_Parts_Inventory")
        );

        JButton addButton = new JButton("Add Part  +");
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addButton.setBackground(SIDEBAR_BG);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setPreferredSize(new Dimension(150, 40));
        addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButton.putClientProperty("JButton.buttonType", "roundRect");
        addButton.addActionListener(e -> openSparePartDialog(null));

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightActions.setOpaque(false);
        rightActions.add(exportBtn);
        rightActions.add(addButton);

        toolbar.add(searchBox, BorderLayout.CENTER);
        toolbar.add(rightActions, BorderLayout.EAST);
        return toolbar;
    }

    private void loadSpareParts() {
        try {
            allParts = sparePartDAO.getAllSpareParts();
            if (allParts == null) {
                allParts = new ArrayList<>();
            }
            updateStats();
            filterTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading spare parts:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            filterTable();
        }
    }

    private void updateStats() {
        int totalPartsCount = allParts.size();
        int lowStockCount = 0;
        BigDecimal totalInventoryValue = BigDecimal.ZERO;

        for (SparePart p : allParts) {
            if (p.getStockQuantity() <= p.getReorderLevel()) {
                lowStockCount++;
            }
            if (p.getUnitPrice() != null && p.getStockQuantity() > 0) {
                totalInventoryValue = totalInventoryValue.add(
                        p.getUnitPrice().multiply(BigDecimal.valueOf(p.getStockQuantity()))
                );
            }
        }

        lblTotalParts.setText(String.valueOf(totalPartsCount));
        lblLowStock.setText(String.valueOf(lowStockCount));
        lblTotalValue.setText(String.format("$%,.0f", totalInventoryValue));
    }

    private void filterTable() {
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<SparePart> filtered = new ArrayList<>();
        for (SparePart p : allParts) {
            String name = p.getPartName() != null ? p.getPartName().toLowerCase(Locale.ROOT) : "";
            String rawId = String.valueOf(p.getPartId());
            String codeId = formatPartCode(p.getPartId()).toLowerCase(Locale.ROOT);
            if (query.isEmpty() || name.contains(query) || rawId.contains(query) || codeId.contains(query)) {
                filtered.add(p);
            }
        }
        renderTable(filtered);
    }

    private String getStockStatusText(SparePart p) {
        if (p.getStockQuantity() <= 0) {
            return "Out of Stock";
        } else if (p.getStockQuantity() <= p.getReorderLevel()) {
            return "Low Stock";
        }
        return "In Stock";
    }

    private void renderTable(List<SparePart> list) {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        tableModel.setRowCount(0);
        int lowCount = 0;
        for (SparePart p : list) {
            String status = getStockStatusText(p);
            if (!"In Stock".equals(status)) {
                lowCount++;
            }
            String priceStr = p.getUnitPrice() != null ? String.format("$%,.2f", p.getUnitPrice()) : "$0.00";
            tableModel.addRow(new Object[]{
                formatPartCode(p.getPartId()),
                p.getPartName(),
                priceStr,
                p.getStockQuantity(),
                p.getReorderLevel(),
                status,
                ""
            });
        }
        countLabel.setText("Showing " + list.size() + " entries (" + lowCount + " low/out of stock)");
    }

    private String formatPartCode(int id) {
        return String.format("SP-%03d", id);
    }

    private int parsePartId(String raw) {
        String cleaned = raw.trim().toUpperCase(Locale.ROOT);
        if (cleaned.startsWith("SP-")) {
            cleaned = cleaned.substring(3).trim();
        }
        return Integer.parseInt(cleaned);
    }

    private void openSparePartDialog(SparePart existing) {
        boolean isEdit = (existing != null);
        JDialog dialog = new JDialog(this, isEdit ? "Edit Spare Part (" + formatPartCode(existing.getPartId()) + ")" : "Add Spare Part", true);
        dialog.setSize(430, 330);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBackground(CONTENT_BG);
        formPanel.setBorder(new EmptyBorder(18, 20, 12, 20));

        JTextField txtId = new JTextField();
        JTextField txtName = new JTextField();
        JTextField txtPrice = new JTextField();
        JTextField txtStockQty = new JTextField();
        JTextField txtReorderLevel = new JTextField();

        if (isEdit) {
            txtId.setText(formatPartCode(existing.getPartId()));
            txtId.setEditable(false);
            txtName.setText(existing.getPartName());
            txtPrice.setText(existing.getUnitPrice() != null ? existing.getUnitPrice().toPlainString() : "");
            txtStockQty.setText(String.valueOf(existing.getStockQuantity()));
            txtReorderLevel.setText(String.valueOf(existing.getReorderLevel()));
        } else {
            try {
                txtId.setText(formatPartCode(sparePartDAO.getNextPartId()));
                txtId.setEditable(false);
            } catch (SQLException ex) {
                txtId.putClientProperty("JTextField.placeholderText", "e.g. 1 or SP-001");
                txtId.setEditable(true);
            }
            txtReorderLevel.setText("10");
        }

        formPanel.add(new JLabel("Part ID:"));
        formPanel.add(txtId);
        formPanel.add(new JLabel("Part Name:"));
        formPanel.add(txtName);
        formPanel.add(new JLabel("Unit Price ($):"));
        formPanel.add(txtPrice);
        formPanel.add(new JLabel("Stock Quantity:"));
        formPanel.add(txtStockQty);
        formPanel.add(new JLabel("Reorder Level:"));
        formPanel.add(txtReorderLevel);

        JButton btnSave = new JButton(isEdit ? "Update" : "Save");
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
                int id = parsePartId(txtId.getText());
                String name = txtName.getText().trim();
                BigDecimal unitPrice = new BigDecimal(txtPrice.getText().trim().replace("$", ""));
                int stockQty = Integer.parseInt(txtStockQty.getText().trim());
                int reorderLevel = Integer.parseInt(txtReorderLevel.getText().trim());

                if (id <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Part ID must be greater than zero.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Part Name is required.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (unitPrice.compareTo(BigDecimal.ZERO) < 0 || stockQty < 0 || reorderLevel < 0) {
                    JOptionPane.showMessageDialog(dialog, "Price, Stock Quantity, and Reorder Level must be non-negative.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                SparePart part = new SparePart(id, name, unitPrice, stockQty, reorderLevel);

                boolean ok = isEdit ? sparePartDAO.updateSparePart(part) : sparePartDAO.addSparePart(part);
                if (ok) {
                    dialog.dispose();
                    JOptionPane.showMessageDialog(
                            this,
                            isEdit ? "Spare part updated successfully!" : "Spare part added successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    loadSpareParts();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers for ID, Price, Stock Quantity, and Reorder Level.",
                        "Input Error", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                String state = ex.getSQLState();
                String msg = switch (state != null ? state : "") {
                    case "23505" -> "Part ID already exists.";
                    case "23514" -> "Database constraint violated (Unit Price, Stock Quantity, and Reorder Level must be >= 0).";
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

    private static class StockStatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String status = value != null ? value.toString() : "";
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));

            if ("In Stock".equalsIgnoreCase(status)) {
                lbl.setForeground(new Color(21, 128, 61));
            } else if ("Low Stock".equalsIgnoreCase(status)) {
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
            add(createMiniIconBtn(new TrashBinIcon(13, 13, Color.WHITE), DANGER_RED));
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
            JButton delBtn = createMiniIconBtn(new TrashBinIcon(13, 13, Color.WHITE), DANGER_RED);

            editBtn.addActionListener(e -> {
                String code = String.valueOf(tableModel.getValueAt(currentRow, 0));
                fireEditingStopped();
                try {
                    int id = parsePartId(code);
                    SparePart part = sparePartDAO.getSparePartById(id);
                    if (part != null) {
                        openSparePartDialog(part);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(SparePartForm.this, ex.getMessage());
                }
            });

            delBtn.addActionListener(e -> {
                String code = String.valueOf(tableModel.getValueAt(currentRow, 0));
                fireEditingStopped();
                int id = parsePartId(code);
                int confirm = JOptionPane.showConfirmDialog(SparePartForm.this,
                        "Are you sure you want to delete Spare Part " + formatPartCode(id) + "?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        if (sparePartDAO.deleteSparePart(id)) {
                            JOptionPane.showMessageDialog(
                                    SparePartForm.this,
                                    "Spare part deleted successfully.",
                                    "Deleted",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                            loadSpareParts();
                        }
                    } catch (SQLException ex) {
                        String msg = "23503".equals(ex.getSQLState())
                                ? "Cannot delete this spare part because it is used in maintenance visits."
                                : "Cannot delete:\n" + ex.getMessage();
                        JOptionPane.showMessageDialog(SparePartForm.this, msg,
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
        btn.setPreferredSize(new Dimension(30, 26));
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setFocusPainted(false);
        return btn;
    }

    private JButton createMiniIconBtn(Icon icon, Color bg) {
        JButton btn = new JButton(icon);
        btn.setBackground(bg);
        btn.setPreferredSize(new Dimension(30, 26));
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setFocusPainted(false);
        return btn;
    }

    private static class CubeBoxIcon implements Icon {
        private final int w, h;
        private final Color color;
        CubeBoxIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cx = x + w / 2;
            int topY = y + 3;
            int midY = y + (int) (h * 0.34);
            int botY = y + h - 3;
            int leftX = x + 3;
            int rightX = x + w - 3;

            g2.setColor(color.brighter());
            Polygon top = new Polygon(
                    new int[]{cx, rightX, cx, leftX},
                    new int[]{topY, midY, midY + (midY - topY), midY}, 4
            );
            g2.fill(top);

            g2.setColor(color);
            int centerMidY = midY + (midY - topY);
            Polygon left = new Polygon(
                    new int[]{leftX, cx, cx, leftX},
                    new int[]{midY, centerMidY, botY, botY - (midY - topY)}, 4
            );
            g2.fill(left);

            g2.setColor(color.darker());
            Polygon right = new Polygon(
                    new int[]{cx, rightX, rightX, cx},
                    new int[]{centerMidY, midY, botY - (midY - topY), botY}, 4
            );
            g2.fill(right);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.3f));
            g2.drawLine(leftX, midY, cx, centerMidY);
            g2.drawLine(rightX, midY, cx, centerMidY);
            g2.drawLine(cx, centerMidY, cx, botY);

            g2.dispose();
        }
    }

    private static class WarningTriangleIcon implements Icon {
        private final int w, h;
        private final Color color;
        WarningTriangleIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            Polygon tri = new Polygon(
                    new int[]{x + w / 2, x + w - 2, x + 2},
                    new int[]{y + 3, y + h - 3, y + h - 3}, 3
            );
            g2.fill(tri);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + w / 2, y + 11, x + w / 2, y + h - 11);
            g2.fillOval(x + w / 2 - 1, y + h - 8, 3, 3);
            g2.dispose();
        }
    }

    private static class DollarBadgeIcon implements Icon {
        private final int w, h;
        private final Color color;
        DollarBadgeIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(220, 252, 231));
            g2.fillOval(x + 1, y + 1, w - 2, h - 2);

            g2.setColor(color);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
            FontMetrics fm = g2.getFontMetrics();
            String s = "$";
            g2.drawString(s, x + (w - fm.stringWidth(s)) / 2, y + (h + fm.getAscent() - fm.getDescent()) / 2);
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
        SwingUtilities.invokeLater(() -> new SparePartForm().setVisible(true));
    }
}