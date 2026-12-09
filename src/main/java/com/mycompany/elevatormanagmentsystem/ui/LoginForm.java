package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.GeneralPath;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginForm extends JFrame {

    private final Connection connection;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnToggleEye;
    private boolean passwordVisible = false;

    // 3 درجات أزرق مطابقة لباقي واجهات النظام
    private static final Color SIDEBAR_BG = new Color(18, 63, 119);
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);
    private static final Color SKY_ACCENT = new Color(66, 133, 214);
    private static final Color CONTENT_BG = new Color(240, 245, 252);
    private static final Color TABLE_HEADER_BG = new Color(226, 236, 249);
    private static final Color BORDER_BLUE = new Color(206, 221, 240);

    // متغيرات الجلسة العامة لحفظ بيانات المستخدم المسجل دخوله وصلاحياته
    public static String currentLoggedInUser = "Administrator";
    public static String currentUsername = "admin";
    public static String currentUserRole = "ADMIN";
    public static Integer currentEmployeeId = null;

    public LoginForm() {
        this(getDefaultConnection());
    }

    private static Connection getDefaultConnection() {
        try {
            return DBConnection.getConnection();
        } catch (SQLException e) {
            return null;
        }
    }

    public LoginForm(Connection connection) {
        this.connection = connection;

        setTitle("Elevator Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 560);
        setMinimumSize(new Dimension(900, 520));
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // 1. الخلفية اليمنى الفاتحة المتدرجة
                GradientPaint rightBg = new GradientPaint(w * 0.45f, 0, Color.WHITE, w, h, CONTENT_BG);
                g2.setPaint(rightBg);
                g2.fillRect(0, 0, w, h);

                // 2. رسم لوحة المصعد الزجاجي الحديثة على اليسار مع القص المائل
                int splitTop = (int) (w * 0.50);
                int splitBottom = (int) (w * 0.41);

                GeneralPath leftClip = new GeneralPath();
                leftClip.moveTo(0, 0);
                leftClip.lineTo(splitTop, 0);
                leftClip.lineTo(splitBottom, h);
                leftClip.lineTo(0, h);
                leftClip.closePath();

                Shape oldClip = g2.getClip();
                g2.setClip(leftClip);
                paintModernElevatorScene(g2, splitTop, h);
                g2.setClip(oldClip);

                // 3. الشريط المائل المتدرج الفاصل بين الصورتين
                GeneralPath diagonalRibbon = new GeneralPath();
                diagonalRibbon.moveTo(splitTop - 8, 0);
                diagonalRibbon.lineTo(splitTop + 34, 0);
                diagonalRibbon.lineTo(splitBottom + 34, h);
                diagonalRibbon.lineTo(splitBottom - 8, h);
                diagonalRibbon.closePath();

                GradientPaint ribbonGrad = new GradientPaint(splitTop, 0, PRIMARY_BLUE, splitBottom, h, SKY_ACCENT);
                g2.setPaint(ribbonGrad);
                g2.fill(diagonalRibbon);

                // 4. الموجات الزرقاء الانسيابية في أسفل الشاشة
                GeneralPath bottomWaveBack = new GeneralPath();
                bottomWaveBack.moveTo(0, h - 75);
                bottomWaveBack.quadTo(w * 0.25, h - 10, w * 0.55, h - 22);
                bottomWaveBack.quadTo(w * 0.82, h - 32, w, h - 95);
                bottomWaveBack.lineTo(w, h);
                bottomWaveBack.lineTo(0, h);
                bottomWaveBack.closePath();
                g2.setColor(SKY_ACCENT);
                g2.fill(bottomWaveBack);

                GeneralPath bottomWaveFront = new GeneralPath();
                bottomWaveFront.moveTo(0, h - 55);
                bottomWaveFront.quadTo(w * 0.30, h + 5, w * 0.62, h - 15);
                bottomWaveFront.quadTo(w * 0.86, h - 28, w, h - 68);
                bottomWaveFront.lineTo(w, h);
                bottomWaveFront.lineTo(0, h);
                bottomWaveFront.closePath();
                g2.setColor(SIDEBAR_BG);
                g2.fill(bottomWaveFront);

                g2.dispose();
            }
        };
        setContentPane(root);

        // الحاوية اليمنى لنموذج تسجيل الدخول
        JPanel rightContainer = new JPanel(new GridBagLayout());
        rightContainer.setOpaque(false);
        rightContainer.setPreferredSize(new Dimension(510, 0));
        rightContainer.setBorder(new EmptyBorder(20, 35, 45, 45));

        JPanel formStack = new JPanel();
        formStack.setOpaque(false);
        formStack.setLayout(new BoxLayout(formStack, BoxLayout.Y_AXIS));
        formStack.setPreferredSize(new Dimension(360, 400));

        // 1. شعار المبنى العلوي (مطابق لشعار SidebarPanel)
        JLabel logoLbl = new JLabel(new BrandBuildingLogoIcon(66, 66, SIDEBAR_BG, SKY_ACCENT));
        logoLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 2. العنوان الرئيسي والفرعي
        JLabel titleLbl = new JLabel("Elevator Management System");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(SIDEBAR_BG);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLbl = new JLabel("Please sign in to continue");
        subLbl.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        subLbl.setForeground(PRIMARY_BLUE);
        subLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 3. حقل اسم المستخدم
        txtUsername = new JTextField();
        txtUsername.putClientProperty("JTextField.placeholderText", "Username");
        JPanel userBox = createInputBox(new UserAvatarIcon(17, 17, SIDEBAR_BG), txtUsername, null);

        // 4. حقل كلمة المرور مع زر العين لإظهار/إخفاء الكلمة
        txtPassword = new JPasswordField();
        txtPassword.setEchoChar('•');
        txtPassword.putClientProperty("JTextField.placeholderText", "Password");

        btnToggleEye = new JButton(new EyeToggleIcon(18, 18, new Color(110, 130, 160), false));
        btnToggleEye.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 4));
        btnToggleEye.setContentAreaFilled(false);
        btnToggleEye.setFocusPainted(false);
        btnToggleEye.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnToggleEye.setToolTipText("Show / Hide Password");
        btnToggleEye.addActionListener(e -> togglePasswordVisibility());

        JPanel passBox = createInputBox(new PadlockIcon(17, 17, SIDEBAR_BG), txtPassword, btnToggleEye);

        // دعم الضغط على Enter لتسجيل الدخول مباشرة
        KeyAdapter enterListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleSignIn();
                }
            }
        };
        txtUsername.addKeyListener(enterListener);
        txtPassword.addKeyListener(enterListener);

        // 5. زر Sign In الرئيسي
        JButton btnSignIn = new JButton("Sign In", new SignInArrowIcon(17, 17, Color.WHITE, SIDEBAR_BG));
        btnSignIn.setIconTextGap(10);
        btnSignIn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSignIn.setBackground(SIDEBAR_BG);
        btnSignIn.setForeground(Color.WHITE);
        btnSignIn.setFocusPainted(false);
        btnSignIn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSignIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnSignIn.setPreferredSize(new Dimension(360, 44));
        btnSignIn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSignIn.putClientProperty("FlatLaf.style", "arc: 10");
        btnSignIn.addActionListener(e -> handleSignIn());

        // 6. الفاصل الأفقي مع كلمة "or"
        JPanel orDivider = buildOrDivider();

        // 7. زر Exit الثانوي
        JButton btnExit = new JButton("Exit", new ExitDoorIcon(16, 16, SIDEBAR_BG));
        btnExit.setIconTextGap(8);
        btnExit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnExit.setBackground(TABLE_HEADER_BG);
        btnExit.setForeground(SIDEBAR_BG);
        btnExit.setFocusPainted(false);
        btnExit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExit.setMaximumSize(new Dimension(120, 38));
        btnExit.setPreferredSize(new Dimension(120, 38));
        btnExit.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnExit.putClientProperty("FlatLaf.style", "arc: 10; borderColor: #CEDDF0");
        btnExit.addActionListener(e -> System.exit(0));

        // تجميع العناصر
        formStack.add(logoLbl);
        formStack.add(Box.createVerticalStrut(10));
        formStack.add(titleLbl);
        formStack.add(Box.createVerticalStrut(4));
        formStack.add(subLbl);
        formStack.add(Box.createVerticalStrut(24));
        formStack.add(userBox);
        formStack.add(Box.createVerticalStrut(14));
        formStack.add(passBox);
        formStack.add(Box.createVerticalStrut(20));
        formStack.add(btnSignIn);
        formStack.add(Box.createVerticalStrut(14));
        formStack.add(orDivider);
        formStack.add(Box.createVerticalStrut(12));
        formStack.add(btnExit);

        rightContainer.add(formStack);
        root.add(rightContainer, BorderLayout.EAST);
    }

    private JPanel createInputBox(Icon leftIcon, JTextField field, JComponent rightComp) {
        JPanel box = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(BORDER_BLUE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        box.setOpaque(false);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        box.setPreferredSize(new Dimension(360, 44));
        box.setBorder(new EmptyBorder(6, 12, 6, 10));
        box.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel iconWrap = new JPanel(new BorderLayout(10, 0));
        iconWrap.setOpaque(false);
        JLabel lblIcon = new JLabel(leftIcon);
        JSeparator vSep = new JSeparator(SwingConstants.VERTICAL);
        vSep.setForeground(BORDER_BLUE);
        vSep.setPreferredSize(new Dimension(1, 22));
        iconWrap.add(lblIcon, BorderLayout.CENTER);
        iconWrap.add(vSep, BorderLayout.EAST);

        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(SIDEBAR_BG);
        field.setOpaque(false);
        field.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));

        box.add(iconWrap, BorderLayout.WEST);
        box.add(field, BorderLayout.CENTER);
        if (rightComp != null) {
            box.add(rightComp, BorderLayout.EAST);
        }
        return box;
    }

    private JPanel buildOrDivider() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JSeparator leftLine = new JSeparator();
        leftLine.setForeground(BORDER_BLUE);
        panel.add(leftLine, gbc);

        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        JLabel orLbl = new JLabel("  or  ");
        orLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        orLbl.setForeground(new Color(120, 140, 165));
        panel.add(orLbl, gbc);

        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JSeparator rightLine = new JSeparator();
        rightLine.setForeground(BORDER_BLUE);
        panel.add(rightLine, gbc);

        return panel;
    }

    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        if (passwordVisible) {
            txtPassword.setEchoChar((char) 0);
        } else {
            txtPassword.setEchoChar('•');
        }
        btnToggleEye.setIcon(new EyeToggleIcon(18, 18, passwordVisible ? PRIMARY_BLUE : new Color(110, 130, 160), passwordVisible));
    }

    // ==================== منطق التحقق من الدخول والانتقال ====================
    private void handleSignIn() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both Username and Password.",
                    "Missing Credentials", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (authenticateUser(username, password)) {
            openDashboard();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid username or password.",
                    "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocus();
        }
    }
