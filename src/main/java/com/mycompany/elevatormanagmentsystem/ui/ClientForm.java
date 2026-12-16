package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.dao.ClientDAO;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.Client;
import com.mycompany.elevatormanagmentsystem.ui.components.SidebarPanel;

import java.awt.*;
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

public class ClientForm extends JFrame {

    private final Connection connection;
    private final ClientDAO clientDAO = new ClientDAO();
    private List<Client> allClients = new ArrayList<>();

    private static final Color SIDEBAR_BG = new Color(18, 63, 119);
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);
    private static final Color CONTENT_BG = new Color(240, 245, 252);
    private static final Color TABLE_HEADER_BG = new Color(226, 236, 249);
    private static final Color BORDER_BLUE = new Color(206, 221, 240);
    private static final Color DANGER_RED = new Color(220, 53, 69);

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JButton btnSearch;

    private JLabel formTitleLabel;
    private JTextField txtClientId;
    private JTextField txtFirstName;
    private JTextField txtMiddleName;
    private JTextField txtLastName;
    private JTextField txtPhone;
    private JTextField txtEmail;
    private JComboBox<String> cmbCity;
    private JTextField txtStreet;

    private JButton btnSave;
    private JButton btnClear;
    private JButton btnCancel;
    private JButton btnDelete;

    private boolean isEditMode = false;

    public ClientForm() {
        this(getSafeConnection());
    }

    public ClientForm(Connection connection) {
        this.connection = connection;

        setTitle("Elevator Management System");
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 660));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(new SidebarPanel(this, "Clients", this.connection), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        loadClients();
        clearFields();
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
        main.setBorder(new EmptyBorder(14, 20, 16, 20));

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);

        topSection.add(createHeaderBanner(), BorderLayout.NORTH);
        topSection.add(createSearchRow(), BorderLayout.SOUTH);

        JPanel centerSection = new JPanel(new BorderLayout(0, 12));
        centerSection.setOpaque(false);

        centerSection.add(createTableCard(), BorderLayout.CENTER);
        centerSection.add(createBottomFormCard(), BorderLayout.SOUTH);

        main.add(topSection, BorderLayout.NORTH);
        main.add(centerSection, BorderLayout.CENTER);

        return main;
    }

    // Header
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

        JPanel titleGroup = new JPanel(new BorderLayout(12, 2));
        titleGroup.setOpaque(false);

        JLabel iconLbl = new JLabel(new UsersGroupIcon(30, 24, PRIMARY_BLUE));

        JLabel titleLbl = new JLabel("Clients Management");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(SIDEBAR_BG);

        JLabel subLbl = new JLabel("Manage your clients efficiently");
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

    private JPanel createSearchRow() {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);

        JPanel searchBox = new JPanel(new BorderLayout(8, 0));
        searchBox.setBackground(Color.WHITE);
        searchBox.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(5, 12, 5, 12)
        ));

        JLabel searchIcon = new JLabel(new SearchGlassIcon(16, 16, PRIMARY_BLUE));

        searchField = new JTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search by client name, ID, city, or phone...");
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

        btnSearch = new JButton("Search", new SearchGlassIcon(15, 15, Color.WHITE));
        btnSearch.setIconTextGap(8);
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSearch.setBackground(PRIMARY_BLUE);
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFocusPainted(false);
        btnSearch.setPreferredSize(new Dimension(115, 36));
        btnSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSearch.putClientProperty("JButton.buttonType", "roundRect");
        btnSearch.addActionListener(e -> filterTable());

        row.add(searchBox, BorderLayout.CENTER);
        row.add(btnSearch, BorderLayout.EAST);

        return row;
    }

    private JPanel createTableCard() {
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(new LineBorder(BORDER_BLUE, 1, true));
        tableCard.setPreferredSize(new Dimension(0, 210));

        String[] columns = {
            "Client ID", "First Name", "Middle Name", "Last Name",
            "Phone", "Email", "City", "Street"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.setGridColor(CONTENT_BG);
        table.setSelectionBackground(TABLE_HEADER_BG);
        table.setSelectionForeground(SIDEBAR_BG);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(SIDEBAR_BG);
        header.setPreferredSize(new Dimension(0, 36));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                c.setForeground(SIDEBAR_BG);
                return c;
            }
        };
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 0; i < columns.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int viewRow = table.getSelectedRow();
                int modelRow = table.convertRowIndexToModel(viewRow);
                populateFieldsFromSelectedRow(modelRow);
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        tableCard.add(scrollPane, BorderLayout.CENTER);
        return tableCard;
    }

    private JPanel createBottomFormCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(12, 18, 14, 18)
        ));

        formTitleLabel = new JLabel(
                "Add / Edit Client",
                new PlusCircleIcon(16, 16, PRIMARY_BLUE),
                SwingConstants.LEFT
        );
        formTitleLabel.setIconTextGap(8);
        formTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        formTitleLabel.setForeground(SIDEBAR_BG);

        JPanel bodyPanel = new JPanel(new BorderLayout(18, 0));
        bodyPanel.setOpaque(false);

        JPanel avatarPanel = new JPanel(new GridBagLayout());
        avatarPanel.setOpaque(false);
        avatarPanel.setPreferredSize(new Dimension(95, 0));

        JLabel avatarLbl = new JLabel(new UserAvatarIcon(68, 68, PRIMARY_BLUE, TABLE_HEADER_BG));
        avatarPanel.add(avatarLbl);

        JPanel fieldsGrid = new JPanel(new GridLayout(4, 2, 16, 8));
        fieldsGrid.setOpaque(false);

        txtClientId = createStyledField("101");
        txtFirstName = createStyledField("First name");
        txtMiddleName = createStyledField("Middle name (optional)");
        txtLastName = createStyledField("Last name");
        txtPhone = createStyledField("0599000000");
        txtEmail = createStyledField("client@example.com (optional)");

        cmbCity = new JComboBox<>(new String[]{
            "Nablus", "Ramallah", "Hebron", "Jenin",
            "Bethlehem", "Tulkarm", "Qalqilya", "Jericho", "Salfit", "Tubas"
        });
        cmbCity.setEditable(true);
        cmbCity.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbCity.setPreferredSize(new Dimension(0, 28));

        txtStreet = createStyledField("Street name");

        fieldsGrid.add(createLabeledField("Client ID:", txtClientId));
        fieldsGrid.add(createLabeledField("Phone:", txtPhone));
        fieldsGrid.add(createLabeledField("First Name:", txtFirstName));
        fieldsGrid.add(createLabeledField("Email:", txtEmail));
        fieldsGrid.add(createLabeledField("Middle Name:", txtMiddleName));
        fieldsGrid.add(createLabeledField("City:", cmbCity));
        fieldsGrid.add(createLabeledField("Last Name:", txtLastName));
        fieldsGrid.add(createLabeledField("Street:", txtStreet));

        bodyPanel.add(avatarPanel, BorderLayout.WEST);
        bodyPanel.add(fieldsGrid, BorderLayout.CENTER);

        JPanel buttonsBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        buttonsBar.setOpaque(false);

        btnSave = new JButton("Save", new SaveDiskIcon(14, 14, Color.WHITE));
        btnSave.setIconTextGap(7);
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSave.setBackground(PRIMARY_BLUE);
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.setPreferredSize(new Dimension(110, 34));
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.putClientProperty("JButton.buttonType", "roundRect");
        btnSave.addActionListener(e -> saveClientAction());

        btnClear = new JButton("Clear", new RefreshArrowIcon(14, 14, SIDEBAR_BG));
        btnClear.setIconTextGap(7);
        btnClear.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnClear.setBackground(TABLE_HEADER_BG);
        btnClear.setForeground(SIDEBAR_BG);
        btnClear.setFocusPainted(false);
        btnClear.setPreferredSize(new Dimension(110, 34));
        btnClear.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClear.putClientProperty("JButton.buttonType", "roundRect");
        btnClear.addActionListener(e -> clearFields());

        btnCancel = new JButton("Cancel", new CancelCrossIcon(12, 12, SIDEBAR_BG));
        btnCancel.setIconTextGap(7);
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCancel.setBackground(CONTENT_BG);
        btnCancel.setForeground(SIDEBAR_BG);
        btnCancel.setFocusPainted(false);
        btnCancel.setPreferredSize(new Dimension(110, 34));
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancel.putClientProperty("JButton.buttonType", "roundRect");
        btnCancel.addActionListener(e -> clearFields());

        btnDelete = new JButton("Delete", new TrashBinIcon(13, 13, Color.WHITE));
        btnDelete.setIconTextGap(7);
        btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnDelete.setBackground(DANGER_RED);
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFocusPainted(false);
        btnDelete.setPreferredSize(new Dimension(105, 34));
        btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDelete.putClientProperty("JButton.buttonType", "roundRect");
        btnDelete.setVisible(false);
        btnDelete.addActionListener(e -> deleteClientAction());

        buttonsBar.add(btnSave);
        buttonsBar.add(btnClear);
        buttonsBar.add(btnCancel);
        buttonsBar.add(btnDelete);

        card.add(formTitleLabel, BorderLayout.NORTH);
        card.add(bodyPanel, BorderLayout.CENTER);
        card.add(buttonsBar, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createLabeledField(String labelText, JComponent input) {
        JPanel box = new JPanel(new BorderLayout(0, 2));
        box.setOpaque(false);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(SIDEBAR_BG);

        box.add(lbl, BorderLayout.NORTH);
        box.add(input, BorderLayout.CENTER);

        return box;
    }

    private JTextField createStyledField(String placeholder) {
        JTextField tf = new JTextField();
        tf.putClientProperty("JTextField.placeholderText", placeholder);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tf.setForeground(SIDEBAR_BG);
        tf.setPreferredSize(new Dimension(0, 28));
        tf.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(2, 8, 2, 8)
        ));
        return tf;
    }

    private void populateFieldsFromSelectedRow(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }

        isEditMode = true;
        String idVal = safeString(tableModel.getValueAt(row, 0));

        formTitleLabel.setText("Add / Edit Client #" + idVal);
        btnSave.setText("Update");
        btnDelete.setVisible(true);

        txtClientId.setText(idVal);
        txtClientId.setEditable(false);

        txtFirstName.setText(safeString(tableModel.getValueAt(row, 1)));
        txtMiddleName.setText(safeString(tableModel.getValueAt(row, 2)));
        txtLastName.setText(safeString(tableModel.getValueAt(row, 3)));
        txtPhone.setText(safeString(tableModel.getValueAt(row, 4)));
        txtEmail.setText(safeString(tableModel.getValueAt(row, 5)));

        String cityVal = safeString(tableModel.getValueAt(row, 6));
        if (!cityVal.isEmpty()) {
            cmbCity.setSelectedItem(cityVal);
        } else if (cmbCity.getItemCount() > 0) {
            cmbCity.setSelectedIndex(0);
        }

        txtStreet.setText(safeString(tableModel.getValueAt(row, 7)));
    }

    private String safeString(Object val) {
        return val != null ? val.toString() : "";
    }

    private void clearFields() {
        isEditMode = false;

        formTitleLabel.setText("Add / Edit Client");
        btnSave.setText("Save");
        btnDelete.setVisible(false);

        try {
            txtClientId.setText(String.valueOf(clientDAO.getNextClientId()));
            txtClientId.setEditable(false);
        } catch (SQLException ex) {
            txtClientId.setText("");
            txtClientId.setEditable(true);
        }

        txtFirstName.setText("");
        txtMiddleName.setText("");
        txtLastName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");

        if (cmbCity.getItemCount() > 0) {
            cmbCity.setSelectedIndex(0);
        }

        txtStreet.setText("");
        table.clearSelection();
    }

    private Client buildClientFromFields() {
        String idText = txtClientId.getText().trim();
        String first = txtFirstName.getText().trim();
        String middle = txtMiddleName.getText().trim();
        String last = txtLastName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String city = cmbCity.getSelectedItem() != null
                ? cmbCity.getSelectedItem().toString().trim()
                : "";
        String street = txtStreet.getText().trim();

        if (idText.isEmpty()) {
            showValidationError("Client ID is required.");
            return null;
        }

        int id;
        try {
            id = Integer.parseInt(idText);
        } catch (NumberFormatException ex) {
            showValidationError("Please enter a valid numeric Client ID.");
            return null;
        }

        if (id <= 0) {
            showValidationError("Client ID must be greater than 0.");
            return null;
        }

        if (first.isEmpty() || last.isEmpty() || phone.isEmpty() || city.isEmpty() || street.isEmpty()) {
            showValidationError("First Name, Last Name, Phone, City, and Street are required.");
            return null;
        }

        if (first.length() > 50 || last.length() > 50 || middle.length() > 50) {
            showValidationError("Names must not exceed 50 characters.");
            return null;
        }

        if (phone.length() > 20) {
            showValidationError("Phone must not exceed 20 characters.");
            return null;
        }

        if (email.length() > 100) {
            showValidationError("Email must not exceed 100 characters.");
            return null;
        }

        if (city.length() > 50) {
            showValidationError("City must not exceed 50 characters.");
            return null;
        }

        if (street.length() > 100) {
            showValidationError("Street must not exceed 100 characters.");
            return null;
        }

        Client c = new Client();
        c.setClientId(id);
        c.setFirstName(first);
        c.setMiddleName(middle.isEmpty() ? null : middle);
        c.setLastName(last);
        c.setPhone(phone);
        c.setEmail(email.isEmpty() ? null : email);
        c.setCity(city);
        c.setStreet(street);

        return c;
    }

    private void saveClientAction() {
        try {
            Client c = buildClientFromFields();
            if (c == null) {
                return;
            }

            boolean ok = isEditMode
                    ? clientDAO.updateClient(c)
                    : clientDAO.addClient(c);

            if (ok) {
                JOptionPane.showMessageDialog(
                        this,
                        isEditMode ? "Client updated successfully." : "Client added successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
                loadClients();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        isEditMode ? "No client found with ID " + c.getClientId() : "Client was not added.",
                        isEditMode ? "Not Found" : "Add Failed",
                        isEditMode ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (IllegalArgumentException ex) {
            showValidationError(ex.getMessage());
        } catch (SQLException ex) {
            String msg = "23505".equals(ex.getSQLState())
                    ? "Client ID already exists. Please enter a unique Client ID."
                    : "Database error while saving client:\n" + ex.getMessage();

            JOptionPane.showMessageDialog(
                    this,
                    msg,
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void deleteClientAction() {
        String idText = txtClientId.getText().trim();

        if (idText.isEmpty()) {
            showValidationError("Please select a client or enter a Client ID to delete.");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idText);
        } catch (NumberFormatException ex) {
            showValidationError("Please enter a valid numeric Client ID.");
            return;
        }

        if (id <= 0) {
            showValidationError("Client ID must be greater than 0.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete Client ID " + id + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (clientDAO.deleteClient(id)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Client deleted successfully.",
                        "Deleted",
                        JOptionPane.INFORMATION_MESSAGE
                );
                loadClients();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "No client found with ID " + id,
                        "Not Found",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (SQLException ex) {
            String msg = "23503".equals(ex.getSQLState())
                    ? "Cannot delete this client because they are linked to existing buildings, projects, or invoices."
                    : "Database error while deleting client:\n" + ex.getMessage();

            JOptionPane.showMessageDialog(
                    this,
                    msg,
                    "Delete Restricted",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadClients() {
        try {
            allClients = clientDAO.getAllClients();
            filterTable();
        } catch (SQLException ex) {
            allClients.clear();
            filterTable();
            JOptionPane.showMessageDialog(
                    this,
                    "Error loading clients:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void filterTable() {
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<Client> filtered = new ArrayList<>();

        for (Client c : allClients) {
            if (query.isEmpty()
                    || contains(c.getFirstName(), query)
                    || contains(c.getMiddleName(), query)
                    || contains(c.getLastName(), query)
                    || contains(c.getPhone(), query)
                    || contains(c.getEmail(), query)
                    || contains(c.getCity(), query)
                    || contains(c.getStreet(), query)
                    || String.valueOf(c.getClientId()).contains(query)) {
                filtered.add(c);
            }
        }

        renderTable(filtered);
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private void renderTable(List<Client> list) {
        tableModel.setRowCount(0);
        for (Client c : list) {
            tableModel.addRow(new Object[]{
                c.getClientId(),
                c.getFirstName(),
                c.getMiddleName(),
                c.getLastName(),
                c.getPhone(),
                c.getEmail(),
                c.getCity(),
                c.getStreet()
            });
        }
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Validation Error",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private static class UsersGroupIcon implements Icon {
        private final int w, h;
        private final Color color;

        UsersGroupIcon(int w, int h, Color color) {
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
            g2.fillOval(x + 10, y + 3, 9, 9);
            g2.fillRoundRect(x + 6, y + 13, 17, 9, 7, 7);
            g2.fillOval(x + 2, y + 6, 7, 7);
            g2.fillOval(x + w - 9, y + 6, 7, 7);
            g2.dispose();
        }
    }

    private static class UserAvatarIcon implements Icon {
        private final int w, h;
        private final Color fg, bg;

        UserAvatarIcon(int w, int h, Color fg, Color bg) {
            this.w = w;
            this.h = h;
            this.fg = fg;
            this.bg = bg;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillOval(x + 2, y + 2, w - 4, h - 4);
            g2.setColor(fg);
            g2.fillOval(x + w / 2 - 11, y + 14, 22, 22);
            g2.fillArc(x + 12, y + 36, w - 24, 34, 0, 180);
            g2.dispose();
        }
    }

    private static class SearchGlassIcon implements Icon {
        private final int w, h;
        private final Color color;

        SearchGlassIcon(int w, int h, Color color) {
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
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawOval(x + 2, y + 2, 9, 9);
            g2.drawLine(x + 10, y + 10, x + 14, y + 14);
            g2.dispose();
        }
    }

    private static class PlusCircleIcon implements Icon {
        private final int w, h;
        private final Color color;

        PlusCircleIcon(int w, int h, Color color) {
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
            g2.fillOval(x + 1, y + 1, w - 2, h - 2);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + w / 2, y + 4, x + w / 2, y + h - 4);
            g2.drawLine(x + 4, y + h / 2, x + w - 4, y + h / 2);
            g2.dispose();
        }
    }

    private static class SaveDiskIcon implements Icon {
        private final int w, h;
        private final Color color;

        SaveDiskIcon(int w, int h, Color color) {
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
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x + 1, y + 1, w - 2, h - 2, 2, 2);
            g2.fillRect(x + 4, y + 1, w - 8, 4);
            g2.dispose();
        }
    }

    private static class RefreshArrowIcon implements Icon {
        private final int w, h;
        private final Color color;

        RefreshArrowIcon(int w, int h, Color color) {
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
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(x + 2, y + 2, w - 4, h - 4, 45, 270);
            g2.drawLine(x + w - 4, y + 2, x + w - 2, y + 6);
            g2.drawLine(x + w - 6, y + 6, x + w - 2, y + 6);
            g2.dispose();
        }
    }

    private static class CancelCrossIcon implements Icon {
        private final int w, h;
        private final Color color;

        CancelCrossIcon(int w, int h, Color color) {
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
            g2.drawLine(x + 2, y + 2, x + w - 2, y + h - 2);
            g2.drawLine(x + w - 2, y + 2, x + 2, y + h - 2);
            g2.dispose();
        }
    }

    private static class TrashBinIcon implements Icon {
        private final int w, h;
        private final Color color;

        TrashBinIcon(int w, int h, Color color) {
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
            new ClientForm().setVisible(true);
        });
    }
}