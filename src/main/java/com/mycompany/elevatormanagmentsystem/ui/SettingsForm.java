package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.ui.components.SidebarPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.*;
import java.sql.*;

public class SettingsForm extends JFrame {

    private final Connection connection;

    // 3 درجات الأزرق الملكي الموحدة عبر النظام
    private static final Color SIDEBAR_BG = new Color(18, 63, 119);      // #123F77
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);    // #2463AF
    private static final Color SKY_ACCENT = new Color(66, 133, 214);     // #4285D6
    private static final Color CONTENT_BG = new Color(240, 245, 252);    // #F0F5FC
    private static final Color TABLE_HEADER_BG = new Color(226, 236, 249);
    private static final Color FIELD_BG = new Color(245, 249, 255);
    private static final Color BORDER_BLUE = new Color(206, 221, 240);
    private static final Color TEXT_MUTED = new Color(95, 115, 140);
    private static final Color SUCCESS_GREEN = new Color(26, 168, 92);
    private static final Color ALERT_RED = new Color(200, 42, 42);

    // مكونات بطاقة معلومات الحساب (Account Information)
    private JTextField txtUsername;
    private JTextField txtFullName;
    private JTextField txtEmail;
    private JLabel lblRoleBadge;

    // مكونات البطاقة الثانية (للمدير: إدارة المستخدمين | لغير المدير: بيانات الوظيفة والصلاحيات)
    private DefaultTableModel usersTableModel;
    private JTable usersTable;

    private JTextField txtJobTitle;
    private JTextField txtPhone;
    private JTextField txtHireDate;

    // مكونات بطاقة اتصال قاعدة البيانات
    private boolean dbConnected = false;
    private JLabel lblDbStatusText;
    private JPanel statusDotPanel;

    public SettingsForm() {
        this(getDefaultConnection());
    }

    private static Connection getDefaultConnection() {
        try {
            return DBConnection.getConnection();
        } catch (SQLException e) {
            return null;
        }
    }

    public SettingsForm(Connection connection) {
        this.connection = connection;

        setTitle("Elevator Management System - Account & System Settings");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1260, 760);
        setMinimumSize(new Dimension(1080, 660));
        setLocationRelativeTo(null);

        initUI();
        loadAllData();
    }

    private boolean isAdminRole() {
        String role = (LoginForm.currentUserRole != null) ? LoginForm.currentUserRole.toUpperCase() : "ADMIN";
        return "ADMIN".equals(role);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CONTENT_BG);

        // 1. القائمة الجانبية الموحدة والمربوطة بصلاحيات الدور
        SidebarPanel sidebar = new SidebarPanel(this, "Settings", connection);
        root.add(sidebar, BorderLayout.WEST);

        // 2. منطقة المحتوى الرئيسية
        JPanel mainArea = new JPanel(new BorderLayout(0, 18)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(224, 236, 252), 0, 130, CONTENT_BG);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), 130);

                g2.setColor(new Color(36, 99, 175, 22));
                drawGearShape(g2, getWidth() - 55, 42, 46, 8);
                g2.dispose();
            }
        };
        mainArea.setBackground(CONTENT_BG);
        mainArea.setBorder(new EmptyBorder(20, 26, 22, 26));

        mainArea.add(buildHeader(), BorderLayout.NORTH);
        mainArea.add(buildCenterCards(), BorderLayout.CENTER);
        mainArea.add(buildBottomSection(), BorderLayout.SOUTH);

        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);
    }

    // ==================== الشريط العلوي ====================
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JLabel gearLbl = new JLabel(new GearIcon(30, 30, SIDEBAR_BG));
        JLabel titleLbl = new JLabel("Account & System Settings");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 23));
        titleLbl.setForeground(SIDEBAR_BG);

        lblRoleBadge = new JLabel(" ADMIN ");
        lblRoleBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblRoleBadge.setForeground(Color.WHITE);
        lblRoleBadge.setBackground(PRIMARY_BLUE);
        lblRoleBadge.setOpaque(true);
        lblRoleBadge.setBorder(new EmptyBorder(3, 9, 3, 9));

        left.add(gearLbl);
        left.add(titleLbl);
        left.add(lblRoleBadge);

        header.add(left, BorderLayout.WEST);
        return header;
    }

    // ==================== القسم الأوسط: البطاقتان الأساسيتان ====================
    private JPanel buildCenterCards() {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // البطاقة اليسرى (44%): معلومات الحساب الشخصي وتغيير كلمة المرور
        gbc.gridx = 0;
        gbc.weightx = 0.44;
        gbc.insets = new Insets(0, 0, 0, 18);
        grid.add(buildAccountCard(), gbc);

        // البطاقة اليمنى (56%): إدارة حسابات المستخدمين للمدير، أو الملف الوظيفي لباقي الأدوار
        gbc.gridx = 1;
        gbc.weightx = 0.56;
        gbc.insets = new Insets(0, 0, 0, 0);
        grid.add(isAdminRole() ? buildAdminUsersCard() : buildEmployeeSecurityCard(), gbc);

        return grid;
    }

    // 1. بطاقة معلومات الحساب الشخصي (Account Information)
    private JPanel buildAccountCard() {
        JPanel card = createRoundedCard(new BorderLayout(0, 12), new EmptyBorder(20, 22, 22, 22));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setOpaque(false);
        titleRow.add(new JLabel(new UserBadgeIcon(20, 20, PRIMARY_BLUE)));
        JLabel title = new JLabel("Account Information");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(SIDEBAR_BG);
        titleRow.add(title);
        card.add(titleRow, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JPanel avatarWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 2));
        avatarWrap.setOpaque(false);
        avatarWrap.add(new JLabel(new UserAvatarCircleIcon(72, 72)));
        body.add(avatarWrap);
        body.add(Box.createVerticalStrut(12));

        JPanel fieldsGrid = new JPanel(new GridBagLayout());
        fieldsGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 4, 7, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtUsername = createStyledTextField(false);
        txtFullName = createStyledTextField(true);
        txtEmail = createStyledTextField(false);

        addFormRow(fieldsGrid, gbc, 0, "Username", txtUsername);
        addFormRow(fieldsGrid, gbc, 1, "Full Name", txtFullName);
        addFormRow(fieldsGrid, gbc, 2, "Email", txtEmail);

        body.add(fieldsGrid);
        body.add(Box.createVerticalStrut(18));

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        btnWrap.setOpaque(false);

        JButton btnChangePass = new JButton("Change My Password", new PadlockIcon(16, 16, SIDEBAR_BG));
        btnChangePass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnChangePass.setForeground(SIDEBAR_BG);
        btnChangePass.setBackground(new Color(225, 237, 252));
        btnChangePass.setIconTextGap(8);
        btnChangePass.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnChangePass.setPreferredSize(new Dimension(225, 38));
        btnChangePass.putClientProperty("FlatLaf.style", "arc: 10; borderColor: #B6CEF0");
        btnChangePass.addActionListener(e -> showChangePasswordDialog());

        btnWrap.add(btnChangePass);
        body.add(btnWrap);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    // 2-أ. بطاقة المدير: إدارة حسابات وصلاحيات المستخدمين (User Accounts & Access Management)
    private JPanel buildAdminUsersCard() {
        JPanel card = createRoundedCard(new BorderLayout(0, 12), new EmptyBorder(20, 22, 18, 22));

        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);

        JPanel titleLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleLeft.setOpaque(false);
        titleLeft.add(new JLabel(new ShieldUsersIcon(22, 22, PRIMARY_BLUE)));
        JLabel title = new JLabel("User Accounts & Access Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(SIDEBAR_BG);
        titleLeft.add(title);

        JLabel subHint = new JLabel("Manage system logins & roles");
        subHint.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        subHint.setForeground(TEXT_MUTED);

        topHeader.add(titleLeft, BorderLayout.WEST);
        topHeader.add(subHint, BorderLayout.EAST);
        card.add(topHeader, BorderLayout.NORTH);

        // جدول المستخدمين من قاعدة البيانات
        String[] cols = {"ID", "Username", "Full Name", "Role", "Linked Employee"};
        usersTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        usersTable = new JTable(usersTableModel);
        usersTable.setRowHeight(34);
        usersTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        usersTable.setShowVerticalLines(false);
        usersTable.setGridColor(new Color(230, 238, 248));
        usersTable.setSelectionBackground(TABLE_HEADER_BG);
        usersTable.setSelectionForeground(SIDEBAR_BG);
        usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        usersTable.getColumnModel().getColumn(0).setPreferredWidth(42);
        usersTable.getColumnModel().getColumn(0).setMaxWidth(55);

        usersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        usersTable.getTableHeader().setBackground(TABLE_HEADER_BG);
        usersTable.getTableHeader().setForeground(SIDEBAR_BG);
        usersTable.getTableHeader().setPreferredSize(new Dimension(0, 34));

        // تلوين شارة الدور في الجدول
        usersTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String role = value != null ? value.toString().toUpperCase() : "";
                lbl.setForeground("ADMIN".equals(role) ? SIDEBAR_BG : PRIMARY_BLUE);
                return lbl;
            }
        });

        JScrollPane scrollPane = new JScrollPane(usersTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_BLUE));
        scrollPane.getViewport().setBackground(Color.WHITE);
        card.add(scrollPane, BorderLayout.CENTER);

        // شريط أزرار إدارة المستخدمين أسفل الجدول
        JPanel actionsBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        actionsBar.setOpaque(false);

        JButton btnAddUser = new JButton("+ Add User");
        btnAddUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAddUser.setForeground(Color.WHITE);
        btnAddUser.setBackground(PRIMARY_BLUE);
        btnAddUser.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAddUser.setPreferredSize(new Dimension(118, 35));
        btnAddUser.putClientProperty("FlatLaf.style", "arc: 9");
        btnAddUser.addActionListener(e -> showAddUserDialog());

        JButton btnEditRole = new JButton("Change Role");
        btnEditRole.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnEditRole.setForeground(SIDEBAR_BG);
        btnEditRole.setBackground(FIELD_BG);
        btnEditRole.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEditRole.setPreferredSize(new Dimension(122, 35));
        btnEditRole.putClientProperty("FlatLaf.style", "arc: 9; borderColor: #B6CEF0");
        btnEditRole.addActionListener(e -> changeSelectedUserRole());

        JButton btnResetPass = new JButton("Reset Pass");
        btnResetPass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnResetPass.setForeground(SIDEBAR_BG);
        btnResetPass.setBackground(FIELD_BG);
        btnResetPass.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnResetPass.setPreferredSize(new Dimension(112, 35));
        btnResetPass.putClientProperty("FlatLaf.style", "arc: 9; borderColor: #B6CEF0");
        btnResetPass.addActionListener(e -> resetSelectedUserPassword());

        actionsBar.add(btnAddUser);
        actionsBar.add(btnEditRole);
        actionsBar.add(btnResetPass);
        card.add(actionsBar, BorderLayout.SOUTH);

        return card;
    }

    // 2-ب. بطاقة الموظف/المهندس/الفني/المحاسب: الملف الوظيفي وصلاحيات الدور
    private JPanel buildEmployeeSecurityCard() {
        JPanel card = createRoundedCard(new BorderLayout(0, 14), new EmptyBorder(20, 24, 22, 24));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleRow.setOpaque(false);
        titleRow.add(new JLabel(new ShieldUsersIcon(22, 22, PRIMARY_BLUE)));
        JLabel title = new JLabel("Employment & Role Access");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(SIDEBAR_BG);
        titleRow.add(title);
        card.add(titleRow, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtJobTitle = createStyledTextField(false);
        txtPhone = createStyledTextField(false);
        txtHireDate = createStyledTextField(false);

        addFormRow(body, gbc, 0, "Job Title", txtJobTitle);
        addFormRow(body, gbc, 1, "Phone Number", txtPhone);
        addFormRow(body, gbc, 2, "Hire Date", txtHireDate);

        // صندوق يوضح الصلاحيات الممنوحة للدور الحالي
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 4, 4, 4);
        JPanel permBox = new JPanel();
        permBox.setLayout(new BoxLayout(permBox, BoxLayout.Y_AXIS));
        permBox.setBackground(FIELD_BG);
        permBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));

        String role = (LoginForm.currentUserRole != null) ? LoginForm.currentUserRole.toUpperCase() : "USER";
        JLabel permTitle = new JLabel("Active Permissions for Role: " + role);
        permTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        permTitle.setForeground(SIDEBAR_BG);

        JLabel permDesc = new JLabel(getRolePermissionsSummary(role));
        permDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        permDesc.setForeground(TEXT_MUTED);

        permBox.add(permTitle);
        permBox.add(Box.createVerticalStrut(6));
        permBox.add(permDesc);
        body.add(permBox, gbc);

        gbc.gridy = 4; gbc.weighty = 1.0;
        body.add(Box.createGlue(), gbc);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private String getRolePermissionsSummary(String role) {
        return switch (role) {
            case "ENGINEER" -> "<html>• Full access to Projects, Elevators, Maintenance & Spare Parts.<br>• View-only access to Buildings & Clients directory.</html>";
            case "TECHNICIAN" -> "<html>• Full access to Maintenance Visits & Spare Parts usage.<br>• View assigned Elevators and Buildings schedules.</html>";
            case "ACCOUNTANT" -> "<html>• Full access to Invoices, Payments & Financial Analytics.<br>• View-only access to Clients and Projects billing status.</html>";
            default -> "<html>• Full administrative access to all system modules and user accounts.</html>";
        };
    }

    // ==================== القسم السفلي: بطاقة اتصال القاعدة + أزرار الحفظ ====================
    private JPanel buildBottomSection() {
        JPanel bottom = new JPanel(new BorderLayout(20, 0));
        bottom.setOpaque(false);

        JPanel dbCard = createRoundedCard(new BorderLayout(14, 0), new EmptyBorder(14, 20, 14, 20));
        dbCard.setPreferredSize(new Dimension(560, 74));

        JLabel dbIcon = new JLabel(new DatabaseStackIcon(28, 28, PRIMARY_BLUE));
        dbCard.add(dbIcon, BorderLayout.WEST);

        JPanel dbInfo = new JPanel();
        dbInfo.setOpaque(false);
        dbInfo.setLayout(new BoxLayout(dbInfo, BoxLayout.Y_AXIS));

        JLabel dbTitle = new JLabel("Database Connection");
        dbTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        dbTitle.setForeground(SIDEBAR_BG);

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        statusRow.setOpaque(false);

        statusDotPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color dotColor = dbConnected ? SUCCESS_GREEN : ALERT_RED;
                g2.setColor(new Color(dotColor.getRed(), dotColor.getGreen(), dotColor.getBlue(), 45));
                g2.fillOval(0, 0, 18, 18);
                g2.setColor(dotColor);
                g2.fillOval(4, 4, 10, 10);
                g2.dispose();
            }
        };
        statusDotPanel.setOpaque(false);
        statusDotPanel.setPreferredSize(new Dimension(18, 18));

        lblDbStatusText = new JLabel("Checking connection...");
        lblDbStatusText.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDbStatusText.setForeground(SIDEBAR_BG);

        statusRow.add(statusDotPanel);
        statusRow.add(lblDbStatusText);

        dbInfo.add(dbTitle);
        dbInfo.add(statusRow);
        dbCard.add(dbInfo, BorderLayout.CENTER);

        JButton btnTestDb = new JButton("Test");
        btnTestDb.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnTestDb.setForeground(PRIMARY_BLUE);
        btnTestDb.setBackground(FIELD_BG);
        btnTestDb.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTestDb.putClientProperty("FlatLaf.style", "arc: 8");
        btnTestDb.addActionListener(e -> {
            checkDatabaseStatus();
            JOptionPane.showMessageDialog(this,
                    dbConnected ? "PostgreSQL connection to Elevator_System_DB is active!" : "Unable to connect to Elevator_System_DB.",
                    "Database Status",
                    dbConnected ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        });
        dbCard.add(btnTestDb, BorderLayout.EAST);

        // أزرار Save Profile و Reload على اليمين
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 16));
        actions.setOpaque(false);

        JButton btnSave = new JButton("Save Profile", new FloppySaveIcon(16, 16, Color.WHITE));
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSave.setForeground(Color.WHITE);
        btnSave.setBackground(SIDEBAR_BG);
        btnSave.setIconTextGap(8);
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.setPreferredSize(new Dimension(145, 42));
        btnSave.putClientProperty("FlatLaf.style", "arc: 10");
        btnSave.addActionListener(e -> saveProfileChanges());

        JButton btnReload = new JButton("Reload", new CloseCrossIcon(14, 14, SIDEBAR_BG));
        btnReload.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnReload.setForeground(SIDEBAR_BG);
        btnReload.setBackground(Color.WHITE);
        btnReload.setIconTextGap(8);
        btnReload.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReload.setPreferredSize(new Dimension(118, 42));
        btnReload.putClientProperty("FlatLaf.style", "arc: 10; borderColor: #CEDDF0");
        btnReload.addActionListener(e -> loadAllData());

        actions.add(btnSave);
        actions.add(btnReload);

        bottom.add(dbCard, BorderLayout.WEST);
        bottom.add(actions, BorderLayout.EAST);
        return bottom;
    }

    // ==================== تحميل وحفظ البيانات من PostgreSQL ====================
    private void loadAllData() {
        loadUserAccountData();
        if (isAdminRole()) {
            loadAllSystemUsers();
        }
        checkDatabaseStatus();
    }

    private void loadUserAccountData() {
        String loggedName = LoginForm.currentLoggedInUser;
        String loggedRole = (LoginForm.currentUserRole != null) ? LoginForm.currentUserRole.toUpperCase() : "ADMIN";
        lblRoleBadge.setText(" " + loggedRole + " ");

        Connection conn = getActiveConnection();
        if (conn == null) {
            txtUsername.setText("admin");
            txtFullName.setText(loggedName != null ? loggedName : "Mahmoud Hassan");
            txtEmail.setText("admin@elevator.com");
            return;
        }

        String sql = """
            SELECT u.Username, u.FullName, u.Role,
                   COALESCE(e.Email, LOWER(u.Username) || '@elevator.com') AS Email,
                   COALESCE(e.JobTitle, u.Role) AS JobTitle,
                   COALESCE(e.Phone, '-') AS Phone,
                   COALESCE(CAST(e.HireDate AS VARCHAR), '-') AS HireDate
            FROM Users u
            LEFT JOIN Employees e ON u.EmployeeID = e.EmployeeID
            WHERE u.FullName = ? OR u.Username = ?
            LIMIT 1
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String lookup = (loggedName != null) ? loggedName : "admin";
            ps.setString(1, lookup);
            ps.setString(2, lookup);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtUsername.setText(rs.getString("Username"));
                    txtFullName.setText(rs.getString("FullName"));
                    txtEmail.setText(rs.getString("Email"));
                    lblRoleBadge.setText(" " + rs.getString("Role").toUpperCase() + " ");

                    if (txtJobTitle != null) txtJobTitle.setText(rs.getString("JobTitle"));
                    if (txtPhone != null) txtPhone.setText(rs.getString("Phone"));
                    if (txtHireDate != null) txtHireDate.setText(rs.getString("HireDate"));
                    return;
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        txtUsername.setText("admin");
        txtFullName.setText(loggedName != null ? loggedName : "Mahmoud Hassan");
        txtEmail.setText("admin@elevator.com");
    }

    private void loadAllSystemUsers() {
        if (usersTableModel == null) return;
        usersTableModel.setRowCount(0);

        Connection conn = getActiveConnection();
        if (conn == null) return;

        String sql = """
            SELECT u.UserID, u.Username, u.FullName, u.Role,
                   COALESCE(e.FirstName || ' ' || e.LastName, 'System Account') AS EmpName
            FROM Users u
            LEFT JOIN Employees e ON u.EmployeeID = e.EmployeeID
            ORDER BY u.UserID ASC
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usersTableModel.addRow(new Object[]{
                    rs.getInt("UserID"),
                    rs.getString("Username"),
                    rs.getString("FullName"),
                    rs.getString("Role"),
                    rs.getString("EmpName")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void checkDatabaseStatus() {
        Connection conn = getActiveConnection();
        try {
            dbConnected = (conn != null && !conn.isClosed() && conn.isValid(2));
        } catch (SQLException e) {
            dbConnected = false;
        }
        lblDbStatusText.setText(dbConnected
                ? "Connected to: Elevator_System_DB"
                : "Disconnected from: Elevator_System_DB");
        statusDotPanel.repaint();
    }

    private void saveProfileChanges() {
        String newFullName = txtFullName.getText().trim();
        if (newFullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name cannot be empty.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection conn = getActiveConnection();
        if (conn != null && !txtUsername.getText().trim().isEmpty()) {
            String sql = "UPDATE Users SET FullName = ? WHERE Username = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, newFullName);
                ps.setString(2, txtUsername.getText().trim());
                ps.executeUpdate();
                LoginForm.currentLoggedInUser = newFullName;
                if (isAdminRole()) loadAllSystemUsers();
                JOptionPane.showMessageDialog(this, "Profile updated successfully in database!", "Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error updating profile: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ==================== عمليات المدير على حسابات المستخدمين ====================
    private void showAddUserDialog() {
        Connection conn = getActiveConnection();
        if (conn == null) return;

        JDialog dlg = new JDialog(this, "Create New System User", true);
        dlg.setSize(430, 340);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(18, 22, 18, 22));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtNewUser = new JTextField();
        JTextField txtNewFull = new JTextField();
        JPasswordField txtNewPass = new JPasswordField();
        JComboBox<String> cmbRole = new JComboBox<>(new String[]{"ADMIN", "ENGINEER", "TECHNICIAN", "ACCOUNTANT"});
        JComboBox<EmployeeItem> cmbEmp = new JComboBox<>();
        cmbEmp.addItem(new EmployeeItem(null, "-- No Linked Employee --"));

        try (PreparedStatement ps = conn.prepareStatement("SELECT EmployeeID, FirstName, LastName, JobTitle FROM Employees ORDER BY FirstName");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cmbEmp.addItem(new EmployeeItem(
                        rs.getInt("EmployeeID"),
                        rs.getString("FirstName") + " " + rs.getString("LastName") + " (" + rs.getString("JobTitle") + ")"
                ));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        addFormRow(panel, gbc, 0, "Username", txtNewUser);
        addFormRow(panel, gbc, 1, "Full Name", txtNewFull);
        addFormRow(panel, gbc, 2, "Password", txtNewPass);
        addFormRow(panel, gbc, 3, "Access Role", cmbRole);
        addFormRow(panel, gbc, 4, "Link Employee", cmbEmp);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        btnRow.setOpaque(false);
        JButton btnCancel = new JButton("Cancel");
        btnCancel.addActionListener(e -> dlg.dispose());

        JButton btnCreate = new JButton("Create Account");
        btnCreate.setBackground(PRIMARY_BLUE);
        btnCreate.setForeground(Color.WHITE);
        btnCreate.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCreate.addActionListener(e -> {
            String u = txtNewUser.getText().trim();
            String f = txtNewFull.getText().trim();
            String p = new String(txtNewPass.getPassword()).trim();
            String r = String.valueOf(cmbRole.getSelectedItem());
            EmployeeItem emp = (EmployeeItem) cmbEmp.getSelectedItem();

            if (u.isEmpty() || f.isEmpty() || p.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Username, Full Name, and Password are required.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String insertSql = "INSERT INTO Users (Username, Password, FullName, Role, EmployeeID) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, u);
                ps.setString(2, p);
                ps.setString(3, f);
                ps.setString(4, r);
                if (emp != null && emp.id != null) ps.setInt(5, emp.id);
                else ps.setNull(5, Types.INTEGER);

                ps.executeUpdate();
                loadAllSystemUsers();
                JOptionPane.showMessageDialog(dlg, "User '" + u + "' created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dlg, "Error creating user: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRow.add(btnCancel);
        btnRow.add(btnCreate);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        panel.add(btnRow, gbc);

        dlg.setContentPane(panel);
        dlg.setVisible(true);
    }

    private void changeSelectedUserRole() {
        int row = usersTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user from the table first.", "Select User", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (int) usersTableModel.getValueAt(row, 0);
        String username = usersTableModel.getValueAt(row, 1).toString();
        String currentRole = usersTableModel.getValueAt(row, 3).toString();

        String[] roles = {"ADMIN", "ENGINEER", "TECHNICIAN", "ACCOUNTANT"};
        String chosenRole = (String) JOptionPane.showInputDialog(
                this,
                "Select new access role for user '" + username + "':",
                "Change User Role",
                JOptionPane.QUESTION_MESSAGE,
                null,
                roles,
                currentRole
        );

        if (chosenRole != null && !chosenRole.equalsIgnoreCase(currentRole)) {
            Connection conn = getActiveConnection();
            if (conn == null) return;
            try (PreparedStatement ps = conn.prepareStatement("UPDATE Users SET Role = ? WHERE UserID = ?")) {
                ps.setString(1, chosenRole);
                ps.setInt(2, userId);
                ps.executeUpdate();
                loadAllSystemUsers();
                JOptionPane.showMessageDialog(this, "Role updated to " + chosenRole + " for '" + username + "'.", "Role Updated", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error updating role: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetSelectedUserPassword() {
        int row = usersTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user from the table first.", "Select User", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (int) usersTableModel.getValueAt(row, 0);
        String username = usersTableModel.getValueAt(row, 1).toString();

        JPasswordField pf = new JPasswordField();
        int ok = JOptionPane.showConfirmDialog(this, pf, "Enter new password for '" + username + "':", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok == JOptionPane.OK_OPTION) {
            String newPass = new String(pf.getPassword()).trim();
            if (newPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Password cannot be empty.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Connection conn = getActiveConnection();
            if (conn == null) return;
            try (PreparedStatement ps = conn.prepareStatement("UPDATE Users SET Password = ? WHERE UserID = ?")) {
                ps.setString(1, newPass);
                ps.setInt(2, userId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Password has been reset for '" + username + "'.", "Password Reset", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error resetting password: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showChangePasswordDialog() {
        JDialog dlg = new JDialog(this, "Change My Password", true);
        dlg.setSize(400, 275);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(18, 22, 18, 22));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPasswordField txtCurrent = new JPasswordField();
        JPasswordField txtNew = new JPasswordField();
        JPasswordField txtConfirm = new JPasswordField();
        txtCurrent.putClientProperty("FlatLaf.style", "arc: 8; showRevealButton: true");
        txtNew.putClientProperty("FlatLaf.style", "arc: 8; showRevealButton: true");
        txtConfirm.putClientProperty("FlatLaf.style", "arc: 8; showRevealButton: true");

        addFormRow(panel, gbc, 0, "Current Password", txtCurrent);
        addFormRow(panel, gbc, 1, "New Password", txtNew);
        addFormRow(panel, gbc, 2, "Confirm Password", txtConfirm);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        btnRow.setOpaque(false);

        JButton btnUpdate = new JButton("Update Password");
        btnUpdate.setBackground(PRIMARY_BLUE);
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnUpdate.putClientProperty("FlatLaf.style", "arc: 8");

        JButton btnClose = new JButton("Cancel");
        btnClose.putClientProperty("FlatLaf.style", "arc: 8");
        btnClose.addActionListener(e -> dlg.dispose());

        btnUpdate.addActionListener(e -> {
            String cur = new String(txtCurrent.getPassword());
            String nw = new String(txtNew.getPassword());
            String cnf = new String(txtConfirm.getPassword());

            if (cur.isEmpty() || nw.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Please fill all password fields.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!nw.equals(cnf)) {
                JOptionPane.showMessageDialog(dlg, "New password and confirmation do not match.", "Mismatch", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Connection conn = getActiveConnection();
            if (conn == null) return;

            String checkSql = "SELECT Password FROM Users WHERE Username = ?";
            String updateSql = "UPDATE Users SET Password = ? WHERE Username = ?";
            try (PreparedStatement psCheck = conn.prepareStatement(checkSql)) {
                psCheck.setString(1, txtUsername.getText().trim());
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getString("Password").equals(cur)) {
                        try (PreparedStatement psUpd = conn.prepareStatement(updateSql)) {
                            psUpd.setString(1, nw);
                            psUpd.setString(2, txtUsername.getText().trim());
                            psUpd.executeUpdate();
                            JOptionPane.showMessageDialog(dlg, "Password updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            dlg.dispose();
                        }
                    } else {
                        JOptionPane.showMessageDialog(dlg, "Current password is incorrect.", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dlg, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRow.add(btnClose);
        btnRow.add(btnUpdate);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(btnRow, gbc);

        dlg.setContentPane(panel);
        dlg.setVisible(true);
    }

    // ==================== أدوات مساعدة للتصميم ====================
    private static class EmployeeItem {
        final Integer id;
        final String label;
        EmployeeItem(Integer id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    private JTextField createStyledTextField(boolean editable) {
        JTextField tf = new JTextField();
        tf.setEditable(editable);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setForeground(SIDEBAR_BG);
        tf.setBackground(editable ? Color.WHITE : FIELD_BG);
        tf.setPreferredSize(new Dimension(200, 36));
        tf.putClientProperty("FlatLaf.style", "arc: 10; borderColor: #CEDDF0");
        return tf;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35; gbc.gridwidth = 1;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(SIDEBAR_BG);
        panel.add(lbl, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        panel.add(field, gbc);
    }

    private JPanel createRoundedCard(LayoutManager layout, EmptyBorder padding) {
        JPanel card = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(BORDER_BLUE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(padding);
        return card;
    }

    private Connection getActiveConnection() {
        try {
            if (this.connection != null && !this.connection.isClosed()) {
                return this.connection;
            }
            return DBConnection.getConnection();
        } catch (SQLException e) {
            return null;
        }
    }

    private static void drawGearShape(Graphics2D g2, int cx, int cy, int outerR, int teeth) {
        int innerR = (int) (outerR * 0.74);
        int holeR = (int) (outerR * 0.36);
        Area gear = new Area(new Ellipse2D.Double(cx - innerR, cy - innerR, innerR * 2, innerR * 2));
        for (int i = 0; i < teeth; i++) {
            double angle = Math.toRadians(i * (360.0 / teeth));
            AffineTransform at = AffineTransform.getTranslateInstance(cx, cy);
            at.rotate(angle);
            Shape tooth = at.createTransformedShape(new RoundRectangle2D.Double(-outerR * 0.16, -outerR, outerR * 0.32, outerR * 0.4, 3, 3));
            gear.add(new Area(tooth));
        }
        gear.subtract(new Area(new Ellipse2D.Double(cx - holeR, cy - holeR, holeR * 2, holeR * 2)));
        g2.fill(gear);
    }

    // ==================== الأيقونات المتجهة المصمتة (Graphics2D Crisp Icons) ====================
    private static class GearIcon implements Icon {
        private final int w, h;
        private final Color color;
        GearIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            drawGearShape(g2, x + w / 2, y + h / 2, Math.min(w, h) / 2 - 1, 8);
            g2.dispose();
        }
    }

    private static class UserBadgeIcon implements Icon {
        private final int w, h;
        private final Color color;
        UserBadgeIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x + 6, y + 2, 8, 8);
            g2.fillArc(x + 2, y + 11, 16, 12, 0, 180);
            g2.dispose();
        }
    }

    private static class ShieldUsersIcon implements Icon {
        private final int w, h;
        private final Color color;
        ShieldUsersIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            GeneralPath shield = new GeneralPath();
            shield.moveTo(x + w / 2.0, y + 1);
            shield.lineTo(x + w - 2, y + 5);
            shield.lineTo(x + w - 2, y + h * 0.55);
            shield.quadTo(x + w - 2, y + h - 3, x + w / 2.0, y + h - 1);
            shield.quadTo(x + 2, y + h - 3, x + 2, y + h * 0.55);
            shield.lineTo(x + 2, y + 5);
            shield.closePath();
            g2.fill(shield);

            g2.setColor(Color.WHITE);
            g2.fillOval(x + w / 2 - 3, y + 6, 6, 6);
            g2.fillArc(x + w / 2 - 6, y + 13, 12, 7, 0, 180);
            g2.dispose();
        }
    }

    private static class UserAvatarCircleIcon implements Icon {
        private final int w, h;
        UserAvatarCircleIcon(int w, int h) { this.w = w; this.h = h; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(214, 231, 252));
            g2.fillOval(x + 2, y + 2, w - 4, h - 4);
            g2.setColor(new Color(176, 206, 244));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(x + 2, y + 2, w - 4, h - 4);

            g2.setColor(SIDEBAR_BG);
            int headR = w / 4;
            g2.fillOval(x + (w - headR) / 2, y + h / 4, headR, headR);

            Shape clip = new Ellipse2D.Double(x + 3, y + 3, w - 6, h - 6);
            g2.setClip(clip);
            g2.fillArc(x + w / 5, y + (int) (h * 0.56), (int) (w * 0.6), (int) (h * 0.5), 0, 180);
            g2.dispose();
        }
    }

    private static class PadlockIcon implements Icon {
        private final int w, h;
        private final Color color;
        PadlockIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawArc(x + 4, y + 1, w - 8, h / 2, 0, 180);
            g2.fillRoundRect(x + 2, y + h / 2 - 1, w - 4, h / 2, 3, 3);
            g2.dispose();
        }
    }

    private static class DatabaseStackIcon implements Icon {
        private final int w, h;
        private final Color color;
        DatabaseStackIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillRoundRect(x + 4, y + 4, w - 8, h - 8, 4, 4);
            g2.setColor(Color.WHITE);
            g2.drawLine(x + 4, y + h / 3 + 1, x + w - 4, y + h / 3 + 1);
            g2.drawLine(x + 4, y + (2 * h) / 3, x + w - 4, y + (2 * h) / 3);
            g2.dispose();
        }
    }

    private static class FloppySaveIcon implements Icon {
        private final int w, h;
        private final Color color;
        FloppySaveIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillRoundRect(x + 2, y + 2, w - 4, h - 4, 3, 3);
            g2.setColor(SIDEBAR_BG);
            g2.fillRect(x + 5, y + 2, w - 10, 5);
            g2.fillRect(x + 5, y + h - 7, w - 10, 5);
            g2.dispose();
        }
    }

    private static class CloseCrossIcon implements Icon {
        private final int w, h;
        private final Color color;
        CloseCrossIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 3, y + 3, x + w - 3, y + h - 3);
            g2.drawLine(x + w - 3, y + 3, x + 3, y + h - 3);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new SettingsForm().setVisible(true));
    }
}