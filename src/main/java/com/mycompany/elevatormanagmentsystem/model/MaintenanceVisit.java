package com.mycompany.elevatormanagmentsystem.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MaintenanceVisit {
    private int maintenanceId;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal cost;
    private String maintenanceType;
    private LocalDate visitDate;
    private String technicalReport;
    private int elevatorId;
    private int assignedTechnicianId;

    public MaintenanceVisit() {}

    public MaintenanceVisit(int maintenanceId, LocalDate startDate, LocalDate endDate, BigDecimal cost,
                            String maintenanceType, LocalDate visitDate, String technicalReport,
                            int elevatorId, int assignedTechnicianId) {
        this.maintenanceId = maintenanceId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.cost = cost;
        this.maintenanceType = maintenanceType;
        this.visitDate = visitDate;
        this.technicalReport = technicalReport;
        this.elevatorId = elevatorId;
        this.assignedTechnicianId = assignedTechnicianId;
    }

    public int getMaintenanceId() { return maintenanceId; }
    public void setMaintenanceId(int maintenanceId) { this.maintenanceId = maintenanceId; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }

    public String getMaintenanceType() { return maintenanceType; }
    public void setMaintenanceType(String maintenanceType) { this.maintenanceType = maintenanceType; }

    public LocalDate getVisitDate() { return visitDate; }
    public void setVisitDate(LocalDate visitDate) { this.visitDate = visitDate; }

    public String getTechnicalReport() { return technicalReport; }
    public void setTechnicalReport(String technicalReport) { this.technicalReport = technicalReport; }

    public int getElevatorId() { return elevatorId; }
    public void setElevatorId(int elevatorId) { this.elevatorId = elevatorId; }

    public int getAssignedTechnicianId() { return assignedTechnicianId; }
    public void setAssignedTechnicianId(int assignedTechnicianId) { this.assignedTechnicianId = assignedTechnicianId; }
}