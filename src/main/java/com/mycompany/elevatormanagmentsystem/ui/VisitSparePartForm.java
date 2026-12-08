package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.dao.VisitSparePartDAO;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.VisitSparePart;
import com.mycompany.elevatormanagmentsystem.ui.components.SidebarPanel;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VisitSparePartForm extends JFrame {

    private final VisitSparePartDAO dao;
    private final Connection connection;

    private JComboBox<String> cmbMaintenance;
    private JComboBox<String> cmbSparePart;
    private JSpinner spnQuantity;
    private JTextField txtSearch;

    private JLabel lblModeBadge;
    private JLabel lblAvailableStock;

    private JTable table;
    private DefaultTableModel tableModel;

    private static final Color SIDEBAR_BG = new Color(18, 63, 119);
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);
    private static final Color SKY_ACCENT = new Color(66, 133, 214);
    private static final Color CONTENT_BG = new Color(240, 245, 252);
    private static final Color TABLE_HEADER_BG = new Color(226, 236, 249);
    private static final Color BORDER_BLUE = new Color(206, 221, 240);
    private static final Color DANGER_RED = new Color(220, 53, 69);

    public VisitSparePartForm() {
        this(getDefaultConnection());
    }

    private static Connection getDefaultConnection() {
        try {
            return DBConnection.getConnection();
        } catch (SQLException e) {
            return null;
        }
    }

    public VisitSparePartForm(Connection connection) {
        this.connection = connection;
        this.dao = (connection != null) ? new VisitSparePartDAO(connection) : new VisitSparePartDAO();

        setTitle("Elevator Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1120, 660));
        setLocationRelativeTo(null);

        initUI();
        loadDropdowns();
        loadTableData();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CONTENT_BG);
        setContentPane(root);

        root.add(new SidebarPanel(this, "Visit Parts", connection), BorderLayout.WEST);

        JPanel contentArea = new JPanel(new BorderLayout(0, 12));
        contentArea.setBackground(CONTENT_BG);
        contentArea.setBorder(new EmptyBorder(14, 20, 16, 20));
        root.add(contentArea, BorderLayout.CENTER);

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);
        topSection.add(buildHeaderBanner(), BorderLayout.NORTH);
        topSection.add(buildSearchRow(), BorderLayout.SOUTH);
        contentArea.add(topSection, BorderLayout.NORTH);

        JPanel centerSplit = new JPanel(new BorderLayout(16, 0));
        centerSplit.setOpaque(false);
        centerSplit.add(buildTableAndBottomBanner(), BorderLayout.CENTER);
        centerSplit.add(buildRightDetailsCard(), BorderLayout.EAST);
        contentArea.add(centerSplit, BorderLayout.CENTER);
    }

    private JPanel buildHeaderBanner() {
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, TABLE_HEADER_BG, getWidth(), 0, PRIMARY_BLUE);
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

        JPanel titleGroup = new JPanel(new BorderLayout(12, 2));
        titleGroup.setOpaque(false);

        JLabel iconLbl = new JLabel(new VisitPartBannerIcon(30, 30, PRIMARY_BLUE, TABLE_HEADER_BG));

        JLabel titleLbl = new JLabel("Visit Spare Parts");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(SIDEBAR_BG);

        JLabel subLbl = new JLabel("Record spare parts consumed in maintenance visits and synchronize stock");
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

    private JPanel buildSearchRow() {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);

        JPanel searchBox = new JPanel(new BorderLayout(8, 0));
        searchBox.setBackground(Color.WHITE);
        searchBox.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(5, 12, 5, 12)
        ));

        JLabel searchIcon = new JLabel(new SearchGlassIcon(16, 16, PRIMARY_BLUE));
        txtSearch = new JTextField();
        txtSearch.putClientProperty("JTextField.placeholderText", "Search by maintenance ID, part ID, or part name...");
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setForeground(SIDEBAR_BG);
        txtSearch.setBorder(BorderFactory.createEmptyBorder());
        txtSearch.addActionListener(e -> handleSearch());

        searchBox.add(searchIcon, BorderLayout.WEST);
        searchBox.add(txtSearch, BorderLayout.CENTER);

        JButton btnSearch = new JButton("Search", new SearchGlassIcon(15, 15, Color.WHITE));
        btnSearch.setIconTextGap(8);
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSearch.setBackground(PRIMARY_BLUE);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFocusPainted(false);
        btnSearch.setPreferredSize(new Dimension(120, 36));
        btnSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSearch.putClientProperty("JButton.buttonType", "roundRect");
        btnSearch.addActionListener(e -> handleSearch());

        row.add(searchBox, BorderLayout.CENTER);
        row.add(btnSearch, BorderLayout.EAST);
        return row;
    }

    private JPanel buildTableAndBottomBanner() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setOpaque(false);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(new LineBorder(BORDER_BLUE, 1, true));

        String[] columns = {"Maintenance ID", "Part ID", "Part Name", "Quantity Used", "Available Stock"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(38);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(SIDEBAR_BG);
        table.setBackground(Color.WHITE);
        table.setShowVerticalLines(false);
        table.setGridColor(CONTENT_BG);
        table.setSelectionBackground(TABLE_HEADER_BG);
        table.setSelectionForeground(SIDEBAR_BG);

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(TABLE_HEADER_BG);
        table.getTableHeader().setForeground(SIDEBAR_BG);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < columns.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        wrapper.add(tableCard, BorderLayout.CENTER);
        wrapper.add(buildBottomBannerCard(), BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel buildBottomBannerCard() {
        JPanel banner = new JPanel(new BorderLayout(22, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, TABLE_HEADER_BG, getWidth(), 0, new Color(138, 179, 228));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setPreferredSize(new Dimension(0, 118));
        banner.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(10, 24, 10, 24)
        ));

        JLabel graphic = new JLabel(new GearWrenchBannerIcon(106, 92, SIDEBAR_BG, PRIMARY_BLUE, SKY_ACCENT, TABLE_HEADER_BG));
        banner.add(graphic, BorderLayout.WEST);

        JPanel textCenter = new JPanel(new GridBagLayout());
        textCenter.setOpaque(false);

        JPanel lines = new JPanel();
        lines.setOpaque(false);
        lines.setLayout(new BoxLayout(lines, BoxLayout.Y_AXIS));

        JPanel line1Row = new JPanel(new BorderLayout(8, 0));
        line1Row.setOpaque(false);
        JLabel infoBadge = new JLabel(new InfoCircleIcon(20, 20, PRIMARY_BLUE, Color.WHITE));
        JLabel lblLine1 = new JLabel("This form manages the Visit_SpareParts association table.");
        lblLine1.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblLine1.setForeground(SIDEBAR_BG);
        line1Row.add(infoBadge, BorderLayout.WEST);
        line1Row.add(lblLine1, BorderLayout.CENTER);

        JLabel lblLine2 = new JLabel("It records spare parts used in each maintenance visit and syncs warehouse stock automatically.");
        lblLine2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblLine2.setForeground(SIDEBAR_BG);
        lblLine2.setBorder(new EmptyBorder(4, 28, 0, 0));

        lines.add(line1Row);
        lines.add(lblLine2);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        textCenter.add(lines, gbc);

        banner.add(textCenter, BorderLayout.CENTER);
        return banner;
    }

    private JPanel buildRightDetailsCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(BORDER_BLUE, 1, true));
        card.setPreferredSize(new Dimension(360, 0));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(SIDEBAR_BG);
        header.setPreferredSize(new Dimension(0, 44));
        header.setBorder(new EmptyBorder(0, 14, 0, 14));

        JPanel titleLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        titleLeft.setOpaque(false);
        JLabel infoIcon = new JLabel(new InfoCircleIcon(18, 18, Color.WHITE, SIDEBAR_BG));
        JLabel lblHeader = new JLabel("Part Usage Details");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblHeader.setForeground(Color.WHITE);
        titleLeft.add(infoIcon);
        titleLeft.add(lblHeader);

        lblModeBadge = new JLabel("RECORD ENTRY") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 36));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblModeBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblModeBadge.setForeground(new Color(230, 240, 255));
        lblModeBadge.setBorder(new EmptyBorder(4, 9, 4, 9));

        JPanel badgeWrapper = new JPanel(new GridBagLayout());
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(lblModeBadge);

        header.add(titleLeft, BorderLayout.WEST);
        header.add(badgeWrapper, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(16, 18, 10, 18));

        cmbMaintenance = new JComboBox<>();
        cmbSparePart = new JComboBox<>();
        spnQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));

        styleComboBox(cmbMaintenance);
        styleComboBox(cmbSparePart);
        styleSpinner(spnQuantity);

        cmbSparePart.addActionListener(e -> updateAvailableStockLabel());

        body.add(createStackedField("Maintenance ID", new FieldClipboardIcon(15, 15, PRIMARY_BLUE), cmbMaintenance));
        body.add(Box.createVerticalStrut(14));
        body.add(createStackedField("Spare Part", new FieldWrenchIcon(15, 15, PRIMARY_BLUE), cmbSparePart));
        body.add(Box.createVerticalStrut(14));
        body.add(createStackedField("Quantity Used", new FieldBoxIcon(15, 15, PRIMARY_BLUE), spnQuantity));

        lblAvailableStock = new JLabel("Available stock: -- units");
        lblAvailableStock.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAvailableStock.setForeground(new Color(95, 115, 145));
        lblAvailableStock.setBorder(new EmptyBorder(5, 2, 0, 0));
        lblAvailableStock.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(lblAvailableStock);

        body.add(Box.createVerticalGlue());

        // صندوق التنبيه الداخلي (Stocks will be auto-synchronized upon saving.)
        JPanel syncNoticeBox = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(238, 244, 252));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(BORDER_BLUE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        syncNoticeBox.setOpaque(false);
        syncNoticeBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        syncNoticeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        syncNoticeBox.setPreferredSize(new Dimension(0, 54));
        syncNoticeBox.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel syncIcon = new JLabel(new SyncToolsMiniIcon(26, 26, PRIMARY_BLUE, SKY_ACCENT, new Color(238, 244, 252)));
        JLabel syncText = new JLabel("Stocks will be auto-synchronized upon saving.");
        syncText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        syncText.setForeground(SIDEBAR_BG);

        syncNoticeBox.add(syncIcon, BorderLayout.WEST);
        syncNoticeBox.add(syncText, BorderLayout.CENTER);

        body.add(syncNoticeBox);
        body.add(Box.createVerticalStrut(6));

        card.add(body, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(new EmptyBorder(6, 18, 16, 18));

        JButton btnAdd = new JButton("Save", new SaveDiskIcon(14, 14, Color.WHITE, PRIMARY_BLUE));
        btnAdd.setIconTextGap(7);
        stylePillButton(btnAdd, PRIMARY_BLUE, Color.WHITE);
        btnAdd.addActionListener(e -> handleAdd());

        JButton btnClear = new JButton("Clear", new RefreshIcon(14, 14, SIDEBAR_BG));
        btnClear.setIconTextGap(7);
        stylePillButton(btnClear, TABLE_HEADER_BG, SIDEBAR_BG);
        btnClear.addActionListener(e -> clearForm());

        JButton btnUpdate = new JButton("Update", new EditPencilIcon(13, 13, Color.WHITE));
        btnUpdate.setIconTextGap(7);
        stylePillButton(btnUpdate, SKY_ACCENT, Color.WHITE);
        btnUpdate.addActionListener(e -> handleUpdate());

        JButton btnDelete = new JButton("Delete", new TrashCanIcon(13, 13, Color.WHITE));
        btnDelete.setIconTextGap(7);
        stylePillButton(btnDelete, DANGER_RED, Color.WHITE);
        btnDelete.addActionListener(e -> handleDelete());

        btnPanel.add(btnAdd);
        btnPanel.add(btnClear);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);

        card.add(btnPanel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createStackedField(String labelText, Icon icon, JComponent input) {
        JPanel group = new JPanel(new BorderLayout(0, 6));
        group.setOpaque(false);
        group.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel lbl = new JLabel(labelText, icon, SwingConstants.LEFT);
        lbl.setIconTextGap(7);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(SIDEBAR_BG);

        input.setPreferredSize(new Dimension(0, 36));
        group.add(lbl, BorderLayout.NORTH);
        group.add(input, BorderLayout.CENTER);
        return group;
    }

    private void styleComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setForeground(SIDEBAR_BG);
        combo.setBackground(Color.WHITE);
        combo.putClientProperty("FlatLaf.style", "arc: 8; borderColor: #CEDDF0");
    }

    private void styleSpinner(JSpinner spinner) {
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        spinner.putClientProperty("FlatLaf.style", "arc: 8; borderColor: #CEDDF0");
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor defEditor) {
            defEditor.getTextField().setHorizontalAlignment(SwingConstants.LEFT);
            defEditor.getTextField().setForeground(SIDEBAR_BG);
            defEditor.getTextField().setBorder(new EmptyBorder(0, 8, 0, 8));
        }
    }

    private void stylePillButton(JButton btn, Color bg, Color fg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(145, 38));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
    }

    private void updateAvailableStockLabel() {
        Object selected = cmbSparePart.getSelectedItem();
        if (selected == null || lblAvailableStock == null) {
            return;
        }
        String text = selected.toString();
        Matcher m = Pattern.compile("(\\d+)\\s*\\)?$").matcher(text.trim());
        if (m.find()) {
            int stock = Integer.parseInt(m.group(1));
            lblAvailableStock.setText("Available stock: " + stock + " units");
            lblAvailableStock.setForeground(stock <= 5 ? DANGER_RED : new Color(75, 98, 130));
        } else {
            lblAvailableStock.setText("Available stock: synced with warehouse");
            lblAvailableStock.setForeground(new Color(75, 98, 130));
        }
    }

    private void loadDropdowns() {
        try {
            cmbMaintenance.removeAllItems();
            for (String item : dao.getMaintenanceOptions()) {
                cmbMaintenance.addItem(item);
            }

            cmbSparePart.removeAllItems();
            for (String item : dao.getSparePartOptions()) {
                cmbSparePart.addItem(item);
            }
            updateAvailableStockLabel();
        } catch (SQLException ex) {
            showError("Failed to load lists:\n" + ex.getMessage());
        }
    }

    private void loadTableData() {
        try {
            populateTable(dao.getAllDetailed());
        } catch (SQLException ex) {
            showError("Error loading data:\n" + ex.getMessage());
        }
    }

    private void handleSearch() {
        try {
            String q = txtSearch.getText().trim();
            if (q.isEmpty()) {
                loadTableData();
            } else {
                populateTable(dao.searchDetailed(q));
            }
        } catch (SQLException ex) {
            showError("Search failed:\n" + ex.getMessage());
        }
    }

    private void populateTable(List<Object[]> rows) {
        tableModel.setRowCount(0);
        for (Object[] row : rows) {
            tableModel.addRow(row);
        }
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        int mId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        int pId = Integer.parseInt(tableModel.getValueAt(row, 1).toString());
        int qty = Integer.parseInt(tableModel.getValueAt(row, 3).toString());
        int stock = Integer.parseInt(tableModel.getValueAt(row, 4).toString());

        selectComboById(cmbMaintenance, mId);
        selectComboById(cmbSparePart, pId);
        spnQuantity.setValue(qty);

        lblAvailableStock.setText("Available stock: " + stock + " units");
        lblModeBadge.setText("EDIT ENTRY");

        cmbMaintenance.setEnabled(false);
        cmbSparePart.setEnabled(false);
    }

    private void selectComboById(JComboBox<String> combo, int id) {
        String prefix = id + " - ";
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).startsWith(prefix)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private int extractSelectedId(JComboBox<String> combo, String fieldName) {
        Object sel = combo.getSelectedItem();
        if (sel == null) {
            throw new IllegalArgumentException("Please select a valid " + fieldName + ".");
        }
        return Integer.parseInt(sel.toString().split(" - ")[0].trim());
    }

    private void handleAdd() {
        try {
            int maintenanceId = extractSelectedId(cmbMaintenance, "Maintenance Visit");
            int partId = extractSelectedId(cmbSparePart, "Spare Part");
            int qty = (Integer) spnQuantity.getValue();

            if (qty <= 0) {
                showError("Quantity used must be greater than 0.");
                return;
            }

            dao.insert(new VisitSparePart(maintenanceId, partId, qty));
            JOptionPane.showMessageDialog(this,
                    "Spare part recorded and stock updated successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadDropdowns();
            loadTableData();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            handleSqlException(ex);
        }
    }

    private void handleUpdate() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Please select a row from the table first to update quantity.");
            return;
        }
        try {
            int maintenanceId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
            int partId = Integer.parseInt(tableModel.getValueAt(row, 1).toString());
            int newQty = (Integer) spnQuantity.getValue();

            dao.updateQuantity(maintenanceId, partId, newQty);
            JOptionPane.showMessageDialog(this,
                    "Quantity updated and stock synchronized successfully.",
                    "Updated", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadDropdowns();
            loadTableData();
        } catch (SQLException ex) {
            handleSqlException(ex);
        }
    }

    private void handleDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Please select a row from the table first to delete.");
            return;
        }
        int maintenanceId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        int partId = Integer.parseInt(tableModel.getValueAt(row, 1).toString());
        String partName = tableModel.getValueAt(row, 2).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove '" + partName + "' from Maintenance #" + maintenanceId + "?\n(Available stock will be restored automatically)",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                dao.delete(maintenanceId, partId);
                JOptionPane.showMessageDialog(this,
                        "Record deleted and stock restored.",
                        "Deleted", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadDropdowns();
                loadTableData();
            } catch (SQLException ex) {
                handleSqlException(ex);
            }
        }
    }

    private void clearForm() {
        table.clearSelection();
        cmbMaintenance.setEnabled(true);
        cmbSparePart.setEnabled(true);
        lblModeBadge.setText("RECORD ENTRY");
        if (cmbMaintenance.getItemCount() > 0) cmbMaintenance.setSelectedIndex(0);
        if (cmbSparePart.getItemCount() > 0) cmbSparePart.setSelectedIndex(0);
        spnQuantity.setValue(1);
        updateAvailableStockLabel();
    }

    private void handleSqlException(SQLException ex) {
        String state = ex.getSQLState();
        String msg = ex.getMessage();

        if ("23505".equals(state)) {
            showError("This spare part is already recorded for this maintenance visit.\nSelect the row and click 'Update' instead.");
        } else if ("23503".equals(state)) {
            showError("Referenced Maintenance Visit or Spare Part does not exist.");
        } else if ("23514".equals(state)) {
            showError("Validation error: Quantity must be greater than 0.");
        } else if (msg != null && msg.contains("Insufficient stock quantity")) {
            showError("Insufficient stock! Requested quantity exceeds available stock.");
        } else {
            showError("Database Error (" + state + "):\n" + msg);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }


    private static class VisitPartBannerIcon implements Icon {
        private final int w, h;
        private final Color fg, cut;

        VisitPartBannerIcon(int w, int h, Color fg, Color cut) {
            this.w = w; this.h = h; this.fg = fg; this.cut = cut;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double cx = x + w * 0.43;
            double cy = y + h * 0.48;

            g2.setColor(fg);
            for (int i = 0; i < 6; i++) {
                AffineTransform old = g2.getTransform();
                g2.translate(cx, cy);
                g2.rotate(Math.toRadians(i * 60));
                g2.fillRoundRect(-2, -11, 4, 5, 2, 2);
                g2.setTransform(old);
            }
            g2.fill(new Ellipse2D.Double(cx - 8, cy - 8, 16, 16));
            g2.setColor(cut);
            g2.fill(new Ellipse2D.Double(cx - 3.3, cy - 3.3, 6.6, 6.6));

            g2.setColor(fg);
            g2.fillRoundRect(x + w - 8, y + h - 12, 3, 10, 1, 1);
            g2.fillRoundRect(x + w - 11, y + h - 9, 9, 3, 1, 1);

            g2.dispose();
        }
    }

    private static class FieldClipboardIcon implements Icon {
        private final int w, h;
        private final Color color;

        FieldClipboardIcon(int w, int h, Color color) {
            this.w = w; this.h = h; this.color = color;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(x + 2, y + 3, w - 4, h - 4, 3, 3);
            g2.fillRoundRect(x + 5, y + 1, w - 10, 3, 2, 2);
            g2.drawLine(x + 5, y + 7, x + w - 5, y + 7);
            g2.drawLine(x + 5, y + 10, x + w - 7, y + 10);
            g2.dispose();
        }
    }

    private static class FieldWrenchIcon implements Icon {
        private final int w, h;
        private final Color color;

        FieldWrenchIcon(int w, int h, Color color) {
            this.w = w; this.h = h; this.color = color;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.translate(x + w / 2.0, y + h / 2.0);
            g2.rotate(Math.toRadians(-45));
          g2.fill(new RoundRectangle2D.Double(-6, -1.5, 10, 3, 2, 2));
            Area head = new Area(new Ellipse2D.Double(1, -3.5, 6, 7));
            head.subtract(new Area(new RoundRectangle2D.Double(4.2, -1.5, 4, 3, 1, 1)));
            g2.fill(head);
            g2.dispose();
        }
    }

    private static class FieldBoxIcon implements Icon {
        private final int w, h;
        private final Color color;

        FieldBoxIcon(int w, int h, Color color) {
            this.w = w; this.h = h; this.color = color;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(x + 2, y + 2, w - 4, h - 4, 3, 3);
            g2.drawLine(x + 2, y + 6, x + w - 2, y + 6);
            g2.fillRect(x + 6, y + 8, 3, 2);
            g2.dispose();
        }
    }

    private static class SyncToolsMiniIcon implements Icon {
        private final int w, h;
        private final Color darkBlue, lightBlue, cut;

        SyncToolsMiniIcon(int w, int h, Color darkBlue, Color lightBlue, Color cut) {
            this.w = w; this.h = h; this.darkBlue = darkBlue; this.lightBlue = lightBlue; this.cut = cut;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(darkBlue);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x + 2, y + 4, 13, 16, 3, 3);

            double cx = x + 17;
            double cy = y + 17;
            g2.setColor(lightBlue);
            for (int i = 0; i < 6; i++) {
                AffineTransform old = g2.getTransform();
                g2.translate(cx, cy);
                g2.rotate(Math.toRadians(i * 60));
            g2.fill(new RoundRectangle2D.Double(-1.2, -7.5, 2.4, 3.5, 1, 1));
                g2.setTransform(old);
            }
            g2.fill(new Ellipse2D.Double(cx - 5.5, cy - 5.5, 11, 11));
            g2.setColor(cut);
            g2.fill(new Ellipse2D.Double(cx - 2.2, cy - 2.2, 4.4, 4.4));
            g2.dispose();
        }
    }

    private static class GearWrenchBannerIcon implements Icon {
        private final int w, h;
        private final Color darkBlue, midBlue, lightBlue, bgCut;

        GearWrenchBannerIcon(int w, int h, Color darkBlue, Color midBlue, Color lightBlue, Color bgCut) {
            this.w = w; this.h = h; this.darkBlue = darkBlue; this.midBlue = midBlue; this.lightBlue = lightBlue; this.bgCut = bgCut;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double cx = x + w * 0.44;
            double cy = y + h * 0.47;

            g2.setColor(new Color(36, 99, 175, 45));
            g2.fill(new RoundRectangle2D.Double(cx - 40, cy + 31, 82, 9, 9, 9));

            GradientPaint gearGrad = new GradientPaint(
                    (float) (cx - 34), (float) (cy - 34), darkBlue,
                    (float) (cx + 34), (float) (cy + 34), lightBlue
            );
            g2.setPaint(gearGrad);

            for (int i = 0; i < 8; i++) {
                AffineTransform old = g2.getTransform();
                g2.translate(cx, cy);
                g2.rotate(Math.toRadians(i * 45));
                g2.fillRoundRect(-6, -36, 12, 13, 3, 3);
                g2.setTransform(old);
            }

            Area wheel = new Area(new Ellipse2D.Double(cx - 27, cy - 27, 54, 54));
            wheel.subtract(new Area(new Ellipse2D.Double(cx - 17, cy - 17, 34, 34)));
            g2.fill(wheel);

            g2.setStroke(new BasicStroke(3.0f));
            for (int i = 0; i < 4; i++) {
                AffineTransform old = g2.getTransform();
                g2.translate(cx, cy);
                g2.rotate(Math.toRadians(i * 45));
                g2.drawLine(-18, 0, 18, 0);
                g2.setTransform(old);
            }
            g2.fill(new Ellipse2D.Double(cx - 9, cy - 9, 18, 18));
            g2.setColor(bgCut);
            g2.fill(new Ellipse2D.Double(cx - 3.5, cy - 3.5, 7, 7));

            AffineTransform old = g2.getTransform();
            g2.translate(cx + 21, cy + 17);
            g2.rotate(Math.toRadians(-135));

            g2.setColor(bgCut);
            g2.fill(new RoundRectangle2D.Double(-25, -6, 38, 12, 6, 6));
            g2.fill(new Ellipse2D.Double(-30, -8, 16, 16));
            g2.fill(new Ellipse2D.Double(8, -10, 20, 20));

            g2.setPaint(new GradientPaint(-27, 0, midBlue, 23, 0, lightBlue));
            g2.fill(new RoundRectangle2D.Double(-23, -4, 34, 8, 4, 4));
            g2.fill(new Ellipse2D.Double(-28, -6, 12, 12));

            Area wrenchHead = new Area(new Ellipse2D.Double(10, -8, 16, 16));
            wrenchHead.subtract(new Area(new RoundRectangle2D.Double(18, -3.5, 10, 7, 2, 2)));
            g2.fill(wrenchHead);

            g2.setColor(bgCut);
            g2.fill(new Ellipse2D.Double(-24, -2, 4, 4));

            g2.setTransform(old);
            g2.dispose();
        }
    }

    private static class InfoCircleIcon implements Icon {
        private final int w, h;
        private final Color fg, bg;

        InfoCircleIcon(int w, int h, Color fg, Color bg) {
            this.w = w; this.h = h; this.fg = fg; this.bg = bg;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fg);
            g2.fillOval(x + 1, y + 1, w - 2, h - 2);
            g2.setColor(bg);
            g2.fillRect(x + w / 2 - 1, y + 8, 2, 6);
            g2.fillRect(x + w / 2 - 1, y + 4, 2, 2);
            g2.dispose();
        }
    }

    private static class SearchGlassIcon implements Icon {
        private final int w, h;
        private final Color color;

        SearchGlassIcon(int w, int h, Color color) {
            this.w = w; this.h = h; this.color = color;
        }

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

    private static class SaveDiskIcon implements Icon {
        private final int w, h;
        private final Color fg, cut;

        SaveDiskIcon(int w, int h, Color fg, Color cut) {
            this.w = w; this.h = h; this.fg = fg; this.cut = cut;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fg);
            g2.fillRoundRect(x + 1, y + 1, w - 2, h - 2, 3, 3);
            g2.setColor(cut);
            g2.fillRect(x + 4, y + 2, w - 8, 4);
            g2.fillRect(x + 3, y + 8, w - 6, 4);
            g2.dispose();
        }
    }

    private static class RefreshIcon implements Icon {
        private final int w, h;
        private final Color color;

        RefreshIcon(int w, int h, Color color) {
            this.w = w; this.h = h; this.color = color;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(x + 2, y + 2, w - 4, h - 4, 40, 280);
            g2.drawLine(x + w - 3, y + 2, x + w - 3, y + 6);
            g2.drawLine(x + w - 7, y + 6, x + w - 3, y + 6);
            g2.dispose();
        }
    }

    private static class EditPencilIcon implements Icon {
        private final int w, h;
        private final Color color;

        EditPencilIcon(int w, int h, Color color) {
            this.w = w; this.h = h; this.color = color;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.translate(x + w / 2.0, y + h / 2.0);
            g2.rotate(Math.toRadians(45));
            g2.fillRect(-2, -6, 4, 9);
            Polygon tip = new Polygon(new int[]{-2, 2, 0}, new int[]{3, 3, 7}, 3);
            g2.fill(tip);
            g2.dispose();
        }
    }

    private static class TrashCanIcon implements Icon {
        private final int w, h;
        private final Color color;

        TrashCanIcon(int w, int h, Color color) {
            this.w = w; this.h = h; this.color = color;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillRect(x + 2, y + 3, w - 4, 2);
            g2.fillRect(x + 5, y + 1, w - 10, 2);
            g2.fillRoundRect(x + 3, y + 6, w - 6, h - 7, 2, 2);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new VisitSparePartForm().setVisible(true));
    }
}