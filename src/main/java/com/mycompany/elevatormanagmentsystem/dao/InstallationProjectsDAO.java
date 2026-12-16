package com.mycompany.elevatormanagmentsystem.dao;

import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.InstallationProject;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstallationProjectsDAO {

    private final Connection externalConnection;

    public InstallationProjectsDAO() {
        this.externalConnection = null;
    }

    public InstallationProjectsDAO(Connection connection) {
        this.externalConnection = connection;
    }

    private Connection resolveConnection() throws SQLException {
        if (externalConnection != null && !externalConnection.isClosed()) {
            return externalConnection;
        }
        return DBConnection.getConnection();
    }

    public boolean addProject(InstallationProject project) throws SQLException {
        validateProject(project);

        String sql = "INSERT INTO Installation_Projects "
                + "(ProjectID, ProjectName, StartDate, ExpectedEndDate, Status, LeadEngineerID, BuildingID) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection con = resolveConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, project.getProjectId());
            stmt.setString(2, project.getProjectName().trim());
            stmt.setDate(3, Date.valueOf(project.getStartDate()));
            stmt.setDate(4, Date.valueOf(project.getExpectedEndDate()));
            stmt.setString(5, project.getStatus());
            stmt.setInt(6, project.getLeadEngineerId());
            stmt.setInt(7, project.getBuildingId());

            return stmt.executeUpdate() > 0;
        } finally {
            if (externalConnection == null && con != null) {
                con.close();
            }
        }
    }

    public List<InstallationProject> getProjects() throws SQLException {
        List<InstallationProject> projects = new ArrayList<>();
        String sql = "SELECT ProjectID, ProjectName, StartDate, ExpectedEndDate, Status, LeadEngineerID, BuildingID "
                + "FROM Installation_Projects ORDER BY ProjectID";

        Connection con = resolveConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                projects.add(mapRowToProject(rs));
            }
        } finally {
            if (externalConnection == null && con != null) {
                con.close();
            }
        }
        return projects;
    }

    public InstallationProject getProjectById(int projectId) throws SQLException {
        if (projectId <= 0) {
            throw new IllegalArgumentException("Project ID must be greater than 0.");
        }

        String sql = "SELECT ProjectID, ProjectName, StartDate, ExpectedEndDate, Status, LeadEngineerID, BuildingID "
                + "FROM Installation_Projects WHERE ProjectID = ?";

        Connection con = resolveConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, projectId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToProject(rs);
                }
            }
        } finally {
            if (externalConnection == null && con != null) {
                con.close();
            }
        }
        return null;
    }

    public boolean updateProject(InstallationProject project) throws SQLException {
        validateProject(project);

        String sql = "UPDATE Installation_Projects SET "
                + "ProjectName = ?, StartDate = ?, ExpectedEndDate = ?, "
                + "Status = ?, LeadEngineerID = ?, BuildingID = ? "
                + "WHERE ProjectID = ?";

        Connection con = resolveConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, project.getProjectName().trim());
            stmt.setDate(2, Date.valueOf(project.getStartDate()));
            stmt.setDate(3, Date.valueOf(project.getExpectedEndDate()));
            stmt.setString(4, project.getStatus());
            stmt.setInt(5, project.getLeadEngineerId());
            stmt.setInt(6, project.getBuildingId());
            stmt.setInt(7, project.getProjectId());

            return stmt.executeUpdate() > 0;
        } finally {
            if (externalConnection == null && con != null) {
                con.close();
            }
        }
    }

    public boolean deleteProject(int projectId) throws SQLException {
        if (projectId <= 0) {
            throw new IllegalArgumentException("Project ID must be greater than 0.");
        }

        String sql = "DELETE FROM Installation_Projects WHERE ProjectID = ?";

        Connection con = resolveConnection();
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, projectId);
            return stmt.executeUpdate() > 0;
        } finally {
            if (externalConnection == null && con != null) {
                con.close();
            }
        }
    }

    private void validateProject(InstallationProject project) {
        if (project == null) {
            throw new IllegalArgumentException("Project information cannot be null.");
        }
        if (project.getProjectId() <= 0) {
            throw new IllegalArgumentException("Project ID must be greater than 0.");
        }
        if (project.getProjectName() == null || project.getProjectName().trim().isEmpty()) {
            throw new IllegalArgumentException("Project Name is required.");
        }
        if (project.getProjectName().trim().length() > 100) {
            throw new IllegalArgumentException("Project Name must not exceed 100 characters.");
        }
        if (project.getStartDate() == null || project.getExpectedEndDate() == null) {
            throw new IllegalArgumentException("Start Date and Expected End Date are required.");
        }
        if (project.getExpectedEndDate().isBefore(project.getStartDate())) {
            throw new IllegalArgumentException("Expected End Date cannot be before Start Date.");
        }
        if (project.getStatus() == null
                || (!project.getStatus().equals("In Progress") && !project.getStatus().equals("Completed"))) {
            throw new IllegalArgumentException("Status must be In Progress or Completed.");
        }
        if (project.getLeadEngineerId() <= 0) {
            throw new IllegalArgumentException("Please select a valid Lead Engineer.");
        }
        if (project.getBuildingId() <= 0) {
            throw new IllegalArgumentException("Please select a valid Building.");
        }
    }

    private InstallationProject mapRowToProject(ResultSet rs) throws SQLException {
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
    public int getNextProjectId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(ProjectID), 0) + 1 FROM InstallationProjects";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 1;
    }
}