package com.mycompany.elevatormanagmentsystem.model;

import java.time.LocalDate;

public class InstallationProject {
    private int projectId;
    private String projectName;
    private LocalDate startDate;
    private LocalDate expectedEndDate;
    private String status;
    private int leadEngineerId;
    private int buildingId;

    public InstallationProject() {}

    public InstallationProject(int projectId, String projectName, LocalDate startDate,
                               LocalDate expectedEndDate, String status, int leadEngineerId, int buildingId) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.startDate = startDate;
        this.expectedEndDate = expectedEndDate;
        this.status = status;
        this.leadEngineerId = leadEngineerId;
        this.buildingId = buildingId;
    }

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getExpectedEndDate() { return expectedEndDate; }
    public void setExpectedEndDate(LocalDate expectedEndDate) { this.expectedEndDate = expectedEndDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getLeadEngineerId() { return leadEngineerId; }
    public void setLeadEngineerId(int leadEngineerId) { this.leadEngineerId = leadEngineerId; }

    public int getBuildingId() { return buildingId; }
    public void setBuildingId(int buildingId) { this.buildingId = buildingId; }

    @Override
    public String toString() {
        return projectId + " - " + projectName;
    }
}