package com.mycompany.elevatormanagmentsystem.model;

public class VisitSparePart {
    private int maintenanceId;
    private int partId;
    private int quantityUsed;

    public VisitSparePart() {}

    public VisitSparePart(int maintenanceId, int partId, int quantityUsed) {
        this.maintenanceId = maintenanceId;
        this.partId = partId;
        this.quantityUsed = quantityUsed;
    }

    public int getMaintenanceId() { return maintenanceId; }
    public void setMaintenanceId(int maintenanceId) { this.maintenanceId = maintenanceId; }

    public int getPartId() { return partId; }
    public void setPartId(int partId) { this.partId = partId; }

    public int getQuantityUsed() { return quantityUsed; }
    public void setQuantityUsed(int quantityUsed) { this.quantityUsed = quantityUsed; }
}