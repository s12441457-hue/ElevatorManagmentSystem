package com.mycompany.elevatormanagmentsystem.ui.components;

import com.mycompany.elevatormanagmentsystem.ui.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;

public class SidebarPanel extends JPanel {

    private static final Color SIDEBAR_BG = new Color(18, 63, 119);
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);

    private final JFrame currentFrame;
    private final Connection connection;

    public SidebarPanel(JFrame currentFrame, String activeMenu, Connection connection) {
        this.currentFrame = currentFrame;
        this.connection = connection;

        setLayout(new BorderLayout());
        setBackground(SIDEBAR_BG);
        setPreferredSize(new Dimension(225, 0));

        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(SIDEBAR_BG);
        logoPanel.setBorder(new EmptyBorder(20, 15, 16, 15));
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));

        JLabel iconLabel = new JLabel(
                new SidebarLogoIcon(58, 56, Color.WHITE, SIDEBAR_BG),
                SwingConstants.CENTER
        );
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("<html><center>Elevator<br>Management<br>System</center></html>", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        logoPanel.add(iconLabel);
        logoPanel.add(Box.createVerticalStrut(8));
        logoPanel.add(titleLabel);

        JPanel menuPanel = new JPanel();
        menuPanel.setBackground(SIDEBAR_BG);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(new EmptyBorder(4, 12, 8, 12));

        String[] items = {
            "Dashboard", "Employees", "Projects", "Elevators",
            "Maintenance", "Spare Parts", "Visit Parts", "Invoices", "Clients", "Buildings"
        };

        for (String item : items) {
            if (!hasAccess(item)) {
                continue; // إخفاء الشاشات غير المصرح بها حسب دور المستخدم
            }
            boolean isActive = item.equalsIgnoreCase(activeMenu);
            Color bg = isActive ? PRIMARY_BLUE : SIDEBAR_BG;
            JButton btn = createButton(item, new MenuNavIcon(item, 18, 18, Color.WHITE, bg), isActive);
            if (!isActive) {
                btn.addActionListener(e -> navigateTo(item));
            }
            menuPanel.add(btn);
            menuPanel.add(Box.createVerticalStrut(4));
        }

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(SIDEBAR_BG);
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBorder(new EmptyBorder(8, 12, 16, 12));

        boolean isSettingsActive = "Settings".equalsIgnoreCase(activeMenu);
        Color settingsBg = isSettingsActive ? PRIMARY_BLUE : SIDEBAR_BG;
        JButton settingsBtn = createButton("Settings", new MenuNavIcon("Settings", 18, 18, Color.WHITE, settingsBg), isSettingsActive);
        if (!isSettingsActive) {
            settingsBtn.addActionListener(e -> navigateTo("Settings"));
        }
        bottomPanel.add(settingsBtn);
        bottomPanel.add(Box.createVerticalStrut(4));

        JButton logoutBtn = createButton("Logout", new MenuNavIcon("Logout", 18, 18, Color.WHITE, SIDEBAR_BG), false);
        logoutBtn.addActionListener(e -> handleLogout());
        bottomPanel.add(logoutBtn);

        add(logoPanel, BorderLayout.NORTH);
        add(menuPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // ==================== التحقق من صلاحيات الوصول حسب الدور ====================
    private boolean hasAccess(String menuItem) {
        String role = (LoginForm.currentUserRole != null)
                ? LoginForm.currentUserRole.toUpperCase()
                : "ADMIN";

        return switch (role) {
            case "ADMIN" -> true; // المدير يرى كل شيء
            case "ENGINEER" -> !menuItem.equals("Employees") && !menuItem.equals("Invoices");
            case "TECHNICIAN" -> menuItem.equals("Dashboard")
                    || menuItem.equals("Elevators")
                    || menuItem.equals("Maintenance")
                    || menuItem.equals("Spare Parts")
                    || menuItem.equals("Visit Parts");
            case "ACCOUNTANT" -> menuItem.equals("Dashboard")
                    || menuItem.equals("Clients")
                    || menuItem.equals("Projects")
                    || menuItem.equals("Invoices")
                    || menuItem.equals("Spare Parts");
            default -> true;
        };
    }

    private JButton createButton(String text, Icon icon, boolean active) {
        JButton btn = new JButton("  " + text, icon);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(8);
        btn.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(active ? PRIMARY_BLUE : SIDEBAR_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setBorder(new EmptyBorder(0, 12, 0, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        return btn;
    }

    private void navigateTo(String target) {
        try {
            Connection activeConn = (this.connection != null && !this.connection.isClosed())
                    ? this.connection
                    : DBConnection.getConnection();

            JFrame nextForm = switch (target) {
                case "Dashboard" -> instantiateForm("com.mycompany.elevatormanagmentsystem.ui.DashboardForm", activeConn);
                case "Settings" -> instantiateForm("com.mycompany.elevatormanagmentsystem.ui.SettingsForm", activeConn);
                case "Clients" -> new ClientForm(activeConn);
                case "Buildings" -> new BuildingsForm(activeConn);
                case "Employees" -> new EmployeeForm(activeConn);
                case "Projects" -> new InstallationProjectsForm(activeConn);
                case "Elevators" -> new ElevatorForm(activeConn);
                case "Maintenance" -> new MaintenanceVisitForm(activeConn);
                case "Spare Parts" -> new SparePartForm(activeConn);
                case "Visit Parts" -> new VisitSparePartForm(activeConn);
                case "Invoices" -> new InvoiceForm(activeConn);
                default -> null;
            };

            if (nextForm != null) {
                nextForm.setSize(currentFrame.getSize());
                nextForm.setLocation(currentFrame.getLocation());
                if ((currentFrame.getExtendedState() & JFrame.MAXIMIZED_BOTH) == JFrame.MAXIMIZED_BOTH) {
                    nextForm.setExtendedState(JFrame.MAXIMIZED_BOTH);
                }
                nextForm.setVisible(true);
                currentFrame.dispose();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(currentFrame,
                    "Unable to open " + target + ":\n" + ex.getMessage(),
                    "Navigation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JFrame instantiateForm(String className, Connection conn) {
        try {
            Class<?> clazz = Class.forName(className);
            return (JFrame) clazz.getConstructor(Connection.class).newInstance(conn);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(currentFrame,
                    "This screen (" + className.substring(className.lastIndexOf('.') + 1) + ") is being prepared next.",
                    "Coming Soon", JOptionPane.INFORMATION_MESSAGE);
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                currentFrame,
                "Are you sure you want to sign out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            LoginForm.currentLoggedInUser = "Administrator";
            LoginForm.currentUserRole = "ADMIN";
            LoginForm.currentEmployeeId = null;

            new LoginForm(this.connection).setVisible(true);
            currentFrame.dispose();
        }
    }

    private static class SidebarLogoIcon implements Icon {
        private final int w, h;
        private final Color bodyColor, cutoutColor;

        SidebarLogoIcon(int w, int h, Color bodyColor, Color cutoutColor) {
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

            int gap = 2;
            int wingW = 13;
            int centerW = 22;
            int totalW = wingW * 2 + centerW + gap * 2;
            int startX = x + (w - totalW) / 2;
            int centerX = startX + wingW + gap;
            int rightX = centerX + centerW + gap;

            int centerTop = y + 3;
            int wingTop = y + 11;
            int bottomY = y + h - 3;

            g2.setColor(bodyColor);
            g2.fillRoundRect(centerX, centerTop, centerW, bottomY - centerTop, 4, 4);
            g2.fillRoundRect(startX, wingTop, wingW, bottomY - wingTop, 3, 3);
            g2.fillRoundRect(rightX, wingTop, wingW, bottomY - wingTop, 3, 3);

            g2.setColor(cutoutColor);

            int doorW = 8;
            int doorH = 10;
            g2.fillRect(centerX + (centerW - doorW) / 2, bottomY - doorH, doorW, doorH);

            int winSize = 4;
            int cCol1 = centerX + 4;
            int cCol2 = centerX + centerW - 4 - winSize;
            for (int r = 0; r < 4; r++) {
                int wy = centerTop + 5 + r * 8;
                g2.fillRect(cCol1, wy, winSize, winSize);
                g2.fillRect(cCol2, wy, winSize, winSize);
            }

            int leftWinX = startX + (wingW - winSize) / 2;
            int rightWinX = rightX + (wingW - winSize) / 2;
            for (int r = 0; r < 3; r++) {
                int wy = wingTop + 6 + r * 11;
                g2.fillRect(leftWinX, wy, winSize, winSize);
                g2.fillRect(rightWinX, wy, winSize, winSize);
            }

            g2.dispose();
        }
    }

    private static class MenuNavIcon implements Icon {
        private final String type;
        private final int w, h;
        private final Color fgColor;
        private final Color bgColor;

        MenuNavIcon(String type, int w, int h, Color fgColor, Color bgColor) {
            this.type = type;
            this.w = w;
            this.h = h;
            this.fgColor = fgColor;
            this.bgColor = bgColor;
        }

        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fgColor);

            switch (type) {
                case "Dashboard" -> {
                    Polygon roof = new Polygon(
                            new int[]{x + w / 2, x + w - 1, x + 1},
                            new int[]{y + 2, y + 8, y + 8}, 3
                    );
                    g2.fill(roof);
                    g2.fillRoundRect(x + 3, y + 7, w - 6, h - 9, 2, 2);
                    g2.setColor(bgColor);
                    g2.fillRect(x + w / 2 - 2, y + 11, 4, h - 13);
                }
                case "Employees" -> {
                    g2.fillOval(x + 3, y + 2, 5, 5);
                    g2.fillArc(x + 1, y + 8, 9, 8, 0, 180);
                    g2.fillOval(x + 10, y + 3, 4, 4);
                    g2.fillArc(x + 8, y + 9, 8, 7, 0, 180);
                }
                case "Clients" -> {
                    g2.fillOval(x + 4, y + 2, 6, 6);
                    g2.fillRoundRect(x + 2, y + 9, 10, 7, 4, 4);
                    g2.fillRoundRect(x + 12, y + 7, 4, 7, 2, 2);
                }
                case "Projects" -> {
                    g2.fillRoundRect(x + 1, y + 3, 7, 4, 2, 2);
                    g2.fillRoundRect(x + 1, y + 5, w - 2, h - 7, 3, 3);
                }
                case "Elevators" -> {
                    g2.fillRoundRect(x + 3, y + 1, w - 6, h - 2, 3, 3);
                    g2.setColor(bgColor);
                    g2.setStroke(new BasicStroke(1.3f));
                    g2.drawLine(x + w / 2, y + 3, x + w / 2, y + h - 3);
                    g2.drawRect(x + 5, y + 3, w - 10, h - 6);
                }
                case "Maintenance" -> {
                    AffineTransform old = g2.getTransform();
                    g2.translate(x + w / 2.0, y + h / 2.0);
                    g2.rotate(Math.toRadians(-45));

                    g2.fillRoundRect(-8, -2, 13, 4, 2, 2);
                    g2.fillOval(-9, -3, 6, 6);

                    Area head = new Area(new Ellipse2D.Double(2, -4.5, 8, 9));
                    head.subtract(new Area(new RoundRectangle2D.Double(6.2, -2.0, 5, 4.0, 1.5, 1.5)));
                    g2.fill(head);

                    g2.setColor(bgColor);
                    g2.fill(new Ellipse2D.Double(-7.2, -1.2, 2.4, 2.4));

                    g2.setTransform(old);
                }
                case "Spare Parts" -> {
                    int cx = x + w / 2;
                    int topY = y + 1;
                    int midY = y + 6;
                    int botY = y + h - 1;
                    int leftX = x + 2;
                    int rightX = x + w - 2;
                    int centerMidY = midY + (midY - topY);

                    Polygon box = new Polygon(
                            new int[]{cx, rightX, rightX, cx, leftX, leftX},
                            new int[]{topY, midY, botY - (midY - topY), botY, botY - (midY - topY), midY}, 6
                    );
                    g2.fill(box);

                    g2.setColor(bgColor);
                    g2.setStroke(new BasicStroke(1.2f));
                    g2.drawLine(leftX, midY, cx, centerMidY);
                    g2.drawLine(rightX, midY, cx, centerMidY);
                    g2.drawLine(cx, centerMidY, cx, botY);
                }
                case "Visit Parts" -> {
                    double cx = x + 7.5;
                    double cy = y + 8.5;
                    for (int i = 0; i < 6; i++) {
                        AffineTransform old = g2.getTransform();
                        g2.translate(cx, cy);
                        g2.rotate(Math.toRadians(i * 60));
                        g2.fillRoundRect(-1, -6, 2, 3, 1, 1);
                        g2.setTransform(old);
                    }
                    g2.fill(new Ellipse2D.Double(cx - 4.2, cy - 4.2, 8.4, 8.4));
                    g2.setColor(bgColor);
                    g2.fill(new Ellipse2D.Double(cx - 1.8, cy - 1.8, 3.6, 3.6));

                    g2.setColor(fgColor);
                    g2.fillRoundRect(x + 12, y + 10, 2, 6, 1, 1);
                    g2.fillRoundRect(x + 10, y + 12, 6, 2, 1, 1);
                }
                case "Invoices" -> {
                    g2.fillRoundRect(x + 3, y + 1, w - 6, h - 2, 3, 3);
                    g2.setColor(bgColor);
                    g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(x + 6, y + 5, x + w - 6, y + 5);
                    g2.drawLine(x + 6, y + 9, x + w - 6, y + 9);
                    g2.drawLine(x + 6, y + 13, x + w - 8, y + 13);
                }
                case "Buildings" -> {
                    g2.fillRoundRect(x + 2, y + 2, 6, h - 4, 2, 2);
                    g2.fillRoundRect(x + 10, y + 5, 6, h - 7, 2, 2);
                    g2.setColor(bgColor);
                    g2.fillRect(x + 4, y + 4, 2, 2);
                    g2.fillRect(x + 4, y + 8, 2, 2);
                    g2.fillRect(x + 4, y + 12, 2, 2);
                    g2.fillRect(x + 12, y + 8, 2, 2);
                    g2.fillRect(x + 12, y + 12, 2, 2);
                }
                case "Settings" -> {
                    double cx = x + w / 2.0;
                    double cy = y + h / 2.0;
                    for (int i = 0; i < 8; i++) {
                        AffineTransform old = g2.getTransform();
                        g2.translate(cx, cy);
                        g2.rotate(Math.toRadians(i * 45));
                        g2.fillRoundRect(-1, -8, 2, 4, 1, 1);
                        g2.setTransform(old);
                    }
                    g2.fill(new Ellipse2D.Double(cx - 5.5, cy - 5.5, 11, 11));
                    g2.setColor(bgColor);
                    g2.fill(new Ellipse2D.Double(cx - 2.3, cy - 2.3, 4.6, 4.6));
                }
                case "Logout" -> {
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawArc(x + 3, y + 3, w - 6, h - 6, 125, 290);
                    g2.drawLine(x + w / 2, y + 2, x + w / 2, y + 8);
                }
            }
            g2.dispose();
        }
    }
}