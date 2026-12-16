package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.dao.ElevatorDAO;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.Elevator;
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

public class ElevatorForm extends JFrame {

    private final Connection connection;
    private final ElevatorDAO elevatorDAO = new ElevatorDAO();
    private List<Elevator> allElevators = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JLabel countLabel;

    private static final Color SIDEBAR_BG = new Color(18, 63, 119);
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);
    private static final Color CONTENT_BG = new Color(240, 245, 252);
    private static final Color TABLE_HEADER_BG = new Color(226, 236, 249);
    private static final Color BORDER_BLUE = new Color(206, 221, 240);
    private static final Color DANGER_RED = new Color(220, 53, 69);

    public ElevatorForm() {
        this(getSafeConnection());
    }

    public ElevatorForm(Connection connection) {
        this.connection = connection;

        setTitle("Elevator Management System");
        setSize(1150, 700);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(new SidebarPanel(this, "Elevators", this.connection), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        loadElevators();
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

        JPanel topSection = new JPanel(new BorderLayout(0, 14));
        topSection.setOpaque(false);

        topSection.add(createHeaderBanner(), BorderLayout.NORTH);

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
        searchField.putClientProperty("JTextField.placeholderText", "Search by Model, Serial Number, or ID...");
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

        JButton addButton = new JButton("Add Elevator  +");
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addButton.setBackground(PRIMARY_BLUE);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setPreferredSize(new Dimension(160, 40));
        addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButton.putClientProperty("JButton.buttonType", "roundRect");
        addButton.addActionListener(e -> openElevatorDialog(null));

        toolbar.add(searchBox, BorderLayout.CENTER);
        toolbar.add(addButton, BorderLayout.EAST);

        topSection.add(toolbar, BorderLayout.SOUTH);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(new LineBorder(BORDER_BLUE, 1, true));

        String[] columns = {"Elevator ID", "Model", "Type", "Capacity (KG)", "Building ID", "Status", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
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
        for (int i = 0; i < 5; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.getColumnModel().getColumn(1).setMinWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(95);
        table.getColumnModel().getColumn(5).setPreferredWidth(155);

        table.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new ActionCellRenderer());
        table.getColumnModel().getColumn(6).setCellEditor(new ActionCellEditor());
        table.getColumnModel().getColumn(6).setMaxWidth(115);
        table.getColumnModel().getColumn(6).setMinWidth(115);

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

        JLabel iconLbl = new JLabel(new ElevatorShaftIcon(34, 34, PRIMARY_BLUE));

        JLabel titleLbl = new JLabel("Elevators Management");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(SIDEBAR_BG);

        JLabel subLbl = new JLabel("Monitor and manage elevator units across buildings");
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

    private void loadElevators() {
        try {
            allElevators = elevatorDAO.getAllElevators();
            filterTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading elevators:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            filterTable();
        }
    }

    private void filterTable() {
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<Elevator> filtered = new ArrayList<>();
        for (Elevator e : allElevators) {
            boolean matchesModel = e.getModel() != null && e.getModel().toLowerCase(Locale.ROOT).contains(query);
            boolean matchesSerial = e.getSerialNumber() != null && e.getSerialNumber().toLowerCase(Locale.ROOT).contains(query);
            boolean matchesId = String.valueOf(e.getElevatorId()).contains(query);
            if (query.isEmpty() || matchesModel || matchesSerial || matchesId) {
                filtered.add(e);
            }
        }
        renderTable(filtered);
    }

    private void renderTable(List<Elevator> list) {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        tableModel.setRowCount(0);
        for (Elevator e : list) {
            tableModel.addRow(new Object[]{
                e.getElevatorId(),
                e.getModel(),
                e.getType(),
                e.getCapacityKg(),
                e.getBuildingId(),
                e.getStatus(),
                ""
            });
        }
        countLabel.setText("Showing " + list.size() + " entries");
    }

    private void openElevatorDialog(Elevator existing) {
        boolean isEdit = (existing != null);
        JDialog dialog = new JDialog(this, isEdit ? "Edit Elevator" : "Add Elevator", true);
        dialog.setSize(440, 520);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridLayout(10, 2, 10, 10));
        formPanel.setBackground(CONTENT_BG);
        formPanel.setBorder(new EmptyBorder(18, 20, 12, 20));

        JTextField txtId = new JTextField();
        JTextField txtModel = new JTextField();
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"Traction", "Hydraulic", "Freight"});
        JTextField txtCapacity = new JTextField();
        JTextField txtSpeed = new JTextField();
        JTextField txtYear = new JTextField();
        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Operational", "Under Maintenance", "Out of Service"});
        JTextField txtSerial = new JTextField();
        JTextField txtProjectId = new JTextField();
        JTextField txtBuildingId = new JTextField();

        if (isEdit) {
            txtId.setText(String.valueOf(existing.getElevatorId()));
            txtId.setEditable(false);
            txtModel.setText(existing.getModel());
            cmbType.setSelectedItem(existing.getType());
            txtCapacity.setText(String.valueOf(existing.getCapacityKg()));
            txtSpeed.setText(existing.getSpeed() != null ? existing.getSpeed().toPlainString() : "");
            txtYear.setText(existing.getInstallationYear() != null ? String.valueOf(existing.getInstallationYear()) : "");
            cmbStatus.setSelectedItem(existing.getStatus());
            txtSerial.setText(existing.getSerialNumber());
            txtProjectId.setText(existing.getProjectId() != null ? String.valueOf(existing.getProjectId()) : "");
            txtBuildingId.setText(String.valueOf(existing.getBuildingId()));
        } else {
            try {
                txtId.setText(String.valueOf(elevatorDAO.getNextElevatorId()));
                txtId.setEditable(false);
            } catch (SQLException ex) {
                txtId.setText("");
                txtId.setEditable(true);
            }
        }

        formPanel.add(new JLabel("Elevator ID:"));
        formPanel.add(txtId);
        formPanel.add(new JLabel("Model:"));
        formPanel.add(txtModel);
        formPanel.add(new JLabel("Type:"));
        formPanel.add(cmbType);
        formPanel.add(new JLabel("Capacity (KG):"));
        formPanel.add(txtCapacity);
        formPanel.add(new JLabel("Speed (m/s):"));
        formPanel.add(txtSpeed);
        formPanel.add(new JLabel("Installation Year:"));
        formPanel.add(txtYear);
        formPanel.add(new JLabel("Status:"));
        formPanel.add(cmbStatus);
        formPanel.add(new JLabel("Serial Number:"));
        formPanel.add(txtSerial);
        formPanel.add(new JLabel("Project ID (Optional):"));
        formPanel.add(txtProjectId);
        formPanel.add(new JLabel("Building ID:"));
        formPanel.add(txtBuildingId);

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
                int id = Integer.parseInt(txtId.getText().trim());
                String model = txtModel.getText().trim();
                String type = (String) cmbType.getSelectedItem();
                int capacity = Integer.parseInt(txtCapacity.getText().trim());
                BigDecimal speed = new BigDecimal(txtSpeed.getText().trim());

                String yearStr = txtYear.getText().trim();
                Integer year = yearStr.isEmpty() ? null : Integer.parseInt(yearStr);

                String status = (String) cmbStatus.getSelectedItem();
                String serial = txtSerial.getText().trim();

                String projStr = txtProjectId.getText().trim();
                Integer projectId = projStr.isEmpty() ? null : Integer.parseInt(projStr);

                int buildingId = Integer.parseInt(txtBuildingId.getText().trim());

                if (id <= 0 || capacity <= 0 || speed.compareTo(BigDecimal.ZERO) <= 0 || buildingId <= 0) {
                    JOptionPane.showMessageDialog(dialog, "IDs, Capacity, and Speed must be positive values.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (model.isEmpty() || serial.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Model and Serial Number are required.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Elevator elevator = new Elevator(id, model, type, capacity, speed, year, status, serial, projectId, buildingId);
                boolean ok = isEdit ? elevatorDAO.updateElevator(elevator) : elevatorDAO.addElevator(elevator);

                if (ok) {
                    JOptionPane.showMessageDialog(
                            dialog,
                            isEdit ? "Elevator updated successfully." : "Elevator added successfully.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    dialog.dispose();
                    loadElevators();
                } else {
                    JOptionPane.showMessageDialog(
                            dialog,
                            isEdit ? "No elevator found with ID " + id : "Elevator was not added.",
                            "Operation Failed",
                            JOptionPane.WARNING_MESSAGE
                    );
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numeric values for IDs, capacity, speed, and year.",
                        "Input Error", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                String state = ex.getSQLState();
                String msg = switch (state != null ? state : "") {
                    case "23505" -> "Elevator ID or Serial Number already exists.";
                    case "23503" -> "Invalid Building ID or Project ID (record does not exist).";
                    case "23514", "P0001" -> "Database constraint or client-match rule violated:\n" + ex.getMessage();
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

    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String status = value != null ? value.toString() : "";
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));

            if ("Operational".equalsIgnoreCase(status)) {
                lbl.setForeground(new Color(21, 128, 61));
            } else if ("Under Maintenance".equalsIgnoreCase(status)) {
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
                int id = (int) tableModel.getValueAt(currentRow, 0);
                try {
                    Elevator el = elevatorDAO.getElevatorById(id);
                    if (el != null) {
                        openElevatorDialog(el);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(ElevatorForm.this, ex.getMessage());
                }
            });

            delBtn.addActionListener(e -> {
                fireEditingStopped();
                int id = (int) tableModel.getValueAt(currentRow, 0);
                int confirm = JOptionPane.showConfirmDialog(ElevatorForm.this,
                        "Are you sure you want to delete Elevator ID " + id + "?",
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        if (elevatorDAO.deleteElevator(id)) {
                            JOptionPane.showMessageDialog(
                                    ElevatorForm.this,
                                    "Elevator deleted successfully.",
                                    "Deleted",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                            loadElevators();
                        }
                    } catch (SQLException ex) {
                        String msg = "23503".equals(ex.getSQLState())
                                ? "Cannot delete this elevator because it has recorded maintenance visits."
                                : "Cannot delete:\n" + ex.getMessage();
                        JOptionPane.showMessageDialog(ElevatorForm.this, msg,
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

    private static class ElevatorShaftIcon implements Icon {
        private final int w, h;
        private final Color color;

        ElevatorShaftIcon(int w, int h, Color color) {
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
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int boxX = x + 4;
            int boxY = y + 3;
            int boxW = w - 8;
            int boxH = h - 6;
            g2.drawRoundRect(boxX, boxY, boxW, boxH, 5, 5);

            int midX = x + w / 2;
            g2.drawLine(midX, boxY + 2, midX, boxY + boxH - 2);

            int leftCenter = boxX + boxW / 4;
            int rightCenter = boxX + (3 * boxW) / 4;
            int midY = y + h / 2;

            g2.drawLine(leftCenter, midY - 3, leftCenter - 3, midY + 1);
            g2.drawLine(leftCenter, midY - 3, leftCenter + 3, midY + 1);

            g2.drawLine(rightCenter, midY + 3, rightCenter - 3, midY - 1);
            g2.drawLine(rightCenter, midY + 3, rightCenter + 3, midY - 1);

            g2.dispose();
        }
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
        SwingUtilities.invokeLater(() -> new ElevatorForm().setVisible(true));
    }
}