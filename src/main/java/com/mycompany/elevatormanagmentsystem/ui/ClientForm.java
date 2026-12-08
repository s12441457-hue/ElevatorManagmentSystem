
package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.dao.ClientDAO;
import com.mycompany.elevatormanagmentsystem.model.Client;

import java.awt.*;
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

    private final ClientDAO clientDAO = new ClientDAO();

    private List<Client> allClients = new ArrayList<>();

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JLabel countLabel;

    // Client information fields.
    private JTextField txtClientId;
    private JTextField txtFirstName;
    private JTextField txtMiddleName;
    private JTextField txtLastName;
    private JTextField txtPhone;
    private JTextField txtEmail;
    private JTextField txtCity;
    private JTextField txtStreet;

    // Action buttons.
    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;

    private static final Color SIDEBAR_BG =
            new Color(28, 78, 128);

    private static final Color SIDEBAR_ACTIVE =
            new Color(46, 107, 166);

    private static final Color CONTENT_BG =
            new Color(243, 246, 250);

    private static final Color PRIMARY_BLUE =
            new Color(33, 97, 156);

    private static final Color DANGER_RED =
            new Color(220, 53, 69);

    private static final Color NEUTRAL_BTN =
            new Color(100, 116, 139);

    public ClientForm() {

        setTitle("Elevator Management System - Clients");
        setSize(1240, 720);
        setMinimumSize(new Dimension(1020, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        loadClients();
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, 0));

        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(SIDEBAR_BG);
        logoPanel.setBorder(
                new EmptyBorder(25, 15, 25, 15)
        );
        logoPanel.setLayout(
                new BoxLayout(logoPanel, BoxLayout.Y_AXIS)
        );

        JLabel iconLabel = new JLabel(
                "🏢",
                SwingConstants.CENTER
        );

        iconLabel.setFont(
                new Font("Segoe UI Emoji", Font.PLAIN, 36)
        );
        iconLabel.setForeground(Color.WHITE);
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel(
                "<html><center>Elevator<br>Management<br>System</center></html>",
                SwingConstants.CENTER
        );

        titleLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 16)
        );
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        logoPanel.add(iconLabel);
        logoPanel.add(Box.createVerticalStrut(8));
        logoPanel.add(titleLabel);

        JPanel menuPanel = new JPanel();
        menuPanel.setBackground(SIDEBAR_BG);
        menuPanel.setLayout(
                new BoxLayout(menuPanel, BoxLayout.Y_AXIS)
        );
        menuPanel.setBorder(
                new EmptyBorder(10, 12, 10, 12)
        );

        String[] items = {
            "Dashboard",
            "Clients",
            "Buildings",
            "Projects",
            "Elevators",
            "Maintenance",
            "Spare Parts",
            "Invoices"
        };

        for (String item : items) {

            JButton btn = createSidebarButton(
                    item,
                    item.equals("Clients")
            );

            btn.addActionListener(e -> handleNavigation(item));

            menuPanel.add(btn);
            menuPanel.add(Box.createVerticalStrut(6));
        }

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(SIDEBAR_BG);
        bottomPanel.setLayout(
                new BoxLayout(bottomPanel, BoxLayout.Y_AXIS)
        );
        bottomPanel.setBorder(
                new EmptyBorder(10, 12, 20, 12)
        );

        bottomPanel.add(
                createSidebarButton("Employees", false)
        );

        bottomPanel.add(Box.createVerticalStrut(6));

        JButton logoutBtn = createSidebarButton(
                "Logout",
                false
        );

        logoutBtn.addActionListener(e -> System.exit(0));

        bottomPanel.add(logoutBtn);

        sidebar.add(logoPanel, BorderLayout.NORTH);
        sidebar.add(menuPanel, BorderLayout.CENTER);
        sidebar.add(bottomPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createSidebarButton(
            String text,
            boolean active
    ) {

        JButton btn = new JButton("  " + text);

        btn.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40)
        );

        btn.setHorizontalAlignment(SwingConstants.LEFT);

        btn.setFont(
                new Font(
                        "Segoe UI",
                        active ? Font.BOLD : Font.PLAIN,
                        14
                )
        );

        btn.setForeground(Color.WHITE);

        btn.setBackground(
                active ? SIDEBAR_ACTIVE : SIDEBAR_BG
        );

        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        btn.putClientProperty(
                "JButton.buttonType",
                "roundRect"
        );

        return btn;
    }

    private void handleNavigation(String target) {

        if ("Elevators".equals(target)) {

            new ElevatorForm().setVisible(true);
            this.dispose();
        }
    }

    private JPanel createMainContent() {

        JPanel main = new JPanel(
                new BorderLayout(0, 16)
        );

        main.setBackground(CONTENT_BG);

        main.setBorder(
                new EmptyBorder(22, 24, 22, 24)
        );

        // Header and search area.
        JPanel topSection = new JPanel(
                new BorderLayout(0, 14)
        );

        topSection.setOpaque(false);

        JLabel headerTitle = new JLabel(
                "👥  Client Management"
        );

        headerTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 24)
        );

        headerTitle.setForeground(
                new Color(28, 45, 65)
        );

        JPanel searchBox = new JPanel(
                new BorderLayout(8, 0)
        );

        searchBox.setBackground(Color.WHITE);

        searchBox.setBorder(
                new CompoundBorder(
                        new LineBorder(
                                new Color(214, 224, 235),
                                1,
                                true
                        ),
                        new EmptyBorder(6, 12, 6, 12)
                )
        );

        JLabel searchIcon = new JLabel(
                new SearchGlassIcon(
                        16,
                        16,
                        new Color(130, 145, 165)
                )
        );

        searchField = new JTextField();

        searchField.putClientProperty(
                "JTextField.placeholderText",
                "Search by ID, Name, Phone, Email, City..."
        );

        searchField.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );

        searchField.setBorder(
                BorderFactory.createEmptyBorder()
        );

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                filterTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterTable();
            }
        });

        searchBox.add(searchIcon, BorderLayout.WEST);
        searchBox.add(searchField, BorderLayout.CENTER);

        topSection.add(
                headerTitle,
                BorderLayout.NORTH
        );

        topSection.add(
                searchBox,
                BorderLayout.SOUTH
        );

        // Main content area.
        JPanel centerBody = new JPanel(
                new BorderLayout(18, 0)
        );

        centerBody.setOpaque(false);

        centerBody.add(
                createFormCard(),
                BorderLayout.WEST
        );

        centerBody.add(
                createTableCard(),
                BorderLayout.CENTER
        );

        main.add(topSection, BorderLayout.NORTH);
        main.add(centerBody, BorderLayout.CENTER);

        return main;
    }

    private JPanel createFormCard() {

        JPanel card = new JPanel(
                new BorderLayout(0, 16)
        );

        card.setBackground(Color.WHITE);

        card.setPreferredSize(
                new Dimension(340, 0)
        );

        card.setBorder(
                new CompoundBorder(
                        new LineBorder(
                                new Color(225, 232, 240),
                                1,
                                true
                        ),
                        new EmptyBorder(18, 18, 18, 18)
                )
        );

        JLabel formTitle = new JLabel(
                "Client Details"
        );

        formTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 16)
        );

        formTitle.setForeground(
                new Color(28, 45, 65)
        );

        card.add(formTitle, BorderLayout.NORTH);

        // Eight client fields.
        JPanel fieldsPanel = new JPanel(
                new GridLayout(8, 2, 8, 10)
        );

        fieldsPanel.setOpaque(false);

        txtClientId = createStyledField();
        txtFirstName = createStyledField();
        txtMiddleName = createStyledField();
        txtLastName = createStyledField();
        txtPhone = createStyledField();
        txtEmail = createStyledField();
        txtCity = createStyledField();
        txtStreet = createStyledField();

        fieldsPanel.add(createFieldLabel("Client ID:"));
        fieldsPanel.add(txtClientId);

        fieldsPanel.add(createFieldLabel("First Name:"));
        fieldsPanel.add(txtFirstName);

        fieldsPanel.add(createFieldLabel("Middle Name:"));
        fieldsPanel.add(txtMiddleName);

        fieldsPanel.add(createFieldLabel("Last Name:"));
        fieldsPanel.add(txtLastName);

        fieldsPanel.add(createFieldLabel("Phone:"));
        fieldsPanel.add(txtPhone);

        fieldsPanel.add(createFieldLabel("Email:"));
        fieldsPanel.add(txtEmail);

        fieldsPanel.add(createFieldLabel("City:"));
        fieldsPanel.add(txtCity);

        fieldsPanel.add(createFieldLabel("Street:"));
        fieldsPanel.add(txtStreet);

        // Four action buttons.
        JPanel buttonsPanel = new JPanel(
                new GridLayout(2, 2, 10, 10)
        );

        buttonsPanel.setOpaque(false);

        btnAdd = createActionButton(
                "Add Client",
                PRIMARY_BLUE
        );

        btnUpdate = createActionButton(
                "Update",
                PRIMARY_BLUE
        );

        btnDelete = createActionButton(
                "Delete",
                DANGER_RED
        );

        btnClear = createActionButton(
                "Clear",
                NEUTRAL_BTN
        );

        btnAdd.addActionListener(
                e -> addClientAction()
        );

        btnUpdate.addActionListener(
                e -> updateClientAction()
        );

        btnDelete.addActionListener(
                e -> deleteClientAction()
        );

        btnClear.addActionListener(
                e -> clearFields()
        );

        buttonsPanel.add(btnAdd);
        buttonsPanel.add(btnUpdate);
        buttonsPanel.add(btnDelete);
        buttonsPanel.add(btnClear);

        card.add(fieldsPanel, BorderLayout.CENTER);
        card.add(buttonsPanel, BorderLayout.SOUTH);

        return card;
    }

    private JLabel createFieldLabel(String text) {

        JLabel lbl = new JLabel(text);

        lbl.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        lbl.setForeground(
                new Color(51, 65, 85)
        );

        return lbl;
    }

    private JTextField createStyledField() {

        JTextField tf = new JTextField();

        tf.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        tf.setPreferredSize(
                new Dimension(0, 32)
        );

        tf.setBorder(
                new CompoundBorder(
                        new LineBorder(
                                new Color(203, 213, 225),
                                1,
                                true
                        ),
                        new EmptyBorder(4, 8, 4, 8)
                )
        );

        return tf;
    }

    private JButton createActionButton(
            String text,
            Color bg
    ) {

        JButton btn = new JButton(text);

        btn.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);

        btn.setPreferredSize(
                new Dimension(0, 36)
        );

        btn.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        btn.putClientProperty(
                "JButton.buttonType",
                "roundRect"
        );

        return btn;
    }

    private JPanel createTableCard() {

        JPanel tableCard = new JPanel(
                new BorderLayout()
        );

        tableCard.setBackground(Color.WHITE);

        tableCard.setBorder(
                new LineBorder(
                        new Color(225, 232, 240),
                        1,
                        true
                )
        );

        String[] columns = {
            "Client ID",
            "First Name",
            "Middle Name",
            "Last Name",
            "Phone",
            "Email",
            "City",
            "Street"
        };

        tableModel = new DefaultTableModel(
                columns,
                0
        ) {
            @Override
            public boolean isCellEditable(
                    int row,
                    int column
            ) {
                return false;
            }
        };

        table = new JTable(tableModel);

        table.setRowHeight(44);

        table.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        table.setShowVerticalLines(false);

        table.setGridColor(
                new Color(238, 242, 246)
        );

        table.setSelectionBackground(
                new Color(235, 244, 255)
        );

        table.setSelectionForeground(Color.BLACK);

        JTableHeader header = table.getTableHeader();

        header.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        header.setBackground(
                new Color(248, 250, 252)
        );

        header.setForeground(
                new Color(71, 85, 105)
        );

        header.setPreferredSize(
                new Dimension(0, 42)
        );

        ((DefaultTableCellRenderer) header.getDefaultRenderer())
                .setHorizontalAlignment(SwingConstants.CENTER);

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        for (int i = 0; i < columns.length; i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }

        // Fill the form when a table row is selected.
        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && table.getSelectedRow() != -1) {

                int viewRow = table.getSelectedRow();

                int modelRow =
                        table.convertRowIndexToModel(viewRow);

                populateFieldsFromSelectedRow(modelRow);
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );

        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel footer = new JPanel(
                new BorderLayout()
        );

        footer.setBackground(Color.WHITE);

        footer.setBorder(
                new CompoundBorder(
                        new MatteBorder(
                                1,
                                0,
                                0,
                                0,
                                new Color(238, 242, 246)
                        ),
                        new EmptyBorder(12, 16, 12, 16)
                )
        );

        countLabel = new JLabel("Showing 0 entries");

        countLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        countLabel.setForeground(
                new Color(100, 116, 139)
        );

        footer.add(countLabel, BorderLayout.WEST);

        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(footer, BorderLayout.SOUTH);

        return tableCard;
    }

    // Fill the form using the selected table row.
    private void populateFieldsFromSelectedRow(int row) {

        txtClientId.setText(
                safeString(tableModel.getValueAt(row, 0))
        );

        txtClientId.setEditable(false);

        txtFirstName.setText(
                safeString(tableModel.getValueAt(row, 1))
        );

        txtMiddleName.setText(
                safeString(tableModel.getValueAt(row, 2))
        );

        txtLastName.setText(
                safeString(tableModel.getValueAt(row, 3))
        );

        txtPhone.setText(
                safeString(tableModel.getValueAt(row, 4))
        );

        txtEmail.setText(
                safeString(tableModel.getValueAt(row, 5))
        );

        txtCity.setText(
                safeString(tableModel.getValueAt(row, 6))
        );

        txtStreet.setText(
                safeString(tableModel.getValueAt(row, 7))
        );
    }

    private String safeString(Object val) {

        return val != null ? val.toString() : "";
    }

    // Clear all form fields.
    private void clearFields() {

        txtClientId.setText("");
        txtClientId.setEditable(true);

        txtFirstName.setText("");
        txtMiddleName.setText("");
        txtLastName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtCity.setText("");
        txtStreet.setText("");

        table.clearSelection();
    }

    // Read and validate client information.
    private Client buildClientFromFields() {

        String idText = txtClientId.getText().trim();

        String first = txtFirstName.getText().trim();
        String middle = txtMiddleName.getText().trim();
        String last = txtLastName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String city = txtCity.getText().trim();
        String street = txtStreet.getText().trim();

        // Check Client ID.
        if (idText.isEmpty()) {

            showValidationError(
                    "Client ID is required."
            );

            return null;
        }

        int id;

        try {

            id = Integer.parseInt(idText);

        } catch (NumberFormatException ex) {

            showValidationError(
                    "Please enter a valid numeric Client ID."
            );

            return null;
        }

        if (id <= 0) {

            showValidationError(
                    "Client ID must be greater than 0."
            );

            return null;
        }

        // Check required fields.
        if (first.isEmpty()
                || last.isEmpty()
                || phone.isEmpty()
                || city.isEmpty()
                || street.isEmpty()) {

            showValidationError(
                    "First Name, Last Name, Phone, City and Street are required."
            );

            return null;
        }

        // Check database column lengths.
        if (first.length() > 50
                || last.length() > 50
                || middle.length() > 50) {

            showValidationError(
                    "First Name, Middle Name and Last Name must not exceed 50 characters."
            );

            return null;
        }

        if (phone.length() > 20) {

            showValidationError(
                    "Phone must not exceed 20 characters."
            );

            return null;
        }

        if (email.length() > 100) {

            showValidationError(
                    "Email must not exceed 100 characters."
            );

            return null;
        }

        if (city.length() > 50) {

            showValidationError(
                    "City must not exceed 50 characters."
            );

            return null;
        }

        if (street.length() > 100) {

            showValidationError(
                    "Street must not exceed 100 characters."
            );

            return null;
        }

        Client c = new Client();

        c.setClientId(id);
        c.setFirstName(first);
        c.setMiddleName(
                middle.isEmpty() ? null : middle
        );
        c.setLastName(last);
        c.setPhone(phone);
        c.setEmail(
                email.isEmpty() ? null : email
        );
        c.setCity(city);
        c.setStreet(street);

        return c;
    }

    // Add a new client.
    private void addClientAction() {

        try {

            Client c = buildClientFromFields();

            if (c == null) {
                return;
            }

            if (clientDAO.addClient(c)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Client added successfully."
                );

                clearFields();
                loadClients();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Client was not added.",
                        "Add Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (IllegalArgumentException ex) {

            showValidationError(ex.getMessage());

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Database error while adding client:\n"
                    + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Update an existing client.
    private void updateClientAction() {

        if (table.getSelectedRow() == -1) {

            showValidationError(
                    "Please select a client from the table to update."
            );

            return;
        }

        try {

            Client c = buildClientFromFields();

            if (c == null) {
                return;
            }

            if (clientDAO.updateClient(c)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Client updated successfully."
                );

                clearFields();
                loadClients();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "No client found with ID " + c.getClientId(),
                        "Not Found",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (IllegalArgumentException ex) {

            showValidationError(ex.getMessage());

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Database error while updating client:\n"
                    + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Delete a client.
    private void deleteClientAction() {

        String idText = txtClientId.getText().trim();

        if (idText.isEmpty()) {

            showValidationError(
                    "Please select a client or enter a Client ID to delete."
            );

            return;
        }

        int id;

        try {

            id = Integer.parseInt(idText);

        } catch (NumberFormatException ex) {

            showValidationError(
                    "Please enter a valid numeric Client ID."
            );

            return;
        }

        if (id <= 0) {

            showValidationError(
                    "Client ID must be greater than 0."
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete Client ID "
                + id + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (clientDAO.deleteClient(id)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Client deleted successfully."
                );

                clearFields();
                loadClients();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "No client found with ID " + id,
                        "Not Found",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Cannot delete client. "
                    + "The client may be linked to other records:\n"
                    + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Load clients from the database.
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

    // Filter clients according to the search text.
    private void filterTable() {

        String query = searchField.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        List<Client> filtered = new ArrayList<>();

        for (Client c : allClients) {

            boolean matchesFirst =
                    contains(c.getFirstName(), query);

            boolean matchesMiddle =
                    contains(c.getMiddleName(), query);

            boolean matchesLast =
                    contains(c.getLastName(), query);

            boolean matchesPhone =
                    contains(c.getPhone(), query);

            boolean matchesEmail =
                    contains(c.getEmail(), query);

            boolean matchesCity =
                    contains(c.getCity(), query);

            boolean matchesStreet =
                    contains(c.getStreet(), query);

            boolean matchesId =
                    String.valueOf(c.getClientId()).contains(query);

            if (query.isEmpty()
                    || matchesFirst
                    || matchesMiddle
                    || matchesLast
                    || matchesPhone
                    || matchesEmail
                    || matchesCity
                    || matchesStreet
                    || matchesId) {

                filtered.add(c);
            }
        }

        renderTable(filtered);
    }

    // Check whether a text value contains the search query.
    private boolean contains(String value, String query) {

        return value != null
                && value.toLowerCase(Locale.ROOT).contains(query);
    }

    // Display the filtered clients in the table.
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

        countLabel.setText(
                "Showing " + list.size() + " entries"
        );
    }

    // Display a validation warning.
    private void showValidationError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Validation Error",
                JOptionPane.WARNING_MESSAGE
        );
    }

    // Search icon.
    private static class SearchGlassIcon implements Icon {

        private final int w;
        private final int h;
        private final Color color;

        SearchGlassIcon(int w, int h, Color color) {

            this.w = w;
            this.h = h;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return w;
        }

        @Override
        public int getIconHeight() {
            return h;
        }

        @Override
        public void paintIcon(
                Component c,
                Graphics g,
                int x,
                int y
        ) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f));

            g2.drawOval(
                    x + 2,
                    y + 2,
                    9,
                    9
            );

            g2.drawLine(
                    x + 10,
                    y + 10,
                    x + 14,
                    y + 14
            );

            g2.dispose();
        }
    }

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(
                () -> new ClientForm().setVisible(true)
        );
    }
}
