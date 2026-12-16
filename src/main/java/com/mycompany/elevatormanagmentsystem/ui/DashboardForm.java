package com.mycompany.elevatormanagmentsystem.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.ui.components.ReportExportUtil;
import com.mycompany.elevatormanagmentsystem.ui.components.SidebarPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.List;

public class DashboardForm extends JFrame {

    private final Connection connection;

    // 3 درجات الأزرق الملكي الموحدة عبر النظام
    private static final Color SIDEBAR_BG = new Color(18, 63, 119);      // #123F77
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);    // #2463AF
    private static final Color SKY_ACCENT = new Color(66, 133, 214);     // #4285D6
    private static final Color CONTENT_BG = new Color(240, 245, 252);    // #F0F5FC
    private static final Color TABLE_HEADER_BG = new Color(226, 236, 249);
    private static final Color BORDER_BLUE = new Color(206, 221, 240);
    private static final Color TEXT_MUTED = new Color(95, 115, 140);
    private static final Color ALERT_RED = new Color(200, 42, 42);
    private static final Color WARNING_ORANGE = new Color(217, 114, 24);
    private static final Color SUCCESS_GREEN = new Color(26, 135, 84);

    // مكونات الواجهة المتحدثة حياً
    private JComboBox<String> cmbDateRange;
    private JLabel lblKpiElevatorsVal, lblKpiElevatorsSub;
    private JLabel lblKpiProjectsVal, lblKpiProjectsSub;
    private JLabel lblKpiVisitsVal, lblKpiVisitsSub;
    private JLabel lblKpiFourthTitle, lblKpiFourthVal, lblKpiFourthSub;

    private ElevatorDonutPanel elevatorChartPanel;
    private MaintenanceLinePanel maintenanceChartPanel;
    private InvoicesDonutPanel invoicesChartPanel;

    private DefaultTableModel stockAlertsModel;
    private JTable stockAlertsTable;

    private DefaultTableModel recentVisitsModel;
    private JTable recentVisitsTable;

    // متغيرات البيانات من قاعدة البيانات
    private int operationalCount = 0;
    private int underMaintenanceCount = 0;
    private int outOfServiceCount = 0;

    private int totalProjectsCount = 0;
    private int inProgressProjectsCount = 0;
    private int completedProjectsCount = 0;

    private int totalVisitsCount = 0;
    private int preventiveVisitsCount = 0;
    private int lowStockPartsCount = 0;

    private final List<String> monthLabels = new ArrayList<>();
    private final List<Integer> monthCounts = new ArrayList<>();

    private double paidInvoicesSum = 0.0;
    private double pendingInvoicesSum = 0.0;

    private final DecimalFormat moneyFmt = new DecimalFormat("$#,##0.00");
    private final DecimalFormat shortMoneyFmt = new DecimalFormat("$#,##0.##");

    public DashboardForm() {
        this(getDefaultConnection());
    }

    private static Connection getDefaultConnection() {
        try {
            return DBConnection.getConnection();
        } catch (SQLException e) {
            return null;
        }
    }

    public DashboardForm(Connection connection) {
        this.connection = connection;

        setTitle("Elevator Management System - Executive Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1320, 820);
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);

        initUI();
        registerKeyboardShortcuts();
        refreshDashboardData();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CONTENT_BG);

        // 1. القائمة الجانبية الموحدة والمربوطة بصلاحيات الدور (RBAC)
        SidebarPanel sidebar = new SidebarPanel(this, "Dashboard", connection);
        root.add(sidebar, BorderLayout.WEST);

        // 2. حاوية المحتوى القابلة للتمرير السلس
        JPanel scrollContainer = new JPanel();
        scrollContainer.setLayout(new BoxLayout(scrollContainer, BoxLayout.Y_AXIS));
        scrollContainer.setBackground(CONTENT_BG);
        scrollContainer.setBorder(new EmptyBorder(16, 16, 22, 16));

        // القسم الأول: الشريط الترحيبي والفلتر الزمني
        JPanel headerSection = buildTopHeader();
        headerSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollContainer.add(headerSection);
        scrollContainer.add(Box.createVerticalStrut(14));

        // القسم الثاني: صف بطاقات المؤشرات السريعة الـ 4 (KPI Cards)
        JPanel kpiSection = buildKpiCardsRow();
        kpiSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollContainer.add(kpiSection);
        scrollContainer.add(Box.createVerticalStrut(16));

        // القسم الثالث: شبكة التحليلات والرسوم البيانية وتنبيهات المخزون (2 × 2)
        JPanel analyticsSection = buildAnalyticsGrid();
        analyticsSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollContainer.add(analyticsSection);
        scrollContainer.add(Box.createVerticalStrut(16));

        // القسم الرابع: جدول آخر 5 زيارات صيانة مسجلة
        JPanel recentVisitsSection = buildRecentVisitsCard();
        recentVisitsSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollContainer.add(recentVisitsSection);

        JScrollPane mainScroll = new JScrollPane(scrollContainer);
        mainScroll.setBorder(null);
        mainScroll.getViewport().setBackground(CONTENT_BG);
        mainScroll.getVerticalScrollBar().setUnitIncrement(18);
        mainScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        root.add(mainScroll, BorderLayout.CENTER);
        setContentPane(root);
    }

    // اختصار F5 لتحديث البيانات فوراً من لوحة المفاتيح
    private void registerKeyboardShortcuts() {
        getRootPane().registerKeyboardAction(
                e -> refreshDashboardData(),
                KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    // ==================== 1. الشريط الترحيبي العلوي ====================
    private JPanel buildTopHeader() {
        JPanel header = createAccessibleCard(new BorderLayout(12, 0), new EmptyBorder(12, 16, 12, 16), false, null);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

        // اليسار: أيقونة + اسم المستخدم + شارة الدور
        JPanel leftBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftBox.setOpaque(false);

        JLabel iconLbl = new JLabel(new AnalyticsHeaderIcon(30, 30, SIDEBAR_BG, PRIMARY_BLUE));
        leftBox.add(iconLbl);

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));

        String userName = (LoginForm.currentLoggedInUser != null) ? LoginForm.currentLoggedInUser : "Mahmoud Hassan";
        String userRole = (LoginForm.currentUserRole != null) ? LoginForm.currentUserRole.toUpperCase() : "ADMIN";

        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nameRow.setOpaque(false);

        JLabel welcomeLbl = new JLabel("Welcome back, " + userName);
        welcomeLbl.setFont(new Font("Segoe UI", Font.BOLD, 19));
        welcomeLbl.setForeground(SIDEBAR_BG);

        JLabel roleBadge = new JLabel(" " + userRole + " ");
        roleBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        roleBadge.setForeground(Color.WHITE);
        roleBadge.setBackground(PRIMARY_BLUE);
        roleBadge.setOpaque(true);
        roleBadge.setBorder(new EmptyBorder(3, 8, 3, 8));

        nameRow.add(welcomeLbl);
        nameRow.add(roleBadge);

        String todayStr = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH));
        JLabel subLbl = new JLabel("System Overview & Live Analytics  •  " + todayStr);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLbl.setForeground(TEXT_MUTED);

        titleStack.add(nameRow);
        titleStack.add(Box.createVerticalStrut(2));
        titleStack.add(subLbl);

        leftBox.add(titleStack);

        // اليمين: فلتر الفترة الزمنية + زر التحديث
        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        rightBox.setOpaque(false);

        JPanel filterBox = new JPanel(new BorderLayout(6, 0));
        filterBox.setBackground(CONTENT_BG);
        filterBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_BLUE, 1, true),
                new EmptyBorder(4, 8, 4, 6)
        ));

        JLabel calIcon = new JLabel(new CalendarFilterIcon(15, 15, SIDEBAR_BG));
        cmbDateRange = new JComboBox<>(new String[]{
            "All Time (2025 - 2026)",
            "This Year (2026)",
            "Last 6 Months",
            "Last 12 Months"
        });
        cmbDateRange.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cmbDateRange.setForeground(SIDEBAR_BG);
        cmbDateRange.setBackground(CONTENT_BG);
        cmbDateRange.setBorder(BorderFactory.createEmptyBorder());
        cmbDateRange.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cmbDateRange.getAccessibleContext().setAccessibleName("Date Range Filter");
        cmbDateRange.getAccessibleContext().setAccessibleDescription("Select time period to filter maintenance and invoice charts");
        cmbDateRange.addActionListener(e -> refreshDashboardData());

        filterBox.add(calIcon, BorderLayout.WEST);
        filterBox.add(cmbDateRange, BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh", new RefreshSyncIcon(14, 14, Color.WHITE));
        btnRefresh.setMnemonic(KeyEvent.VK_R);
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setBackground(PRIMARY_BLUE);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(true);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.setPreferredSize(new Dimension(98, 34));
        btnRefresh.setToolTipText("Reload live data from database (F5 or Alt+R)");
        btnRefresh.getAccessibleContext().setAccessibleName("Refresh Dashboard Data");
        btnRefresh.putClientProperty("FlatLaf.style", "arc: 10");
        btnRefresh.addActionListener(e -> refreshDashboardData());

        rightBox.add(filterBox);
        rightBox.add(btnRefresh);

        header.add(leftBox, BorderLayout.WEST);
        header.add(rightBox, BorderLayout.EAST);
        return header;
    }

    // ==================== 2. صف بطاقات المؤشرات الرئيسية الـ 4 (KPI Cards) ====================
    private JPanel buildKpiCardsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 12, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 124));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 124));

        // بطاقة 1: إجمالي المصاعد
        lblKpiElevatorsVal = new JLabel("0");
        lblKpiElevatorsSub = new JLabel("Loading...");
        row.add(createKpiCard(
                "Total Elevators",
                lblKpiElevatorsVal,
                lblKpiElevatorsSub,
                new ElevatorBoxIcon(20, 20, Color.WHITE),
                SIDEBAR_BG,
                "Elevators"
        ));

        // بطاقة 2: المشاريع النشطة
        lblKpiProjectsVal = new JLabel("0");
        lblKpiProjectsSub = new JLabel("Loading...");
        row.add(createKpiCard(
                "Active Projects",
                lblKpiProjectsVal,
                lblKpiProjectsSub,
                new ProjectBriefcaseIcon(20, 20, Color.WHITE),
                PRIMARY_BLUE,
                "Projects"
        ));

        // بطاقة 3: زيارات الصيانة (بأيقونة مفتاح الربط الاحترافية)
        lblKpiVisitsVal = new JLabel("0");
        lblKpiVisitsSub = new JLabel("Loading...");
        row.add(createKpiCard(
                "Maintenance Visits",
                lblKpiVisitsVal,
                lblKpiVisitsSub,
                new WrenchIcon(20, 20, Color.WHITE),
                SKY_ACCENT,
                "Maintenance"
        ));

        // بطاقة 4: متكيّفة حسب الصلاحية (إيرادات الفواتير للمدير/المحاسب أو تنبيهات المخزون للمهندس/الفني)
        boolean financialRole = isFinancialRole();
        lblKpiFourthTitle = new JLabel(financialRole ? "Total Revenue" : "Low Stock Alerts");
        lblKpiFourthVal = new JLabel(financialRole ? "$0.00" : "0");
        lblKpiFourthSub = new JLabel("Loading...");
        Icon fourthIcon = financialRole
                ? new DollarCircleIcon(20, 20, Color.WHITE)
                : new WarningTriangleIcon(20, 20, Color.WHITE);
        Color fourthColor = financialRole ? SIDEBAR_BG : WARNING_ORANGE;
        String fourthTarget = financialRole ? "Invoices" : "Spare Parts";

        row.add(createKpiCard(
                lblKpiFourthTitle.getText(),
                lblKpiFourthVal,
                lblKpiFourthSub,
                fourthIcon,
                fourthColor,
                fourthTarget
        ));

        return row;
    }

    private JPanel createKpiCard(String title, JLabel valLabel, JLabel subLabel, Icon icon, Color badgeColor, String targetScreen) {
        JPanel card = createAccessibleCard(
                new BorderLayout(0, 8),
                new EmptyBorder(12, 14, 14, 14),
                true,
                () -> openScreen(targetScreen)
        );
        card.getAccessibleContext().setAccessibleName(title + " Summary Card");
        card.getAccessibleContext().setAccessibleDescription("Press Enter or click to open " + targetScreen);
        card.setToolTipText("Click or press Enter to open " + targetScreen);

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topRow.setOpaque(false);

        JPanel iconBadge = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(badgeColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconBadge.setOpaque(false);
        iconBadge.setPreferredSize(new Dimension(32, 32));
        iconBadge.add(new JLabel(icon));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLbl.setForeground(SIDEBAR_BG);

        topRow.add(iconBadge);
        topRow.add(titleLbl);

        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 23));
        valLabel.setForeground(SIDEBAR_BG);

        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subLabel.setForeground(TEXT_MUTED);

        JPanel bottomStack = new JPanel();
        bottomStack.setOpaque(false);
        bottomStack.setLayout(new BoxLayout(bottomStack, BoxLayout.Y_AXIS));
        bottomStack.add(valLabel);
        bottomStack.add(Box.createVerticalStrut(3));
        bottomStack.add(subLabel);

        card.add(topRow, BorderLayout.NORTH);
        card.add(bottomStack, BorderLayout.CENTER);
        return card;
    }

    // ==================== 3. شبكة الرسوم البيانية وتنبيهات المخزون (2 × 2) ====================
    private JPanel buildAnalyticsGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 14, 14));
        grid.setOpaque(false);
        grid.setPreferredSize(new Dimension(0, 470));
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 470));

        // البطاقة 1: مخطط توزيع حالة المصاعد
        JPanel card1 = createAccessibleCard(new BorderLayout(0, 6), new EmptyBorder(14, 14, 14, 14), false, null);
        card1.add(buildCardHeader("Elevator Status Distribution", "Hover slices • Click to view", null), BorderLayout.NORTH);
        elevatorChartPanel = new ElevatorDonutPanel();
        card1.add(elevatorChartPanel, BorderLayout.CENTER);

        // البطاقة 2: مخطط نشاط الصيانة الشهري
        JPanel card2 = createAccessibleCard(new BorderLayout(0, 6), new EmptyBorder(14, 14, 14, 14), false, null);
        card2.add(buildCardHeader("Maintenance Activity", "Monthly visits trend", null), BorderLayout.NORTH);
        maintenanceChartPanel = new MaintenanceLinePanel();
        card2.add(maintenanceChartPanel, BorderLayout.CENTER);

        // البطاقة 3: جدول تنبيهات نقص مخزون قطع الغيار + زر تصدير التنبيهات
        JPanel card3 = createAccessibleCard(new BorderLayout(0, 8), new EmptyBorder(14, 14, 14, 14), false, null);
        JButton btnExportAlerts = new JButton("Export Alerts");
        btnExportAlerts.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnExportAlerts.setForeground(SIDEBAR_BG);
        btnExportAlerts.setBackground(TABLE_HEADER_BG);
        btnExportAlerts.setFocusPainted(false);
        btnExportAlerts.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExportAlerts.setPreferredSize(new Dimension(104, 24));
        btnExportAlerts.putClientProperty("FlatLaf.style", "arc: 8");
        btnExportAlerts.addActionListener(e ->
                ReportExportUtil.exportTableToCSV(this, stockAlertsTable, "Low_Stock_Alerts")
        );

        JPanel alertsHeader = buildCardHeader("Spare Parts Stock Alerts", "", new WarningTriangleIcon(18, 18, WARNING_ORANGE));
        JPanel alertsRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        alertsRight.setOpaque(false);
        alertsRight.add(btnExportAlerts);
        alertsHeader.add(alertsRight, BorderLayout.EAST);

        card3.add(alertsHeader, BorderLayout.NORTH);
        card3.add(buildStockAlertsTable(), BorderLayout.CENTER);

        // البطاقة 4: ملخص الفواتير (أو ملخص المشاريع للمهندس والفني)
        boolean canViewInvoices = isFinancialRole();
        String card4Title = canViewInvoices ? "Invoices Summary" : "Installation Projects Summary";
        String card4Sub = canViewInvoices ? "Paid vs. Pending" : "Completed vs. In Progress";
        Icon card4Icon = canViewInvoices
                ? new InvoiceDocIcon(18, 18, PRIMARY_BLUE)
                : new ProjectBriefcaseIcon(18, 18, PRIMARY_BLUE);

        JPanel card4 = createAccessibleCard(new BorderLayout(0, 6), new EmptyBorder(14, 14, 14, 14), false, null);
        card4.add(buildCardHeader(card4Title, card4Sub, card4Icon), BorderLayout.NORTH);
        invoicesChartPanel = new InvoicesDonutPanel(canViewInvoices);
        card4.add(invoicesChartPanel, BorderLayout.CENTER);

        grid.add(card1);
        grid.add(card2);
        grid.add(card3);
        grid.add(card4);
        return grid;
    }

    private JScrollPane buildStockAlertsTable() {
        String[] cols = {"Part ID", "Part Name", "Stock Quantity", "Reorder Level"};
        stockAlertsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        stockAlertsTable = new JTable(stockAlertsModel);
        stockAlertsTable.setRowHeight(32);
        stockAlertsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        stockAlertsTable.setShowVerticalLines(false);
        stockAlertsTable.setGridColor(new Color(230, 238, 248));
        stockAlertsTable.setSelectionBackground(TABLE_HEADER_BG);
        stockAlertsTable.setSelectionForeground(SIDEBAR_BG);
        stockAlertsTable.setCursor(new Cursor(Cursor.HAND_CURSOR));
        stockAlertsTable.getAccessibleContext().setAccessibleName("Spare Parts Stock Alerts Table");
        stockAlertsTable.setToolTipText("Double-click or press Enter on any part to open Spare Parts");

        stockAlertsTable.getColumnModel().getColumn(0).setMinWidth(0);
        stockAlertsTable.getColumnModel().getColumn(0).setMaxWidth(0);
        stockAlertsTable.getColumnModel().getColumn(0).setPreferredWidth(0);

        stockAlertsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        stockAlertsTable.getTableHeader().setBackground(TABLE_HEADER_BG);
        stockAlertsTable.getTableHeader().setForeground(SIDEBAR_BG);
        stockAlertsTable.getTableHeader().setPreferredSize(new Dimension(0, 32));

        DefaultTableCellRenderer centerRedRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lbl.setForeground(ALERT_RED);
                return lbl;
            }
        };
        stockAlertsTable.getColumnModel().getColumn(2).setCellRenderer(centerRedRenderer);
        stockAlertsTable.getColumnModel().getColumn(3).setCellRenderer(centerRedRenderer);

        stockAlertsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && stockAlertsTable.getSelectedRow() != -1) {
                    openScreen("Spare Parts");
                }
            }
        });
        stockAlertsTable.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && stockAlertsTable.getSelectedRow() != -1) {
                    e.consume();
                    openScreen("Spare Parts");
                }
            }
        });

        JScrollPane sp = new JScrollPane(stockAlertsTable);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_BLUE));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    // ==================== 4. جدول آخر 5 زيارات صيانة مسجلة ====================
  private JPanel buildRecentVisitsCard() {
        JPanel card = createAccessibleCard(new BorderLayout(0, 10), new EmptyBorder(14, 16, 14, 16), false, null);
        card.setPreferredSize(new Dimension(0, 245));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 245));

        JButton btnExportVisits = new JButton("Export CSV");
        btnExportVisits.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnExportVisits.setForeground(SIDEBAR_BG);
        btnExportVisits.setBackground(TABLE_HEADER_BG);
        btnExportVisits.setFocusPainted(false);
        btnExportVisits.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExportVisits.setPreferredSize(new Dimension(104, 24));
        btnExportVisits.setToolTipText("Export recent maintenance visits to Excel (CSV)");
        btnExportVisits.putClientProperty("FlatLaf.style", "arc: 8");
        btnExportVisits.addActionListener(e ->
                ReportExportUtil.exportTableToCSV(this, recentVisitsTable, "Dashboard_Recent_Visits")
        );

        JPanel headerRow = buildCardHeader(
                "Recent Maintenance Visits",
                "",
                new WrenchIcon(18, 18, PRIMARY_BLUE)
        );

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightControls.setOpaque(false);

        JLabel lblHint = new JLabel("Double-click to open Maintenance");
        lblHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblHint.setForeground(TEXT_MUTED);

        rightControls.add(lblHint);
        rightControls.add(btnExportVisits);
        headerRow.add(rightControls, BorderLayout.EAST);

        card.add(headerRow, BorderLayout.NORTH);

        String[] cols = {"Visit ID", "Elevator", "Building", "Maintenance Type", "Technician", "Visit Date", "Status"};
        recentVisitsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        recentVisitsTable = new JTable(recentVisitsModel);
        recentVisitsTable.setRowHeight(33);
        recentVisitsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        recentVisitsTable.setShowVerticalLines(false);
        recentVisitsTable.setGridColor(new Color(230, 238, 248));
        recentVisitsTable.setSelectionBackground(TABLE_HEADER_BG);
        recentVisitsTable.setSelectionForeground(SIDEBAR_BG);
        recentVisitsTable.setCursor(new Cursor(Cursor.HAND_CURSOR));
        recentVisitsTable.getAccessibleContext().setAccessibleName("Recent Maintenance Visits Table");

        recentVisitsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        recentVisitsTable.getTableHeader().setBackground(TABLE_HEADER_BG);
        recentVisitsTable.getTableHeader().setForeground(SIDEBAR_BG);
        recentVisitsTable.getTableHeader().setPreferredSize(new Dimension(0, 34));

        // توسيط عمود Visit ID (MNT-001)
        DefaultTableCellRenderer centerIdRenderer = new DefaultTableCellRenderer();
        centerIdRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        recentVisitsTable.getColumnModel().getColumn(0).setCellRenderer(centerIdRenderer);

        // تنسيق عمود الحالة بلون واضح
        recentVisitsTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String status = value != null ? value.toString() : "";
                if ("Completed".equalsIgnoreCase(status)) {
                    lbl.setForeground(SUCCESS_GREEN);
                } else {
                    lbl.setForeground(WARNING_ORANGE);
                }
                return lbl;
            }
        });

        recentVisitsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && recentVisitsTable.getSelectedRow() != -1) {
                    openScreen("Maintenance");
                }
            }
        });
        recentVisitsTable.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && recentVisitsTable.getSelectedRow() != -1) {
                    e.consume();
                    openScreen("Maintenance");
                }
            }
        });

        JScrollPane sp = new JScrollPane(recentVisitsTable);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_BLUE));
        sp.getViewport().setBackground(Color.WHITE);
        card.add(sp, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildCardHeader(String title, String hint, Icon leftIcon) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        if (leftIcon != null) {
            left.add(new JLabel(leftIcon));
        }
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(SIDEBAR_BG);
        left.add(lblTitle);

        p.add(left, BorderLayout.WEST);

        if (hint != null && !hint.isEmpty()) {
            JLabel lblHint = new JLabel(hint);
            lblHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            lblHint.setForeground(TEXT_MUTED);
            p.add(lblHint, BorderLayout.EAST);
        }
        return p;
    }

    // بطاقة تدعم التركيز بلوحة المفاتيح (Accessibility Focus Ring) والنقر
    private JPanel createAccessibleCard(LayoutManager layout, EmptyBorder padding, boolean interactive, Runnable onActivate) {
        JPanel card = new JPanel(layout) {
            private boolean hovered = false;

            {
                if (interactive) {
                    setFocusable(true);
                    setCursor(new Cursor(Cursor.HAND_CURSOR));
                    addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                        @Override
                        public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                        @Override
                        public void mouseClicked(MouseEvent e) { if (onActivate != null) onActivate.run(); }
                    });
                    addFocusListener(new FocusAdapter() {
                        @Override
                        public void focusGained(FocusEvent e) { repaint(); }
                        @Override
                        public void focusLost(FocusEvent e) { repaint(); }
                    });
                    addKeyListener(new KeyAdapter() {
                        @Override
                        public void keyPressed(KeyEvent e) {
                            if ((e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) && onActivate != null) {
                                e.consume();
                                onActivate.run();
                            }
                        }
                    });
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(hovered ? new Color(248, 251, 255) : Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);

                if (isFocusOwner()) {
                    g2.setColor(PRIMARY_BLUE);
                    g2.setStroke(new BasicStroke(2.2f));
                } else if (hovered) {
                    g2.setColor(SKY_ACCENT);
                    g2.setStroke(new BasicStroke(1.5f));
                } else {
                    g2.setColor(BORDER_BLUE);
                    g2.setStroke(new BasicStroke(1.0f));
                }
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(padding);
        return card;
    }

    private boolean isFinancialRole() {
        String role = (LoginForm.currentUserRole != null) ? LoginForm.currentUserRole.toUpperCase() : "ADMIN";
        return role.equals("ADMIN") || role.equals("ACCOUNTANT");
    }

    // ==================== جلب وتحديث البيانات الحية من PostgreSQL ====================
    public final void refreshDashboardData() {
        Connection conn = getActiveConnection();
        if (conn == null) return;

        String selectedFilter = (cmbDateRange != null && cmbDateRange.getSelectedItem() != null)
                ? cmbDateRange.getSelectedItem().toString()
                : "All Time (2025 - 2026)";

        loadElevatorStats(conn);
        loadProjectsStats(conn);
        loadMaintenanceActivity(conn, selectedFilter);
        loadStockAlerts(conn);
        loadInvoicesStats(conn, selectedFilter);
        loadRecentVisitsTable(conn);

        updateKpiLabels();

        if (elevatorChartPanel != null) elevatorChartPanel.repaint();
        if (maintenanceChartPanel != null) maintenanceChartPanel.repaint();
        if (invoicesChartPanel != null) invoicesChartPanel.repaint();
    }

    private void updateKpiLabels() {
        int totalElevators = operationalCount + underMaintenanceCount + outOfServiceCount;
        lblKpiElevatorsVal.setText(String.valueOf(totalElevators));
        lblKpiElevatorsSub.setText(operationalCount + " Operational • " + outOfServiceCount + " Out of Service");

        lblKpiProjectsVal.setText(String.valueOf(totalProjectsCount));
        lblKpiProjectsSub.setText(inProgressProjectsCount + " In Progress • " + completedProjectsCount + " Completed");

        lblKpiVisitsVal.setText(String.valueOf(totalVisitsCount));
        lblKpiVisitsSub.setText(preventiveVisitsCount + " Preventive Visits");

        if (isFinancialRole()) {
            lblKpiFourthVal.setText(moneyFmt.format(paidInvoicesSum));
            lblKpiFourthSub.setText("Pending: " + shortMoneyFmt.format(pendingInvoicesSum));
        } else {
            lblKpiFourthVal.setText(String.valueOf(lowStockPartsCount));
            lblKpiFourthSub.setText("Parts at or below reorder level");
        }
    }

    private void loadElevatorStats(Connection conn) {
        operationalCount = 0;
        underMaintenanceCount = 0;
        outOfServiceCount = 0;

        String sql = "SELECT Status, COUNT(*) AS cnt FROM Elevators GROUP BY Status";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String status = rs.getString("Status");
                int count = rs.getInt("cnt");
                if ("Operational".equalsIgnoreCase(status)) operationalCount = count;
                else if ("Under Maintenance".equalsIgnoreCase(status)) underMaintenanceCount = count;
                else if ("Out of Service".equalsIgnoreCase(status)) outOfServiceCount = count;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadProjectsStats(Connection conn) {
        totalProjectsCount = 0;
        inProgressProjectsCount = 0;
        completedProjectsCount = 0;

        String sql = "SELECT Status, COUNT(*) AS cnt FROM Installation_Projects GROUP BY Status";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String st = rs.getString("Status");
                int cnt = rs.getInt("cnt");
                totalProjectsCount += cnt;
                if ("Completed".equalsIgnoreCase(st)) completedProjectsCount = cnt;
                else if ("In Progress".equalsIgnoreCase(st)) inProgressProjectsCount = cnt;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadMaintenanceActivity(Connection conn, String filter) {
        monthLabels.clear();
        monthCounts.clear();
        totalVisitsCount = 0;
        preventiveVisitsCount = 0;

        String dateCondition = switch (filter) {
            case "This Year (2026)" -> "WHERE EXTRACT(YEAR FROM VisitDate) = 2026";
            case "Last 6 Months" -> "WHERE VisitDate >= CURRENT_DATE - INTERVAL '6 months'";
            case "Last 12 Months" -> "WHERE VisitDate >= CURRENT_DATE - INTERVAL '12 months'";
            default -> "";
        };

        String sql = """
            SELECT EXTRACT(YEAR FROM VisitDate)::int AS yr,
                   EXTRACT(MONTH FROM VisitDate)::int AS mn,
                   COUNT(*) AS cnt
            FROM Maintenance_and_Visits
            """ + dateCondition + """
            GROUP BY yr, mn
            ORDER BY yr, mn
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int mn = rs.getInt("mn");
                int cnt = rs.getInt("cnt");
                String shortMonth = Month.of(mn).getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                monthLabels.add(shortMonth);
                monthCounts.add(cnt);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        String summarySql = """
            SELECT COUNT(*) AS total_cnt,
                   COALESCE(SUM(CASE WHEN MaintenanceType ILIKE '%Preventive%' THEN 1 ELSE 0 END), 0) AS prev_cnt
            FROM Maintenance_and_Visits
            """ + dateCondition;
        try (PreparedStatement ps = conn.prepareStatement(summarySql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                totalVisitsCount = rs.getInt("total_cnt");
                preventiveVisitsCount = rs.getInt("prev_cnt");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadStockAlerts(Connection conn) {
        stockAlertsModel.setRowCount(0);
        lowStockPartsCount = 0;

        String sql = """
            SELECT PartID, PartName, StockQuantity, ReorderLevel
            FROM Spare_Parts
            WHERE StockQuantity <= ReorderLevel + 2
            ORDER BY (StockQuantity - ReorderLevel) ASC, PartName ASC
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int stock = rs.getInt("StockQuantity");
                int reorder = rs.getInt("ReorderLevel");
                if (stock <= reorder) lowStockPartsCount++;
                stockAlertsModel.addRow(new Object[]{
                    rs.getInt("PartID"),
                    rs.getString("PartName"),
                    stock,
                    reorder
                });
            }
            if (stockAlertsModel.getRowCount() == 0) {
                stockAlertsModel.addRow(new Object[]{0, "All spare parts stock levels are healthy", "-", "-"});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadInvoicesStats(Connection conn, String filter) {
        paidInvoicesSum = 0.0;
        pendingInvoicesSum = 0.0;

        String dateCondition = switch (filter) {
            case "This Year (2026)" -> "WHERE EXTRACT(YEAR FROM IssueDate) = 2026";
            case "Last 6 Months" -> "WHERE IssueDate >= CURRENT_DATE - INTERVAL '6 months'";
            case "Last 12 Months" -> "WHERE IssueDate >= CURRENT_DATE - INTERVAL '12 months'";
            default -> "";
        };

        String sql = """
            SELECT COALESCE(SUM(PaidAmount), 0) AS paid_sum,
                   COALESCE(SUM(RemainingBalance), 0) AS pending_sum
            FROM Invoices
            """ + dateCondition;

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                paidInvoicesSum = rs.getDouble("paid_sum");
                pendingInvoicesSum = rs.getDouble("pending_sum");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

 private void loadRecentVisitsTable(Connection conn) {
        recentVisitsModel.setRowCount(0);
        String sql = """
            SELECT mv.MaintenanceID,
                   COALESCE(e.SerialNumber || ' (' || e.Model || ')', 'Elevator #' || mv.ElevatorID) AS ElevatorInfo,
                   COALESCE(b.BuildingName, '-') AS BuildingName,
                   mv.MaintenanceType,
                   COALESCE(emp.FirstName || ' ' || emp.LastName, 'Unassigned') AS TechName,
                   mv.VisitDate,
                   CASE
                       WHEN mv.StartDate IS NOT NULL AND mv.EndDate IS NULL THEN 'In Progress'
                       ELSE 'Completed'
                   END AS VisitStatus
            FROM Maintenance_and_Visits mv
            LEFT JOIN Elevators e ON mv.ElevatorID = e.ElevatorID
            LEFT JOIN Buildings b ON e.BuildingID = b.BuildingID
            LEFT JOIN Employees emp ON mv.AssignedTechnicianID = emp.EmployeeID
            ORDER BY mv.VisitDate DESC, mv.MaintenanceID DESC
            LIMIT 5
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                recentVisitsModel.addRow(new Object[]{
                    String.format("MNT-%03d", rs.getInt("MaintenanceID")),
                    rs.getString("ElevatorInfo"),
                    rs.getString("BuildingName"),
                    rs.getString("MaintenanceType"),
                    rs.getString("TechName"),
                    rs.getDate("VisitDate"),
                    rs.getString("VisitStatus")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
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

    private void openScreen(String target) {
        Connection activeConn = getActiveConnection();
        JFrame next = switch (target) {
            case "Elevators" -> new ElevatorForm(activeConn);
            case "Maintenance" -> new MaintenanceVisitForm(activeConn);
            case "Spare Parts" -> new SparePartForm(activeConn);
            case "Invoices" -> new InvoiceForm(activeConn);
            case "Projects" -> new InstallationProjectsForm(activeConn);
            default -> null;
        };
        if (next != null) {
            next.setSize(this.getSize());
            next.setLocation(this.getLocation());
            if ((this.getExtendedState() & JFrame.MAXIMIZED_BOTH) == JFrame.MAXIMIZED_BOTH) {
                next.setExtendedState(JFrame.MAXIMIZED_BOTH);
            }
            next.setVisible(true);
            this.dispose();
        }
    }

    // ==================== 1. مخطط توزيع حالة المصاعد (Accessible Donut Chart) ====================
    private class ElevatorDonutPanel extends JPanel {
        private int hoveredSlice = -1;
        private final Arc2D[] sliceArcs = new Arc2D[3];

        ElevatorDonutPanel() {
            setOpaque(false);
            setFocusable(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleName("Elevator Status Distribution Chart");
            getAccessibleContext().setAccessibleDescription("Displays operational, under maintenance, and out of service elevators. Press Enter to open Elevators.");
            ToolTipManager.sharedInstance().registerComponent(this);

            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int prev = hoveredSlice;
                    hoveredSlice = -1;
                    for (int i = 0; i < sliceArcs.length; i++) {
                        if (sliceArcs[i] != null && sliceArcs[i].contains(e.getPoint())) {
                            hoveredSlice = i;
                            break;
                        }
                    }
                    if (prev != hoveredSlice) repaint();
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) { openScreen("Elevators"); }
            });
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e) { repaint(); }
            });
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                        openScreen("Elevators");
                    }
                }
            });
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            int total = operationalCount + underMaintenanceCount + outOfServiceCount;
            if (total == 0) return "No elevators recorded";
            if (hoveredSlice == 0)
                return String.format("Operational: %d Elevators (%.0f%%) — Click to view", operationalCount, operationalCount * 100.0 / total);
            if (hoveredSlice == 1)
                return String.format("Under Maintenance: %d Elevators (%.0f%%) — Click to inspect", underMaintenanceCount, underMaintenanceCount * 100.0 / total);
            if (hoveredSlice == 2)
                return String.format("Out of Service: %d Elevators (%.0f%%) — Click to resolve", outOfServiceCount, outOfServiceCount * 100.0 / total);
            return "Click or press Enter to open Elevators management";
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (isFocusOwner()) {
                g2.setColor(PRIMARY_BLUE);
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);
            }

            int total = operationalCount + underMaintenanceCount + outOfServiceCount;
            int diameter = Math.min(getHeight() - 18, 150);
            int cx = 20 + diameter / 2;
            int cy = getHeight() / 2;
            int x = cx - diameter / 2;
            int y = cy - diameter / 2;

            Color[] colors = {SIDEBAR_BG, PRIMARY_BLUE, SKY_ACCENT};
            int[] values = {operationalCount, underMaintenanceCount, outOfServiceCount};
            String[] labels = {"Operational", "Under Maintenance", "Out of Service"};

            if (total == 0) {
                g2.setColor(TABLE_HEADER_BG);
                g2.fillOval(x, y, diameter, diameter);
            } else {
                double startAngle = 90.0;
                for (int i = 0; i < 3; i++) {
                    double extent = -(values[i] * 360.0 / total);
                    int expand = (hoveredSlice == i) ? 6 : 0;
                    Arc2D arc = new Arc2D.Double(x - expand / 2.0, y - expand / 2.0, diameter + expand, diameter + expand, startAngle, extent, Arc2D.PIE);
                    sliceArcs[i] = arc;
                    g2.setColor(colors[i]);
                    g2.fill(arc);
                    startAngle += extent;
                }
            }

            int innerD = (int) (diameter * 0.56);
            g2.setColor(Color.WHITE);
            g2.fillOval(cx - innerD / 2, cy - innerD / 2, innerD, innerD);

            g2.setColor(SIDEBAR_BG);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            String centerTop = total + " Lifts";
            FontMetrics fm1 = g2.getFontMetrics();
            g2.drawString(centerTop, cx - fm1.stringWidth(centerTop) / 2, cy - 1);

            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            String centerSub = "100% Total";
            FontMetrics fm2 = g2.getFontMetrics();
            g2.drawString(centerSub, cx - fm2.stringWidth(centerSub) / 2, cy + 15);

            int legendX = x + diameter + 20;
            int legendY = cy - 38;
            for (int i = 0; i < 3; i++) {
                int rowY = legendY + i * 30;
                g2.setColor(colors[i]);
                g2.fillOval(legendX, rowY, 11, 11);

                g2.setColor(SIDEBAR_BG);
                g2.setFont(new Font("Segoe UI", hoveredSlice == i ? Font.BOLD : Font.PLAIN, 12));
                g2.drawString(labels[i], legendX + 16, rowY + 10);

                int pct = total > 0 ? (int) Math.round(values[i] * 100.0 / total) : 0;
                String statText = values[i] + " (" + pct + "%)";
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.drawString(statText, Math.max(legendX + 135, getWidth() - 68), rowY + 10);
            }

            g2.dispose();
        }
    }

    // ==================== 2. مخطط نشاط الصيانة (Accessible Smooth Line Chart) ====================
    private class MaintenanceLinePanel extends JPanel {
        private final List<Ellipse2D> pointHotspots = new ArrayList<>();
        private int hoveredPoint = -1;

        MaintenanceLinePanel() {
            setOpaque(false);
            setFocusable(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleName("Maintenance Activity Line Chart");
            getAccessibleContext().setAccessibleDescription("Displays monthly maintenance visits trend. Press Enter to open Maintenance.");
            ToolTipManager.sharedInstance().registerComponent(this);

            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int prev = hoveredPoint;
                    hoveredPoint = -1;
                    for (int i = 0; i < pointHotspots.size(); i++) {
                        if (pointHotspots.get(i).contains(e.getPoint())) {
                            hoveredPoint = i;
                            break;
                        }
                    }
                    if (prev != hoveredPoint) repaint();
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) { openScreen("Maintenance"); }
            });
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e) { repaint(); }
            });
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                        openScreen("Maintenance");
                    }
                }
            });
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            if (hoveredPoint >= 0 && hoveredPoint < monthLabels.size()) {
                return monthLabels.get(hoveredPoint) + ": " + monthCounts.get(hoveredPoint) + " Maintenance Visit(s) — Click to open";
            }
            return "Click or press Enter to open Maintenance Visits";
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pointHotspots.clear();

            if (isFocusOwner()) {
                g2.setColor(PRIMARY_BLUE);
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);
            }

            int padLeft = 36;
            int padRight = 18;
            int padTop = 14;
            int padBottom = 28;
            int plotW = getWidth() - padLeft - padRight;
            int plotH = getHeight() - padTop - padBottom;

            int maxVal = 5;
            for (int v : monthCounts) {
                if (v > maxVal) maxVal = v;
            }
            int yMax = ((maxVal + 4) / 5) * 5;
            if (yMax < 5) yMax = 5;

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            for (int step = 0; step <= 3; step++) {
                int val = (yMax * step) / 3;
                int yPos = padTop + plotH - (plotH * step) / 3;
                g2.setColor(new Color(230, 238, 248));
                g2.drawLine(padLeft, yPos, padLeft + plotW, yPos);

                g2.setColor(TEXT_MUTED);
                g2.drawString(String.valueOf(val), padLeft - 22, yPos + 4);
            }

            if (monthLabels.isEmpty()) {
                g2.setColor(TEXT_MUTED);
                g2.drawString("No maintenance visits found for selected period.", padLeft + 24, padTop + plotH / 2);
                g2.dispose();
                return;
            }

            int n = monthLabels.size();
            double[] px = new double[n];
            double[] py = new double[n];

            for (int i = 0; i < n; i++) {
                px[i] = (n == 1) ? padLeft + plotW / 2.0 : padLeft + (i * (double) plotW) / (n - 1);
                py[i] = padTop + plotH - (monthCounts.get(i) * (double) plotH) / yMax;

                g2.setColor(SIDEBAR_BG);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String mLbl = monthLabels.get(i);
                int sw = g2.getFontMetrics().stringWidth(mLbl);
                g2.drawString(mLbl, (int) (px[i] - sw / 2.0), padTop + plotH + 20);
            }

            GeneralPath curve = new GeneralPath();
            curve.moveTo(px[0], py[0]);
            for (int i = 0; i < n - 1; i++) {
                double midX = (px[i] + px[i + 1]) / 2.0;
                curve.curveTo(midX, py[i], midX, py[i + 1], px[i + 1], py[i + 1]);
            }

            GeneralPath area = (GeneralPath) curve.clone();
            area.lineTo(px[n - 1], padTop + plotH);
            area.lineTo(px[0], padTop + plotH);
            area.closePath();

            g2.setPaint(new GradientPaint(0, padTop, new Color(66, 133, 214, 55), 0, padTop + plotH, new Color(66, 133, 214, 5)));
            g2.fill(area);

            g2.setColor(PRIMARY_BLUE);
            g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(curve);

            for (int i = 0; i < n; i++) {
                int r = (hoveredPoint == i) ? 11 : 8;
                pointHotspots.add(new Ellipse2D.Double(px[i] - 10, py[i] - 10, 20, 20));

                g2.setColor(Color.WHITE);
                g2.fillOval((int) (px[i] - r / 2.0), (int) (py[i] - r / 2.0), r, r);
                g2.setColor(hoveredPoint == i ? SKY_ACCENT : SIDEBAR_BG);
                g2.setStroke(new BasicStroke(2.0f));
                g2.drawOval((int) (px[i] - r / 2.0), (int) (py[i] - r / 2.0), r, r);
            }

            g2.dispose();
        }
    }

    // ==================== 3. ملخص الفواتير أو المشاريع (Accessible Donut Chart) ====================
    private class InvoicesDonutPanel extends JPanel {
        private final boolean financialMode;

        InvoicesDonutPanel(boolean financialMode) {
            this.financialMode = financialMode;
            setOpaque(false);
            setFocusable(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleName(financialMode ? "Invoices Summary Chart" : "Installation Projects Summary Chart");
            ToolTipManager.sharedInstance().registerComponent(this);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) { openScreen(financialMode ? "Invoices" : "Projects"); }
            });
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e) { repaint(); }
            });
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                        openScreen(financialMode ? "Invoices" : "Projects");
                    }
                }
            });
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            if (financialMode) {
                return "Paid: " + shortMoneyFmt.format(paidInvoicesSum) + " | Pending: " + shortMoneyFmt.format(pendingInvoicesSum) + " — Click to open Invoices";
            }
            return "Completed: " + completedProjectsCount + " | In Progress: " + inProgressProjectsCount + " — Click to open Projects";
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (isFocusOwner()) {
                g2.setColor(PRIMARY_BLUE);
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);
            }

            double primaryVal = financialMode ? paidInvoicesSum : completedProjectsCount;
            double secondaryVal = financialMode ? pendingInvoicesSum : inProgressProjectsCount;
            double total = primaryVal + secondaryVal;
            int pct = total > 0 ? (int) Math.round((primaryVal * 100.0) / total) : 0;

            int diameter = Math.min(getHeight() - 18, 150);
            int cx = 20 + diameter / 2;
            int cy = getHeight() / 2;
            int x = cx - diameter / 2;
            int y = cy - diameter / 2;

            g2.setColor(TABLE_HEADER_BG);
            g2.fillOval(x, y, diameter, diameter);

            if (total > 0) {
                double extent = -(primaryVal * 360.0 / total);
                g2.setColor(SIDEBAR_BG);
                g2.fill(new Arc2D.Double(x, y, diameter, diameter, 90, extent, Arc2D.PIE));
            }

            int innerD = (int) (diameter * 0.58);
            g2.setColor(Color.WHITE);
            g2.fillOval(cx - innerD / 2, cy - innerD / 2, innerD, innerD);

            g2.setColor(SIDEBAR_BG);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 21));
            String pctText = pct + "%";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(pctText, cx - fm.stringWidth(pctText) / 2, cy + 8);

            int infoX = x + diameter + 24;
            int topRowY = cy - 26;

            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.drawString(financialMode ? "Paid Invoices" : "Completed Projects", infoX, topRowY);

            g2.setColor(SIDEBAR_BG);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2.drawString(financialMode ? shortMoneyFmt.format(paidInvoicesSum) : completedProjectsCount + " Projects", infoX, topRowY + 22);

            int botRowY = cy + 20;
            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.drawString(financialMode ? "Pending Invoices" : "In Progress Projects", infoX, botRowY);

            g2.setColor(PRIMARY_BLUE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2.drawString(financialMode ? shortMoneyFmt.format(pendingInvoicesSum) : inProgressProjectsCount + " Projects", infoX, botRowY + 22);

            g2.dispose();
        }
    }

    // ==================== الأيقونات المتجهة المصمتة (Graphics2D Crisp Icons) ====================
    private static class AnalyticsHeaderIcon implements Icon {
        private final int w, h;
        private final Color c1, c2;
        AnalyticsHeaderIcon(int w, int h, Color c1, Color c2) { this.w = w; this.h = h; this.c1 = c1; this.c2 = c2; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c2);
            g2.fillRoundRect(x + 3, y + 15, 5, 13, 2, 2);
            g2.setColor(c1);
            g2.fillRoundRect(x + 12, y + 6, 5, 22, 2, 2);
            g2.setColor(SKY_ACCENT);
            g2.fillRoundRect(x + 21, y + 10, 5, 18, 2, 2);
            g2.dispose();
        }
    }

    private static class CalendarFilterIcon implements Icon {
        private final int w, h;
        private final Color color;
        CalendarFilterIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x + 2, y + 3, 12, 11, 3, 3);
            g2.fillRect(x + 2, y + 3, 12, 4);
            g2.fillRect(x + 5, y + 1, 2, 3);
            g2.fillRect(x + 10, y + 1, 2, 3);
            g2.dispose();
        }
    }

    private static class RefreshSyncIcon implements Icon {
        private final int w, h;
        private final Color color;
        RefreshSyncIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(x + 2, y + 2, w - 4, h - 4, 30, 290);
            g2.drawLine(x + w - 4, y + 2, x + w - 4, y + 6);
            g2.drawLine(x + w - 8, y + 6, x + w - 4, y + 6);
            g2.dispose();
        }
    }

    private static class ElevatorBoxIcon implements Icon {
        private final int w, h;
        private final Color color;
        ElevatorBoxIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.7f));
            g2.drawRoundRect(x + 3, y + 2, w - 6, h - 4, 3, 3);
            g2.drawLine(x + w / 2, y + 2, x + w / 2, y + h - 2);
            g2.dispose();
        }
    }

    // أيقونة مفتاح الصيانة الاحترافية (C-Jaw Spanner Wrench)
    private static class WrenchIcon implements Icon {
        private final int w, h;
        private final Color color;

        WrenchIcon(int w, int h, Color color) {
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
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.translate(x, y);
            g2.scale(w / 24.0, h / 24.0);

            AffineTransform oldTx = g2.getTransform();
            g2.rotate(Math.toRadians(-45), 12, 12);

            // 1. بناء جسم المفتاح الأساسي (الذراع + الرأس الدائري)
            Area wrenchShape = new Area(new RoundRectangle2D.Double(2.5, 9.7, 13.5, 4.6, 4.6, 4.6));
            wrenchShape.add(new Area(new Ellipse2D.Double(12.2, 7.2, 9.6, 9.6)));

            // 2. تفريغ فك المفتاح الأمامي (C-Jaw Opening)
            GeneralPath jawCutout = new GeneralPath();
            jawCutout.moveTo(22.5, 9.8);
            jawCutout.lineTo(17.5, 9.8);
            jawCutout.lineTo(16.3, 12.0);
            jawCutout.lineTo(17.5, 14.2);
            jawCutout.lineTo(22.5, 14.2);
            jawCutout.closePath();
            wrenchShape.subtract(new Area(jawCutout));

            // 3. تفريغ الثقب الدائري في نهاية ذراع المفتاح
            wrenchShape.subtract(new Area(new Ellipse2D.Double(4.1, 11.1, 1.8, 1.8)));

            g2.setColor(color);
            g2.fill(wrenchShape);

            g2.setTransform(oldTx);
            g2.dispose();
        }
    }

    private static class DollarCircleIcon implements Icon {
        private final int w, h;
        private final Color color;
        DollarCircleIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString("$", x + 5, y + h - 4);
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
            Polygon tri = new Polygon(new int[]{x + w / 2, x + w - 1, x + 1}, new int[]{y + 2, y + h - 2, y + h - 2}, 3);
            g2.fill(tri);
            g2.setColor(SIDEBAR_BG);
            g2.fillRect(x + w / 2 - 1, y + 7, 2, 5);
            g2.fillRect(x + w / 2 - 1, y + 13, 2, 2);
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
            g2.fillRoundRect(x + 3, y + 1, w - 6, h - 2, 3, 3);
            g2.setColor(Color.WHITE);
            g2.drawLine(x + 6, y + 5, x + w - 6, y + 5);
            g2.drawLine(x + 6, y + 9, x + w - 6, y + 9);
            g2.drawLine(x + 6, y + 13, x + w - 8, y + 13);
            g2.dispose();
        }
    }

    private static class ProjectBriefcaseIcon implements Icon {
        private final int w, h;
        private final Color color;
        ProjectBriefcaseIcon(int w, int h, Color color) { this.w = w; this.h = h; this.color = color; }
        @Override public int getIconWidth() { return w; }
        @Override public int getIconHeight() { return h; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillRoundRect(x + 2, y + 5, w - 4, h - 7, 3, 3);
            g2.drawRect(x + 6, y + 2, w - 12, 3);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new DashboardForm().setVisible(true));
    }
}