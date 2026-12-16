package com.mycompany.elevatormanagmentsystem.ui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ReportExportUtil {

    private static final Color SIDEBAR_BG = new Color(18, 63, 119);    // #123F77
    private static final Color PRIMARY_BLUE = new Color(36, 99, 175);  // #2463AF

    /**
     * تصدير أي جدول JTable إلى ملف CSV جاهز للفتح في Excel (مع تجاهل عمود Actions)
     */
    public static void exportTableToCSV(Component parent, JTable table, String defaultFileName) {
        if (table == null || table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent,
                    "No data available in the table to export.",
                    "Export Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Report as CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Spreadsheet (*.csv)", "csv"));
        String timestamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        chooser.setSelectedFile(new File(defaultFileName + "_" + timestamp + ".csv"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }

        try (OutputStream os = new FileOutputStream(file);
             OutputStreamWriter osw = new OutputStreamWriter(os, StandardCharsets.UTF_8);
             PrintWriter writer = new PrintWriter(osw)) {

            // كتابة UTF-8 BOM لضمان عرض النصوص بشكل سليم في Microsoft Excel
            os.write(0xEF);
            os.write(0xBB);
            os.write(0xBF);

            TableModel model = table.getModel();
            int colCount = model.getColumnCount();

            // كتابة أسماء الأعمدة (مع استبعاد عمود Actions)
            boolean firstCol = true;
            for (int c = 0; c < colCount; c++) {
                String colName = model.getColumnName(c);
                if ("Actions".equalsIgnoreCase(colName)) continue;
                if (!firstCol) writer.print(",");
                writer.print(escapeCsv(colName));
                firstCol = false;
            }
            writer.println();

            // كتابة الصفوف (مع استبعاد عمود Actions)
            for (int r = 0; r < model.getRowCount(); r++) {
                firstCol = true;
                for (int c = 0; c < colCount; c++) {
                    if ("Actions".equalsIgnoreCase(model.getColumnName(c))) continue;
                    if (!firstCol) writer.print(",");
                    Object val = model.getValueAt(r, c);
                    writer.print(escapeCsv(val != null ? val.toString() : ""));
                    firstCol = false;
                }
                writer.println();
            }

            JOptionPane.showMessageDialog(parent,
                    "Report exported successfully to:\n" + file.getAbsolutePath(),
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent,
                    "Failed to export CSV file:\n" + ex.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String escapeCsv(String value) {
        String clean = value.replace("\"", "\"\"");
        if (clean.contains(",") || clean.contains("\"") || clean.contains("\n")) {
            return "\"" + clean + "\"";
        }
        return clean;
    }

    /**
     * نافذة معاينة وطباعة الفاتورة / حفظها كملف PDF
     */
    public static void showInvoicePrintPreview(
            Component parent,
            String invoiceId,
            String clientName,
            String projectOrDesc,
            String issueDate,
            String dueDate,
            String amount,
            String status
    ) {
        String safeId = (invoiceId != null && !invoiceId.isBlank()) ? invoiceId : "—";
        String safeClient = (clientName != null && !clientName.isBlank()) ? clientName : "—";
        String safeDesc = (projectOrDesc != null && !projectOrDesc.isBlank()) ? projectOrDesc : "—";
        String safeIssue = (issueDate != null && !issueDate.isBlank()) ? issueDate : "—";
        String safeDue = (dueDate != null && !dueDate.isBlank()) ? dueDate : "—";
        String safeAmount = (amount != null && !amount.isBlank()) ? amount : "$0.00";
        String safeStatus = (status != null && !status.isBlank()) ? status : "UNPAID";

        Window owner = (parent instanceof Window)
                ? (Window) parent
                : (parent != null ? SwingUtilities.getWindowAncestor(parent) : null);

        JDialog previewDialog = new JDialog(owner, "Invoice Print Preview - #" + safeId, Dialog.ModalityType.APPLICATION_MODAL);
        previewDialog.setSize(680, 760);
        previewDialog.setLocationRelativeTo(owner != null ? owner : parent);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(new Color(240, 245, 252));
        root.setBorder(new EmptyBorder(16, 18, 16, 18));

        String statusColor = "PAID".equalsIgnoreCase(safeStatus) ? "#1AA85C" : "#C82A2A";

        String htmlTemplate = """
            <html>
            <body style="font-family: 'Segoe UI', Arial, sans-serif; color: #1E293B; padding: 24px; background-color: #FFFFFF;">
                <table width="100%" cellpadding="0" cellspacing="0" style="border-bottom: 3px solid #123F77; padding-bottom: 14px;">
                    <tr>
                        <td>
                            <div style="font-size: 22px; font-weight: bold; color: #123F77;">ELEVATOR MANAGEMENT SYSTEM</div>
                            <div style="font-size: 12px; color: #5F738C; margin-top: 4px;">Installation &bull; Modernization &bull; Preventive Maintenance</div>
                        </td>
                        <td align="right">
                            <div style="font-size: 24px; font-weight: bold; color: #2463AF;">INVOICE</div>
                            <div style="font-size: 13px; color: #123F77; margin-top: 4px;"><b>Invoice #:</b> {{ID}}</div>
                        </td>
                    </tr>
                </table>

                <br/>

                <table width="100%" cellpadding="6" cellspacing="0" style="background-color: #F4F8FD; border: 1px solid #CEDDF0;">
                    <tr>
                        <td width="55%">
                            <div style="font-size: 11px; color: #5F738C; text-transform: uppercase;">Billed To</div>
                            <div style="font-size: 15px; font-weight: bold; color: #123F77; margin-top: 3px;">{{CLIENT}}</div>
                        </td>
                        <td width="45%" align="right">
                            <div style="font-size: 12px;"><b>Issue Date:</b> {{ISSUE_DATE}}</div>
                            <div style="font-size: 12px; margin-top: 3px;"><b>Due Date:</b> {{DUE_DATE}}</div>
                            <div style="font-size: 12px; margin-top: 3px;"><b>Status:</b> <span style="color: {{STATUS_COLOR}}; font-weight: bold;">{{STATUS}}</span></div>
                        </td>
                    </tr>
                </table>

                <br/><br/>

                <table width="100%" cellpadding="10" cellspacing="0" style="border-collapse: collapse; border: 1px solid #CEDDF0;">
                    <thead>
                        <tr style="background-color: #123F77; color: #FFFFFF;">
                            <th align="left" style="font-size: 13px;">Description / Project Reference</th>
                            <th align="right" style="font-size: 13px;">Total Amount</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td style="font-size: 13px; border-bottom: 1px solid #E2ECF9;">{{DESC}}</td>
                            <td align="right" style="font-size: 14px; font-weight: bold; border-bottom: 1px solid #E2ECF9;">{{AMOUNT}}</td>
                        </tr>
                    </tbody>
                </table>

                <br/>

                <table width="100%" cellpadding="8" cellspacing="0">
                    <tr>
                        <td width="60%"></td>
                        <td width="40%" style="background-color: #E2ECF9; border-left: 4px solid #123F77;">
                            <table width="100%">
                                <tr>
                                    <td style="font-size: 14px; font-weight: bold; color: #123F77;">GRAND TOTAL:</td>
                                    <td align="right" style="font-size: 16px; font-weight: bold; color: #123F77;">{{AMOUNT}}</td>
                                </tr>
                            </table>
                        </td>
                    </tr>
                </table>

                <br/><br/><br/>
                <div style="border-top: 1px solid #CEDDF0; padding-top: 12px; font-size: 11px; color: #5F738C; text-align: center;">
                    Thank you for trusting Elevator Management System. For billing inquiries, contact billing@elevators.ps
                </div>
            </body>
            </html>
            """;

        String html = htmlTemplate
                .replace("{{ID}}", escapeHtml(safeId))
                .replace("{{CLIENT}}", escapeHtml(safeClient))
                .replace("{{ISSUE_DATE}}", escapeHtml(safeIssue))
                .replace("{{DUE_DATE}}", escapeHtml(safeDue))
                .replace("{{STATUS_COLOR}}", statusColor)
                .replace("{{STATUS}}", escapeHtml(safeStatus.toUpperCase()))
                .replace("{{DESC}}", escapeHtml(safeDesc))
                .replace("{{AMOUNT}}", escapeHtml(safeAmount));

        JEditorPane editorPane = new JEditorPane("text/html", html);
        editorPane.setEditable(false);
        editorPane.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(editorPane);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(206, 221, 240)));
        root.add(scrollPane, BorderLayout.CENTER);

        // شريط الأزرار السفلي
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomBar.setOpaque(false);

        JButton btnClose = new JButton("Close");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnClose.setForeground(SIDEBAR_BG);
        btnClose.setBackground(Color.WHITE);
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.setPreferredSize(new Dimension(100, 38));
        btnClose.addActionListener(e -> previewDialog.dispose());

        JButton btnPrint = new JButton("Print / Save as PDF");
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnPrint.setForeground(Color.WHITE);
        btnPrint.setBackground(PRIMARY_BLUE);
        btnPrint.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPrint.setPreferredSize(new Dimension(175, 38));
        btnPrint.addActionListener(e -> {
            try {
                boolean done = editorPane.print();
                if (done) {
                    JOptionPane.showMessageDialog(previewDialog, "Document sent to printer / PDF generator.", "Printed", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(previewDialog, "Printing failed: " + ex.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        bottomBar.add(btnClose);
        bottomBar.add(btnPrint);
        root.add(bottomBar, BorderLayout.SOUTH);

        previewDialog.setContentPane(root);
        previewDialog.setVisible(true);
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}