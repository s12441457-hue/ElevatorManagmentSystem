package com.mycompany.elevatormanagmentsystem.dao;

import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.Invoice;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {

    public boolean addInvoice(Invoice invoice) throws SQLException {
        BigDecimal total = invoice.getTotalAmount() != null ? invoice.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal paid = invoice.getPaidAmount() != null ? invoice.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal remaining = total.subtract(paid);
        String status = (invoice.getPaymentStatus() != null && !invoice.getPaymentStatus().isBlank())
                ? invoice.getPaymentStatus()
                : resolvePaymentStatus(total, paid);
        LocalDate date = invoice.getIssueDate() != null ? invoice.getIssueDate() : LocalDate.now();

        invoice.setIssueDate(date);
        invoice.setTotalAmount(total);
        invoice.setPaidAmount(paid);
        invoice.setRemainingBalance(remaining);
        invoice.setPaymentStatus(status);

        String sql = "INSERT INTO Invoices "
                + "(InvoiceID, IssueDate, TotalAmount, PaidAmount, "
                + "InvoiceType, PaymentStatus, ClientID, ProjectID, MaintenanceID) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, invoice.getInvoiceId());
            ps.setDate(2, Date.valueOf(date));
            ps.setBigDecimal(3, total);
            ps.setBigDecimal(4, paid);
            ps.setString(5, invoice.getInvoiceType());
            ps.setString(6, status);
            ps.setInt(7, invoice.getClientId());

            if (invoice.getProjectId() != null) {
                ps.setInt(8, invoice.getProjectId());
            } else {
                ps.setNull(8, Types.INTEGER);
            }

            if (invoice.getMaintenanceId() != null) {
                ps.setInt(9, invoice.getMaintenanceId());
            } else {
                ps.setNull(9, Types.INTEGER);
            }

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateInvoice(Invoice invoice) throws SQLException {
        BigDecimal total = invoice.getTotalAmount() != null ? invoice.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal paid = invoice.getPaidAmount() != null ? invoice.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal remaining = total.subtract(paid);
        String status = (invoice.getPaymentStatus() != null && !invoice.getPaymentStatus().isBlank())
                ? invoice.getPaymentStatus()
                : resolvePaymentStatus(total, paid);
        LocalDate date = invoice.getIssueDate() != null ? invoice.getIssueDate() : LocalDate.now();

        invoice.setIssueDate(date);
        invoice.setTotalAmount(total);
        invoice.setPaidAmount(paid);
        invoice.setRemainingBalance(remaining);
        invoice.setPaymentStatus(status);

        String sql = "UPDATE Invoices SET "
                + "IssueDate = ?, TotalAmount = ?, PaidAmount = ?, "
                + "InvoiceType = ?, PaymentStatus = ?, ClientID = ?, ProjectID = ?, MaintenanceID = ? "
                + "WHERE InvoiceID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(date));
            ps.setBigDecimal(2, total);
            ps.setBigDecimal(3, paid);
            ps.setString(4, invoice.getInvoiceType());
            ps.setString(5, status);
            ps.setInt(6, invoice.getClientId());

            if (invoice.getProjectId() != null) {
                ps.setInt(7, invoice.getProjectId());
            } else {
                ps.setNull(7, Types.INTEGER);
            }

            if (invoice.getMaintenanceId() != null) {
                ps.setInt(8, invoice.getMaintenanceId());
            } else {
                ps.setNull(8, Types.INTEGER);
            }

            ps.setInt(9, invoice.getInvoiceId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteInvoice(int invoiceId) throws SQLException {
        String sql = "DELETE FROM Invoices WHERE InvoiceID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, invoiceId);
            return ps.executeUpdate() > 0;
        }
    }

    public Invoice getInvoiceById(int invoiceId) throws SQLException {
        String sql = "SELECT InvoiceID, IssueDate, TotalAmount, PaidAmount, RemainingBalance, "
                + "InvoiceType, PaymentStatus, ClientID, ProjectID, MaintenanceID "
                + "FROM Invoices WHERE InvoiceID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToInvoice(rs);
                }
            }
        }
        return null;
    }

    public List<Invoice> getAllInvoices() throws SQLException {
        List<Invoice> list = new ArrayList<>();
        String sql = "SELECT InvoiceID, IssueDate, TotalAmount, PaidAmount, RemainingBalance, "
                + "InvoiceType, PaymentStatus, ClientID, ProjectID, MaintenanceID "
                + "FROM Invoices ORDER BY InvoiceID";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToInvoice(rs));
            }
        }
        return list;
    }

    private Invoice mapResultSetToInvoice(ResultSet rs) throws SQLException {
        int invoiceId = rs.getInt("InvoiceID");
        Date sqlDate = rs.getDate("IssueDate");
        LocalDate issueDate = (sqlDate != null) ? sqlDate.toLocalDate() : null;
        BigDecimal totalAmount = rs.getBigDecimal("TotalAmount");
        BigDecimal paidAmount = rs.getBigDecimal("PaidAmount");
        BigDecimal remainingBalance = rs.getBigDecimal("RemainingBalance");
        String invoiceType = rs.getString("InvoiceType");
        String paymentStatus = rs.getString("PaymentStatus");
        int clientId = rs.getInt("ClientID");

        int projVal = rs.getInt("ProjectID");
        Integer projectId = rs.wasNull() ? null : projVal;

        int maintVal = rs.getInt("MaintenanceID");
        Integer maintenanceId = rs.wasNull() ? null : maintVal;

        return new Invoice(
                invoiceId,
                issueDate,
                totalAmount,
                paidAmount,
                remainingBalance,
                invoiceType,
                paymentStatus,
                clientId,
                projectId,
                maintenanceId
        );
    }

     public int getNextInvoiceId() throws SQLException {
    String sql = "SELECT COALESCE(MAX(InvoiceID), 0) + 1 FROM Invoices";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
            return rs.getInt(1);
        }
    }
    return 1;
} 
    private String resolvePaymentStatus(BigDecimal total, BigDecimal paid) {
        if (paid.compareTo(BigDecimal.ZERO) == 0) {
            return "Unpaid";
        }
        if (paid.compareTo(total) == 0 && total.compareTo(BigDecimal.ZERO) > 0) {
            return "Paid";
        }
        return "Partially Paid";
    }
}