private boolean authenticateUser(String username, String password) {
        Connection activeConn = getActiveConnection();
        if (activeConn == null) {
            JOptionPane.showMessageDialog(this,
                    "Database connection failed! Check DBConnection.java settings.",
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        String sql = "SELECT Username, FullName, Role, EmployeeID FROM Users WHERE LOWER(Username) = LOWER(?) AND Password = ?";
        try (PreparedStatement ps = activeConn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    currentUsername = rs.getString("Username");
                    String fullName = rs.getString("FullName");
                    currentLoggedInUser = (fullName != null && !fullName.isBlank()) ? fullName : capitalizeName(username);
                    currentUserRole = rs.getString("Role");
                    int empId = rs.getInt("EmployeeID");
                    currentEmployeeId = rs.wasNull() ? null : empId;
                    return true;
                }
                return false;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Database Query Error:\n" + ex.getMessage(),
                    "SQL Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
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

    private void openDashboard() {
        Connection activeConn = getActiveConnection();
        try {
            Class<?> dashClass = Class.forName("com.mycompany.elevatormanagmentsystem.ui.DashboardForm");
            JFrame dashFrame = (JFrame) dashClass.getConstructor(Connection.class).newInstance(activeConn);
            dashFrame.setVisible(true);
            this.dispose();
        } catch (Exception ex) {
            // فتح الشاشة الافتتاحية المناسبة للدور مؤقتاً لحين إنشاء DashboardForm
            JFrame fallback = "TECHNICIAN".equalsIgnoreCase(currentUserRole)
                    ? new MaintenanceVisitForm(activeConn)
                    : new BuildingsForm(activeConn);
            fallback.setVisible(true);
            this.dispose();
        }
    }

    private String capitalizeName(String name) {
        if (name == null || name.isEmpty()) return "Administrator";
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    // ==================== رسم المشهد المعماري للمصعد الزجاجي (Graphics2D) ====================
    private void paintModernElevatorScene(Graphics2D g2, int areaW, int h) {
        GradientPaint skyGrad = new GradientPaint(0, 0, SIDEBAR_BG, areaW, h, new Color(195, 220, 248));
        g2.setPaint(skyGrad);
        g2.fillRect(0, 0, areaW, h);

        g2.setColor(new Color(36, 99, 175, 55));
        g2.fillRect(320, 180, 45, 280);
        g2.fillRect(372, 220, 38, 240);
        g2.fillRect(285, 250, 30, 210);

        g2.setColor(new Color(255, 255, 255, 45));
        g2.setStroke(new BasicStroke(1.2f));
        for (int gx = 20; gx < areaW; gx += 46) {
            g2.drawLine(gx, 0, gx, h);
        }
        for (int gy = 30; gy < h; gy += 52) {
            g2.drawLine(0, gy, areaW, gy);
        }

        GradientPaint floorGrad = new GradientPaint(0, h - 140, new Color(215, 232, 252), 0, h, Color.WHITE);
        g2.setPaint(floorGrad);
        g2.fillRect(0, h - 140, areaW, 140);

        int shaftX = 95;
        int shaftY = 30;
        int shaftW = 195;
        int shaftH = h - 145;

        g2.setColor(new Color(18, 63, 119, 35));
        g2.fillRoundRect(shaftX - 8, shaftY, shaftW + 16, shaftH + 6, 8, 8);

        GradientPaint cabinFrame = new GradientPaint(shaftX, shaftY, new Color(220, 234, 250), shaftX + shaftW, shaftY, new Color(130, 168, 214));
        g2.setPaint(cabinFrame);
        g2.fillRect(shaftX, shaftY + 75, shaftW, shaftH - 75);

        int cabX = shaftX + 22;
        int cabY = shaftY + 95;
        int cabW = shaftW - 44;
        int cabH = shaftH - 95;

        GradientPaint cabInterior = new GradientPaint(cabX, cabY, new Color(245, 250, 255), cabX, cabY + cabH, new Color(165, 200, 240));
        g2.setPaint(cabInterior);
        g2.fillRect(cabX, cabY, cabW, cabH);

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(cabX + 20, cabY + 8, cabW - 40, 10, 4, 4);

        g2.setColor(SIDEBAR_BG);
        g2.setStroke(new BasicStroke(2.2f));
        g2.drawRect(cabX, cabY, cabW, cabH);
        g2.drawLine(cabX + cabW / 2, cabY, cabX + cabW / 2, cabY + cabH);

        g2.setColor(new Color(255, 255, 255, 95));
        Polygon glare = new Polygon(
                new int[]{cabX + 12, cabX + 42, cabX + 22, cabX + 8},
                new int[]{cabY + 25, cabY + 25, cabY + cabH - 15, cabY + cabH - 15},
                4
        );
        g2.fill(glare);

        g2.setColor(new Color(36, 99, 175, 28));
        g2.fillRect(cabX, h - 138, cabW, 70);
    }

    // ==================== الأيقونات المتجهة المصمتة ====================

    private static class BrandBuildingLogoIcon implements Icon {
        private final int w, h;
        private final Color darkBlue, accentBlue;

        BrandBuildingLogoIcon(int w, int h, Color darkBlue, Color accentBlue) {
            this.w = w;
            this.h = h;
            this.darkBlue = darkBlue;
            this.accentBlue = accentBlue;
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
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int bottomY = y + h - 4;
            int gap = 3;

            int sideW = 14;
            int sideH = 44;
            int centerW = 24;
            int centerH = 54;

            int totalW = sideW + gap + centerW + gap + sideW;
            int startX = x + (w - totalW) / 2;

            int leftX = startX;
            int leftY = bottomY - sideH;
            g2.setColor(darkBlue);
            g2.fillRoundRect(leftX, leftY, sideW, sideH, 3, 3);

            g2.setColor(Color.WHITE);
            for (int row = 0; row < 3; row++) {
                g2.fillRect(leftX + 5, leftY + 8 + (row * 12), 4, 5);
            }

            int centerX = leftX + sideW + gap;
            int centerY = bottomY - centerH;
            g2.setColor(darkBlue);
            g2.fillRoundRect(centerX, centerY, centerW, centerH, 4, 4);

            g2.setColor(Color.WHITE);
            for (int row = 0; row < 4; row++) {
                int wy = centerY + 7 + (row * 9);
                g2.fillRect(centerX + 5, wy, 5, 5);
                g2.fillRect(centerX + 14, wy, 5, 5);
            }

            g2.fillRect(centerX + 8, bottomY - 11, 8, 11);

            int rightX = centerX + centerW + gap;
            int rightY = bottomY - sideH;
            g2.setColor(darkBlue);
            g2.fillRoundRect(rightX, rightY, sideW, sideH, 3, 3);

            g2.setColor(Color.WHITE);
            for (int row = 0; row < 3; row++) {
                g2.fillRect(rightX + 5, rightY + 8 + (row * 12), 4, 5);
            }

            g2.dispose();
        }
    }

    private static class UserAvatarIcon implements Icon {
        private final int w, h;
        private final Color color;

        UserAvatarIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x + 4, y + 1, 9, 9);
            g2.fillArc(x + 1, y + 10, 15, 11, 0, 180);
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
            g2.setStroke(new BasicStroke(2.0f));
            g2.drawArc(x + 4, y + 1, 9, 9, 0, 180);
            g2.fillRoundRect(x + 2, y + 7, 13, 9, 3, 3);
            g2.dispose();
        }
    }

    private static class EyeToggleIcon implements Icon {
        private final int w, h;
        private final Color color;
        private final boolean open;

        EyeToggleIcon(int w, int h, Color color, boolean open) {
            this.w = w; this.h = h; this.color = color; this.open = open;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(x + 1, y + 4, w - 2, 10, 0, 180);
            g2.drawArc(x + 1, y + 4, w - 2, 10, 180, 180);
            g2.fillOval(x + w / 2 - 2, y + h / 2 - 2, 5, 5);
            if (!open) {
                g2.drawLine(x + 3, y + h - 3, x + w - 3, y + 3);
            }
            g2.dispose();
        }
    }

    private static class SignInArrowIcon implements Icon {
        private final int w, h;
        private final Color fg, cut;

        SignInArrowIcon(int w, int h, Color fg, Color cut) {
            this.w = w; this.h = h; this.fg = fg; this.cut = cut;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fg);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawRoundRect(x + 6, y + 2, 9, 13, 3, 3);
            g2.drawLine(x + 1, y + 8, x + 10, y + 8);
            g2.drawLine(x + 7, y + 5, x + 10, y + 8);
            g2.drawLine(x + 7, y + 11, x + 10, y + 8);
            g2.dispose();
        }
    }

    private static class ExitDoorIcon implements Icon {
        private final int w, h;
        private final Color color;

        ExitDoorIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawRoundRect(x + 2, y + 2, 8, 12, 2, 2);
            g2.drawLine(x + 7, y + 8, x + 14, y + 8);
            g2.drawLine(x + 11, y + 5, x + 14, y + 8);
            g2.drawLine(x + 11, y + 11, x + 14, y + 8);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}