
package com.mycompany.elevatormanagmentsystem.dao;

import com.mycompany.elevatormanagmentsystem.model.InstallationProject;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstallationProjectsDAO {

    private final Connection connection;

    public InstallationProjectsDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null."
            );
        }

        this.connection = connection;
    }
    public boolean addProject(InstallationProject project)
            throws SQLException {

        validateProject(project);

        String sql =
                "INSERT INTO Installation_Projects "
                + "(ProjectID, ProjectName, StartDate, "
                + "ExpectedEndDate, Status, LeadEngineerID, BuildingID) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {

            stmt.setInt(1, project.getProjectId());

            stmt.setString(
                    2,
                    project.getProjectName().trim()
            );

            stmt.setDate(
                    3,
                    Date.valueOf(project.getStartDate())
            );

            stmt.setDate(
                    4,
                    Date.valueOf(project.getExpectedEndDate())
            );

            stmt.setString(
                    5,
                    project.getStatus()
            );

            stmt.setInt(
                    6,
                    project.getLeadEngineerId()
            );

            stmt.setInt(
                    7,
                    project.getBuildingId()
            );

            return stmt.executeUpdate() > 0;
        }
    }

    public List<InstallationProject> getProjects()
            throws SQLException {

        List<InstallationProject> projects =
                new ArrayList<>();

        String sql =
                "SELECT ProjectID, ProjectName, StartDate, "
                + "ExpectedEndDate, Status, LeadEngineerID, BuildingID "
                + "FROM Installation_Projects "
                + "ORDER BY ProjectID";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                projects.add(
                        mapRowToProject(rs)
                );
            }
        }

        return projects;
    }

    public InstallationProject getProjectById(int projectId)
            throws SQLException {

        if (projectId <= 0) {
            throw new IllegalArgumentException(
                    "Project ID must be greater than 0."
            );
        }

        String sql =
                "SELECT ProjectID, ProjectName, StartDate, "
                + "ExpectedEndDate, Status, LeadEngineerID, BuildingID "
                + "FROM Installation_Projects "
                + "WHERE ProjectID = ?";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {

            stmt.setInt(1, projectId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return mapRowToProject(rs);
                }
            }
        }

        return null;
    }

    public List<InstallationProject> getProjectsByBuildingId(
            int buildingId
    ) throws SQLException {

        if (buildingId <= 0) {
            throw new IllegalArgumentException(
                    "Building ID must be greater than 0."
            );
        }

        List<InstallationProject> projects =
                new ArrayList<>();

        String sql =
                "SELECT ProjectID, ProjectName, StartDate, "
                + "ExpectedEndDate, Status, LeadEngineerID, BuildingID "
                + "FROM Installation_Projects "
                + "WHERE BuildingID = ? "
                + "ORDER BY ProjectID";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {

            stmt.setInt(1, buildingId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    projects.add(
                            mapRowToProject(rs)
                    );
                }
            }
        }

        return projects;
    }

    public List<InstallationProject> getProjectsByLeadEngineerId(
            int leadEngineerId
    ) throws SQLException {

        if (leadEngineerId <= 0) {
            throw new IllegalArgumentException(
                    "Lead Engineer ID must be greater than 0."
            );
        }

        List<InstallationProject> projects =
                new ArrayList<>();

        String sql =
                "SELECT ProjectID, ProjectName, StartDate, "
                + "ExpectedEndDate, Status, LeadEngineerID, BuildingID "
                + "FROM Installation_Projects "
                + "WHERE LeadEngineerID = ? "
                + "ORDER BY ProjectID";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {

            stmt.setInt(1, leadEngineerId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    projects.add(
                            mapRowToProject(rs)
                    );
                }
            }
        }

        return projects;
    }

    public boolean updateProject(InstallationProject project)
            throws SQLException {

        validateProject(project);

        String sql =
                "UPDATE Installation_Projects SET "
                + "ProjectName = ?, "
                + "StartDate = ?, "
                + "ExpectedEndDate = ?, "
                + "Status = ?, "
                + "LeadEngineerID = ?, "
                + "BuildingID = ? "
                + "WHERE ProjectID = ?";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {

            stmt.setString(
                    1,
                    project.getProjectName().trim()
            );

            stmt.setDate(
                    2,
                    Date.valueOf(project.getStartDate())
            );

            stmt.setDate(
                    3,
                    Date.valueOf(project.getExpectedEndDate())
            );

            stmt.setString(
                    4,
                    project.getStatus()
            );

            stmt.setInt(
                    5,
                    project.getLeadEngineerId()
            );

            stmt.setInt(
                    6,
                    project.getBuildingId()
            );

            stmt.setInt(
                    7,
                    project.getProjectId()
            );

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteProject(int projectId)
            throws SQLException {

        if (projectId <= 0) {
            throw new IllegalArgumentException(
                    "Project ID must be greater than 0."
            );
        }

        String sql =
                "DELETE FROM Installation_Projects "
                + "WHERE ProjectID = ?";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {

            stmt.setInt(1, projectId);

            return stmt.executeUpdate() > 0;
        }
    }

    private void validateProject(InstallationProject project) {

        if (project == null) {
            throw new IllegalArgumentException(
                    "Project information cannot be null."
            );
        }

        if (project.getProjectId() <= 0) {
            throw new IllegalArgumentException(
                    "Project ID must be greater than 0."
            );
        }

        if (project.getProjectName() == null
                || project.getProjectName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Project Name is required."
            );
        }

        if (project.getProjectName().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Project Name must not exceed 100 characters."
            );
        }

        if (project.getStartDate() == null) {
            throw new IllegalArgumentException(
                    "Start Date is required."
            );
        }

        if (project.getExpectedEndDate() == null) {
            throw new IllegalArgumentException(
                    "Expected End Date is required."
            );
        }

        if (project.getExpectedEndDate()
                .isBefore(project.getStartDate())) {

            throw new IllegalArgumentException(
                    "Expected End Date cannot be before Start Date."
            );
        }

        if (project.getStatus() == null
                || (!project.getStatus().equals("In Progress")
                && !project.getStatus().equals("Completed"))) {

            throw new IllegalArgumentException(
                    "Status must be In Progress or Completed."
            );
        }

        if (project.getLeadEngineerId() <= 0) {
            throw new IllegalArgumentException(
                    "Please select a valid Lead Engineer."
            );
        }

        if (project.getBuildingId() <= 0) {
            throw new IllegalArgumentException(
                    "Please select a valid Building."
            );
        }
    }


    private InstallationProject mapRowToProject(ResultSet rs)
            throws SQLException {

        return new InstallationProject(
                rs.getInt("ProjectID"),
                rs.getString("ProjectName"),
                rs.getDate("StartDate").toLocalDate(),
                rs.getDate("ExpectedEndDate").toLocalDate(),
                rs.getString("Status"),
                rs.getInt("LeadEngineerID"),
                rs.getInt("BuildingID")
        );
    }
}
