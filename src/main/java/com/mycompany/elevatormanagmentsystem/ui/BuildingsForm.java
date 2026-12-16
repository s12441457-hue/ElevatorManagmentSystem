package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.dao.BuildingsDAO;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.Building;
import com.mycompany.elevatormanagmentsystem.ui.components.SidebarPanel;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BuildingsForm extends JFrame {

    private static final Color SIDEBAR_BG = new Color(18, 63, 119);
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);
    private static final Color CONTENT_BG = new Color(240, 245, 252);
    private static final Color TABLE_HEADER_BG = new Color(226, 236, 249);
    private static final Color BORDER_BLUE = new Color(206, 221, 240);
    private static final Color DANGER_RED = new Color(220, 53, 69);

    private final Connection connection;
    private final BuildingsDAO buildingsDAO;
    private List<Building> allBuildings = new ArrayList<>();
    private final Map<Integer, String> clientNamesById = new HashMap<>();

    private JLabel formTitleLabel;
    private final JTextField txtBuildingId = new JTextField();
    private final JTextField txtBuildingName = new JTextField();
    private final JComboBox<String> cmbCity = new JComboBox<>(new String[]{
        "Nablus", "Ramallah", "Hebron", "Jenin", "Bethlehem", "Tulkarm", "Qalqilya"
    });
    private final JTextField txtStreet = new JTextField();
    private final JTextField txtFloorsCount = new JTextField();
    private final JTextField txtContactPerson = new JTextField();
    private final JComboBox<ClientItem> cmbClient = new JComboBox<>();

    private JTextField searchField;
    private JButton btnSearch;
    private final JButton btnSave = new JButton("Save");
    private final JButton btnClear = new JButton("Clear");
    private final JButton btnCancel = new JButton("Cancel");
    private final JButton btnDelete = new JButton("Delete");
    private boolean isEditMode = false;

    private final DefaultTableModel tableModel;
    private final JTable tblBuildings;

    public BuildingsForm(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Database connection cannot be null.");
        }
        this.connection = connection;
        this.buildingsDAO = new BuildingsDAO(connection);

        setTitle("Elevator Management System");
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 660));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(CONTENT_BG);

        String[] columns = {
            "Building ID",
            "Building Name",
            "City",
            "Street",
            "Floors",
            "Contact Person",
            "Client"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblBuildings = new JTable(tableModel);
        styleTable();

        add(new SidebarPanel(this, "Buildings", connection), BorderLayout.WEST);
        add(buildMainContent(), BorderLayout.CENTER);

        registerEvents();
        loadClients();
        loadBuildingsTable();
        clearForm();
    }

    private JPanel buildMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 12));
        main.setBackground(CONTENT_BG);
        main.setBorder(new EmptyBorder(14, 20, 16, 20));

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);
        topSection.add(buildHeaderBanner(), BorderLayout.NORTH);
        topSection.add(buildSearchRow(), BorderLayout.SOUTH);

        JPanel centerSection = new JPanel(new BorderLayout(0, 12));
        centerSection.setOpaque(false);
        centerSection.add(buildTableCard(), BorderLayout.CENTER);
        centerSection.add(buildBottomFormCard(), BorderLayout.SOUTH);

        main.add(topSection, BorderLayout.NORTH);
        main.add(centerSection, BorderLayout.CENTER);
        return main;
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

        JLabel iconLbl = new JLabel(new BuildingTowerIcon(30, 30, PRIMARY_BLUE, TABLE_HEADER_BG));
        JLabel titleLbl = new JLabel("Buildings Management");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(SIDEBAR_BG);

        JLabel subLbl = new JLabel("Manage buildings information");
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
        searchField = new JTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search by building name or client...");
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

    private JPanel buildTableCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(BORDER_BLUE, 1, true));
        card.setPreferredSize(new Dimension(0, 200));

        JScrollPane scrollPane = new JScrollPane(tblBuildings);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildBottomFormCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(12, 18, 14, 18)
        ));

        formTitleLabel = new JLabel("Add / Edit Building", new PlusCircleIcon(16, 16, PRIMARY_BLUE), SwingConstants.LEFT);
        formTitleLabel.setIconTextGap(8);
        formTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        formTitleLabel.setForeground(SIDEBAR_BG);

        JPanel bodyPanel = new JPanel(new BorderLayout(18, 0));
        bodyPanel.setOpaque(false);

        JPanel previewPanel = new JPanel(new GridBagLayout());
        previewPanel.setOpaque(false);
        previewPanel.setPreferredSize(new Dimension(120, 0));
        JLabel previewCard = new JLabel(new BuildingCardIcon(108, 92, PRIMARY_BLUE, TABLE_HEADER_BG, SIDEBAR_BG));
        previewPanel.add(previewCard);

        JPanel fieldsGrid = new JPanel(new GridLayout(3, 4, 14, 8));
        fieldsGrid.setOpaque(false);

        styleTextField(txtBuildingId, "101");
        styleTextField(txtBuildingName, "Building name");
        styleTextField(txtStreet, "Street name");
        styleTextField(txtFloorsCount, "15");
        styleTextField(txtContactPerson, "Contact person");

        cmbCity.setEditable(true);
        cmbCity.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbCity.setPreferredSize(new Dimension(0, 28));

        cmbClient.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbClient.setPreferredSize(new Dimension(0, 28));

        fieldsGrid.add(createLabeledField("Building ID:", txtBuildingId));
        fieldsGrid.add(createLabeledField("Floors Count:", txtFloorsCount));
        fieldsGrid.add(createLabeledField("Building Name:", txtBuildingName));
        fieldsGrid.add(createLabeledField("Contact Person:", txtContactPerson));
        fieldsGrid.add(createLabeledField("City:", cmbCity));
        fieldsGrid.add(createLabeledField("Client:", cmbClient));

        JPanel streetCol = createLabeledField("Street:", txtStreet);
        JPanel spacerCol = new JPanel();
        spacerCol.setOpaque(false);
        fieldsGrid.add(streetCol);
        fieldsGrid.add(spacerCol);

        bodyPanel.add(previewPanel, BorderLayout.WEST);
        bodyPanel.add(fieldsGrid, BorderLayout.CENTER);

        JPanel buttonsBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        buttonsBar.setOpaque(false);

        btnSave.setIcon(new SaveDiskIcon(14, 14, Color.WHITE));
        btnSave.setIconTextGap(7);
        styleButton(btnSave, PRIMARY_BLUE, Color.WHITE, new Dimension(110, 34));

        btnClear.setIcon(new RefreshArrowIcon(14, 14, SIDEBAR_BG));
        btnClear.setIconTextGap(7);
        styleButton(btnClear, TABLE_HEADER_BG, SIDEBAR_BG, new Dimension(110, 34));

        btnCancel.setIcon(new CancelCrossIcon(12, 12, SIDEBAR_BG));
        btnCancel.setIconTextGap(7);
        styleButton(btnCancel, CONTENT_BG, SIDEBAR_BG, new Dimension(110, 34));

        btnDelete.setIcon(new TrashBinIcon(13, 13, Color.WHITE));
        btnDelete.setIconTextGap(7);
        styleButton(btnDelete, DANGER_RED, Color.WHITE, new Dimension(105, 34));
        btnDelete.setVisible(false);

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

    private void styleTextField(JTextField tf, String placeholder) {
        tf.putClientProperty("JTextField.placeholderText", placeholder);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tf.setForeground(SIDEBAR_BG);
        tf.setPreferredSize(new Dimension(0, 28));
        tf.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(2, 8, 2, 8)
        ));
    }

    private void styleButton(JButton button, Color background, Color foreground, Dimension size) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setPreferredSize(size);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.putClientProperty("JButton.buttonType", "roundRect");
    }

    private void styleTable() {
        tblBuildings.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblBuildings.setForeground(SIDEBAR_BG);
        tblBuildings.setBackground(Color.WHITE);
        tblBuildings.setRowHeight(34);
        tblBuildings.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblBuildings.setSelectionBackground(TABLE_HEADER_BG);
        tblBuildings.setSelectionForeground(SIDEBAR_BG);
        tblBuildings.setShowVerticalLines(false);
        tblBuildings.setGridColor(CONTENT_BG);

        JTableHeader header = tblBuildings.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(SIDEBAR_BG);
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);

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
        for (int i = 0; i < tblBuildings.getColumnCount(); i++) {
            tblBuildings.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private void registerEvents() {
        btnSave.addActionListener(e -> handleSave());
        btnClear.addActionListener(e -> clearForm());
        btnCancel.addActionListener(e -> clearForm());
        btnDelete.addActionListener(e -> handleDelete());

        tblBuildings.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tblBuildings.getSelectedRow();
                if (selectedRow != -1) {
                    int modelRow = tblBuildings.convertRowIndexToModel(selectedRow);
                    populateFormFromSelectedRow(modelRow);
                }
            }
        });
    }

    private void loadClients() {
        cmbClient.removeAllItems();
        clientNamesById.clear();

        String sql = "SELECT ClientID, "
                   + "TRIM(CONCAT(FirstName, ' ', COALESCE(MiddleName, ''), ' ', LastName)) AS ClientName "
                   + "FROM Clients ORDER BY ClientID";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("ClientID");
                String name = rs.getString("ClientName");
                String cleanName = (name == null || name.isBlank()) ? ("Client #" + id) : name.replaceAll("\\s+", " ").trim();
                clientNamesById.put(id, cleanName);
                cmbClient.addItem(new ClientItem(id, cleanName));
            }

            if (cmbClient.getItemCount() == 0) {
                showValidationError("No clients found. Please add a client before creating a building.");
            }
        } catch (SQLException ex) {
            showError("Failed to load clients:\n" + ex.getMessage());
        }
    }

    private void loadBuildingsTable() {
        try {
            allBuildings = buildingsDAO.getBuildings();
            filterTable();
        } catch (SQLException ex) {
            allBuildings.clear();
            filterTable();
            showError("Failed to load buildings:\n" + ex.getMessage());
        }
    }

    private void filterTable() {
        String query = searchField != null ? searchField.getText().trim().toLowerCase(Locale.ROOT) : "";
        tableModel.setRowCount(0);

        for (Building b : allBuildings) {
            String clientName = clientNamesById.getOrDefault(b.getClientId(), "#" + b.getClientId());
            if (query.isEmpty()
                    || String.valueOf(b.getBuildingId()).contains(query)
                    || contains(b.getBuildingName(), query)
                    || contains(b.getCity(), query)
                    || contains(b.getStreet(), query)
                    || String.valueOf(b.getFloorsCount()).contains(query)
                    || contains(b.getContactPerson(), query)
                    || contains(clientName, query)
                    || String.valueOf(b.getClientId()).contains(query)) {

                tableModel.addRow(new Object[]{
                    b.getBuildingId(),
                    b.getBuildingName(),
                    b.getCity(),
                    b.getStreet(),
                    b.getFloorsCount(),
                    b.getContactPerson() != null ? b.getContactPerson() : "—",
                    b.getClientId() + " - " + clientName
                });
            }
        }
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private void populateFormFromSelectedRow(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }
        int buildingId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        Building target = null;
        for (Building b : allBuildings) {
            if (b.getBuildingId() == buildingId) {
                target = b;
                break;
            }
        }
        if (target == null) {
            return;
        }

        isEditMode = true;
        formTitleLabel.setText("Add / Edit Building #" + target.getBuildingId());
        btnSave.setText("Update");
        btnDelete.setVisible(true);

        txtBuildingId.setText(String.valueOf(target.getBuildingId()));
        txtBuildingId.setEditable(false);
        txtBuildingName.setText(target.getBuildingName());
        cmbCity.setSelectedItem(target.getCity());
        txtStreet.setText(target.getStreet());
        txtFloorsCount.setText(String.valueOf(target.getFloorsCount()));
        txtContactPerson.setText(target.getContactPerson() != null ? target.getContactPerson() : "");
        selectClientInCombo(target.getClientId());
    }

    private Building readBuildingFromForm() {
        String idText = txtBuildingId.getText().trim();
        String name = txtBuildingName.getText().trim();
        String city = cmbCity.getSelectedItem() != null ? cmbCity.getSelectedItem().toString().trim() : "";
        String street = txtStreet.getText().trim();
        String floorsText = txtFloorsCount.getText().trim();
        String contact = txtContactPerson.getText().trim();
        ClientItem selectedClient = (ClientItem) cmbClient.getSelectedItem();

        if (idText.isEmpty() || name.isEmpty() || city.isEmpty() || street.isEmpty() || floorsText.isEmpty()) {
            throw new IllegalArgumentException("Please fill in all required fields.");
        }
        if (selectedClient == null) {
            throw new IllegalArgumentException("Please select a valid client.");
        }

        int buildingId;
        int floorsCount;
        try {
            buildingId = Integer.parseInt(idText);
            floorsCount = Integer.parseInt(floorsText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Building ID and Floors Count must be valid integers.");
        }

        if (buildingId <= 0) {
            throw new IllegalArgumentException("Building ID must be greater than 0.");
        }
        if (name.length() < 2 || name.length() > 100) {
            throw new IllegalArgumentException("Building Name must be between 2 and 100 characters.");
        }
        if (city.length() > 50) {
            throw new IllegalArgumentException("City must not exceed 50 characters.");
        }
        if (street.length() > 100) {
            throw new IllegalArgumentException("Street must not exceed 100 characters.");
        }
        if (floorsCount <= 0) {
            throw new IllegalArgumentException("Floors Count must be greater than 0.");
        }
        if (contact.length() > 100) {
            throw new IllegalArgumentException("Contact Person must not exceed 100 characters.");
        }

        return new Building(
                buildingId,
                name,
                city,
                street,
                floorsCount,
                contact.isEmpty() ? null : contact,
                selectedClient.getId()
        );
    }

    private void handleSave() {
        try {
            Building building = readBuildingFromForm();
            boolean ok = isEditMode
                    ? buildingsDAO.updateBuilding(building)
                    : buildingsDAO.addBuilding(building);

            if (ok) {
                JOptionPane.showMessageDialog(
                        this,
                        isEditMode ? "Building updated successfully." : "Building added successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
                loadBuildingsTable();
                clearForm();
            } else {
                showError(isEditMode
                        ? "No building found with ID: " + building.getBuildingId()
                        : "Building was not added.");
            }
        } catch (IllegalArgumentException ex) {
            showValidationError(ex.getMessage());
        } catch (SQLException ex) {
            String msg = "23505".equals(ex.getSQLState())
                    ? "Building ID already exists. Please enter a unique Building ID."
                    : "Database error while saving building:\n" + ex.getMessage();
            showError(msg);
        }
    }

    private void handleDelete() {
        String idText = txtBuildingId.getText().trim();
        if (idText.isEmpty()) {
            showValidationError("Please select a building from the table to delete.");
            return;
        }

        int buildingId;
        try {
            buildingId = Integer.parseInt(idText);
        } catch (NumberFormatException ex) {
            showValidationError("Invalid Building ID.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete Building ID " + buildingId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (buildingsDAO.deleteBuilding(buildingId)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Building deleted successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
                loadBuildingsTable();
                clearForm();
            } else {
                showError("Building not found.");
            }
        } catch (SQLException ex) {
            if ("23503".equals(ex.getSQLState())) {
                showError("Cannot delete this building because it is linked to existing elevators or installation projects.");
            } else {
                showError("Database error while deleting building:\n" + ex.getMessage());
            }
        }
    }

    private void selectClientInCombo(int clientId) {
        for (int i = 0; i < cmbClient.getItemCount(); i++) {
            if (cmbClient.getItemAt(i).getId() == clientId) {
                cmbClient.setSelectedIndex(i);
                return;
            }
        }
        cmbClient.setSelectedIndex(-1);
        showValidationError("Client #" + clientId + " linked to this building was not found. Please select a valid client.");
    }

    private void clearForm() {
        isEditMode = false;
        formTitleLabel.setText("Add / Edit Building");
        btnSave.setText("Save");
        btnDelete.setVisible(false);

        try {
            txtBuildingId.setText(String.valueOf(buildingsDAO.getNextBuildingId()));
            txtBuildingId.setEditable(false);
        } catch (SQLException ex) {
            txtBuildingId.setText("");
            txtBuildingId.setEditable(true);
        }

        txtBuildingName.setText("");
        if (cmbCity.getItemCount() > 0) {
            cmbCity.setSelectedIndex(0);
        }
        txtStreet.setText("");
        txtFloorsCount.setText("");
        txtContactPerson.setText("");
        tblBuildings.clearSelection();

        if (cmbClient.getItemCount() > 0) {
            cmbClient.setSelectedIndex(0);
        } else {
            cmbClient.setSelectedIndex(-1);
        }
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class ClientItem {
        private final int id;
        private final String name;

        public ClientItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return id + " - " + name;
        }
    }

    // === أيقونات مرسومة بـ Graphics2D ===
    private static class BuildingTowerIcon implements Icon {
        private final int w, h;
        private final Color bodyColor;
        private final Color cutoutColor;

        BuildingTowerIcon(int w, int h, Color bodyColor, Color cutoutColor) {
            this.w = w;
            this.h = h;
            this.bodyColor = bodyColor;
            this.cutoutColor = cutoutColor;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padX = Math.max(4, w / 8);
            int availW = Math.max(20, w - padX * 2);
            int startX = x + (w - availW) / 2;

            int wingW = Math.max(6, availW / 4);
            int centerW = Math.max(10, availW - wingW * 2);
            int centerX = startX + wingW;
            int leftWingX = startX;
            int rightWingX = centerX + centerW;

            int centerTop = y + Math.max(2, h / 12);
            int wingTop = centerTop + Math.max(4, h / 6);
            int bottomY = y + h - Math.max(2, h / 12);
            int centerH = Math.max(14, bottomY - centerTop);
            int wingH = Math.max(10, bottomY - wingTop);

            g2.setColor(bodyColor);
            g2.fillRoundRect(centerX, centerTop, centerW, centerH, 3, 3);
            g2.fillRoundRect(leftWingX, wingTop, wingW, wingH, 2, 2);
            g2.fillRoundRect(rightWingX, wingTop, wingW, wingH, 2, 2);

            g2.setColor(cutoutColor);

            int doorW = Math.max(4, centerW / 3);
            int doorH = Math.max(5, centerH / 5);
            int doorX = centerX + (centerW - doorW) / 2;
            int doorY = bottomY - doorH;
            g2.fillRect(doorX, doorY, doorW, doorH);

            int winW = Math.max(2, Math.min(4, centerW / 5));
            int winH = Math.max(2, Math.min(4, centerH / 9));

            int cCol1 = centerX + Math.max(2, centerW / 5);
            int cCol2 = centerX + centerW - Math.max(2, centerW / 5) - winW;
            int cWinStartY = centerTop + Math.max(3, centerH / 9);
            int cWinSpan = Math.max(winH + 2, (doorY - cWinStartY) / 4);

            for (int r = 0; r < 4; r++) {
                int wy = cWinStartY + r * cWinSpan;
                if (wy + winH < doorY - 1) {
                    g2.fillRect(cCol1, wy, winW, winH);
                    g2.fillRect(cCol2, wy, winW, winH);
                }
            }

            int lWinX = leftWingX + Math.max(2, (wingW - winW) / 2);
            int rWinX = rightWingX + Math.max(2, (wingW - winW) / 2);
            int wWinStartY = wingTop + Math.max(3, wingH / 7);
            int wWinSpan = Math.max(winH + 2, (bottomY - wWinStartY) / 3);

            for (int r = 0; r < 3; r++) {
                int wy = wWinStartY + r * wWinSpan;
                if (wy + winH < bottomY - 2) {
                    g2.fillRect(lWinX, wy, winW, winH);
                    g2.fillRect(rWinX, wy, winW, winH);
                }
            }

            g2.dispose();
        }
    }

    private static class BuildingCardIcon implements Icon {
        private final int w, h;
        private final Color primary, bg, dark;

        BuildingCardIcon(int w, int h, Color primary, Color bg, Color dark) {
            this.w = w;
            this.h = h;
            this.primary = primary;
            this.bg = bg;
            this.dark = dark;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(bg);
            g2.fillRoundRect(x + 4, y + 4, w - 8, h - 8, 16, 16);
            g2.setColor(primary);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x + 4, y + 4, w - 8, h - 8, 16, 16);

            Icon tower = new BuildingTowerIcon(54, 54, dark, bg);
            tower.paintIcon(c, g2, x + (w - 54) / 2, y + (h - 54) / 2);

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
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int r = Math.min(w, h) - 6;
            g2.drawOval(x + 2, y + 2, r, r);
            g2.drawLine(x + r, y + r, x + w - 2, y + h - 2);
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
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawOval(x + 1, y + 1, w - 3, h - 3);
            int cx = x + w / 2;
            int cy = y + h / 2;
            g2.drawLine(cx - 3, cy, cx + 3, cy);
            g2.drawLine(cx, cy - 3, cx, cy + 3);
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
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, 2, 2);
            g2.drawRect(x + 4, y + 1, w - 9, 4);
            g2.drawRect(x + 3, y + h - 6, w - 7, 4);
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
            g2.drawArc(x + 2, y + 2, w - 5, h - 5, 45, 270);
            g2.drawLine(x + w - 4, y + 2, x + w - 2, y + 5);
            g2.drawLine(x + w - 6, y + 5, x + w - 2, y + 5);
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
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 2, y + 2, x + w - 3, y + h - 3);
            g2.drawLine(x + w - 3, y + 2, x + 2, y + h - 3);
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
            try {
                Connection conn = DBConnection.getConnection();
                new BuildingsForm(conn).setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Database connection failed: " + ex.getMessage(),
                        "Connection Error",
                        JOptionPane.ERROR_MESSAGE
                );
                ex.printStackTrace();
            }
        });
    }
}