package com.mycompany.elevatormanagmentsystem.model;

import java.math.BigDecimal;

public class Elevator {
    private int elevatorId;
    private String model;
    private String type;
    private int capacityKg;
    private BigDecimal speed;
    private Integer installationYear;
    private String status;
    private String serialNumber;
    private Integer projectId;
    private int buildingId;

    public Elevator() {}

    public Elevator(int elevatorId, String model, String type, int capacityKg, BigDecimal speed,
                    Integer installationYear, String status, String serialNumber, Integer projectId, int buildingId) {
        this.elevatorId = elevatorId;
        this.model = model;
        this.type = type;
        this.capacityKg = capacityKg;
        this.speed = speed;
        this.installationYear = installationYear;
        this.status = status;
        this.serialNumber = serialNumber;
        this.projectId = projectId;
        this.buildingId = buildingId;
    }

    public int getElevatorId() { return elevatorId; }
    public void setElevatorId(int elevatorId) { this.elevatorId = elevatorId; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getCapacityKg() { return capacityKg; }
    public void setCapacityKg(int capacityKg) { this.capacityKg = capacityKg; }

    public BigDecimal getSpeed() { return speed; }
    public void setSpeed(BigDecimal speed) { this.speed = speed; }

    public Integer getInstallationYear() { return installationYear; }
    public void setInstallationYear(Integer installationYear) { this.installationYear = installationYear; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }

    public Integer getProjectId() { return projectId; }
    public void setProjectId(Integer projectId) { this.projectId = projectId; }

    public int getBuildingId() { return buildingId; }
    public void setBuildingId(int buildingId) { this.buildingId = buildingId; }

    @Override
    public String toString() {
        return elevatorId + " - " + model + " (" + serialNumber + ")";
    }
}