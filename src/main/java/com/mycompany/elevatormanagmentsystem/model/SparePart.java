package com.mycompany.elevatormanagmentsystem.model;

import java.math.BigDecimal;

public class SparePart {
    private int partId;
    private String partName;
    private BigDecimal unitPrice;
    private int stockQuantity;
    private int reorderLevel;

    public SparePart() {}

    public SparePart(int partId, String partName, BigDecimal unitPrice, int stockQuantity, int reorderLevel) {
        this.partId = partId;
        this.partName = partName;
        this.unitPrice = unitPrice;
        this.stockQuantity = stockQuantity;
        this.reorderLevel = reorderLevel;
    }

    public int getPartId() { return partId; }
    public void setPartId(int partId) { this.partId = partId; }

    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }

    @Override
    public String toString() {
        return partId + " - " + partName;
    }
}