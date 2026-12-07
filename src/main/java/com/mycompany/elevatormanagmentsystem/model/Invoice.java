package com.mycompany.elevatormanagmentsystem.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Invoice {
    private int invoiceId;
    private LocalDate issueDate;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal remainingBalance;
    private String invoiceType;
    private String paymentStatus;
    private int clientId;
    private Integer projectId;
    private Integer maintenanceId;

    public Invoice() {}

    public Invoice(int invoiceId, LocalDate issueDate, BigDecimal totalAmount, BigDecimal paidAmount,
                   BigDecimal remainingBalance, String invoiceType, String paymentStatus,
                   int clientId, Integer projectId, Integer maintenanceId) {
        this.invoiceId = invoiceId;
        this.issueDate = issueDate;
        this.totalAmount = totalAmount;
        this.paidAmount = paidAmount;
        this.remainingBalance = remainingBalance;
        this.invoiceType = invoiceType;
        this.paymentStatus = paymentStatus;
        this.clientId = clientId;
        this.projectId = projectId;
        this.maintenanceId = maintenanceId;
    }

    public int getInvoiceId() { return invoiceId; }
    public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }

    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }

    public BigDecimal getRemainingBalance() { return remainingBalance; }
    public void setRemainingBalance(BigDecimal remainingBalance) { this.remainingBalance = remainingBalance; }

    public String getInvoiceType() { return invoiceType; }
    public void setInvoiceType(String invoiceType) { this.invoiceType = invoiceType; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    public Integer getProjectId() { return projectId; }
    public void setProjectId(Integer projectId) { this.projectId = projectId; }

    public Integer getMaintenanceId() { return maintenanceId; }
    public void setMaintenanceId(Integer maintenanceId) { this.maintenanceId = maintenanceId; }
}