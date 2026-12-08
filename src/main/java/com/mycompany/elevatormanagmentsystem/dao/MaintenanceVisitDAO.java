
package com.mycompany.elevatormanagmentsystem.dao;

import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.MaintenanceVisit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceVisitDAO {

    public boolean addMaintenanceVisit(MaintenanceVisit visit) throws SQLException {

        String sql = "INSERT INTO Maintenance_and_Visits "
                + "(MaintenanceID, StartDate, EndDate, Cost, MaintenanceType, "
                + "VisitDate, TechnicalReport, ElevatorID, AssignedTechnicianID) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, visit.getMaintenanceId());

            if (visit.getStartDate() == null) {
                pst.setNull(2, java.sql.Types.DATE);
            } else {
                pst.setDate(2, java.sql.Date.valueOf(visit.getStartDate()));
            }

            if (visit.getEndDate() == null) {
                pst.setNull(3, java.sql.Types.DATE);
            } else {
                pst.setDate(3, java.sql.Date.valueOf(visit.getEndDate()));
            }

            pst.setBigDecimal(4, visit.getCost());
            pst.setString(5, visit.getMaintenanceType());

            pst.setDate(6, java.sql.Date.valueOf(visit.getVisitDate()));

            pst.setString(7, visit.getTechnicalReport());
            pst.setInt(8, visit.getElevatorId());
            pst.setInt(9, visit.getAssignedTechnicianId());

            return pst.executeUpdate() > 0;
        }
    }

    public boolean updateMaintenanceVisit(MaintenanceVisit visit) throws SQLException {

        String sql = "UPDATE Maintenance_and_Visits SET "
                + "StartDate = ?, "
                + "EndDate = ?, "
                + "Cost = ?, "
                + "MaintenanceType = ?, "
                + "VisitDate = ?, "
                + "TechnicalReport = ?, "
                + "ElevatorID = ?, "
                + "AssignedTechnicianID = ? "
                + "WHERE MaintenanceID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            if (visit.getStartDate() == null) {
                pst.setNull(1, java.sql.Types.DATE);
            } else {
                pst.setDate(1, java.sql.Date.valueOf(visit.getStartDate()));
            }

            if (visit.getEndDate() == null) {
                pst.setNull(2, java.sql.Types.DATE);
            } else {
                pst.setDate(2, java.sql.Date.valueOf(visit.getEndDate()));
            }

            pst.setBigDecimal(3, visit.getCost());
            pst.setString(4, visit.getMaintenanceType());

            pst.setDate(5, java.sql.Date.valueOf(visit.getVisitDate()));

            pst.setString(6, visit.getTechnicalReport());
            pst.setInt(7, visit.getElevatorId());
            pst.setInt(8, visit.getAssignedTechnicianId());

            pst.setInt(9, visit.getMaintenanceId());

            return pst.executeUpdate() > 0;
        }
    }

    public boolean deleteMaintenanceVisit(int maintenanceId) throws SQLException {

        String sql = "DELETE FROM Maintenance_and_Visits "
                + "WHERE MaintenanceID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, maintenanceId);

            return pst.executeUpdate() > 0;
        }
    }
    public MaintenanceVisit getMaintenanceVisitById(int maintenanceId) throws SQLException {

        String sql = "SELECT * FROM Maintenance_and_Visits "
                + "WHERE MaintenanceID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, maintenanceId);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return mapResultSetToMaintenanceVisit(rs);
                }
            }
        }

        return null;
    }

    // Get all maintenance visits
    public List<MaintenanceVisit> getAllMaintenanceVisits() throws SQLException {

        List<MaintenanceVisit> visits = new ArrayList<>();

        String sql = "SELECT * FROM Maintenance_and_Visits "
                + "ORDER BY MaintenanceID";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                visits.add(mapResultSetToMaintenanceVisit(rs));
            }
        }

        return visits;
    }
    private MaintenanceVisit mapResultSetToMaintenanceVisit(ResultSet rs)
            throws SQLException {

        MaintenanceVisit visit = new MaintenanceVisit();

        visit.setMaintenanceId(rs.getInt("MaintenanceID"));

        java.sql.Date startDate = rs.getDate("StartDate");

        if (startDate != null) {
            visit.setStartDate(startDate.toLocalDate());
        } else {
            visit.setStartDate(null);
        }

        java.sql.Date endDate = rs.getDate("EndDate");

        if (endDate != null) {
            visit.setEndDate(endDate.toLocalDate());
        } else {
            visit.setEndDate(null);
        }

        visit.setCost(rs.getBigDecimal("Cost"));

        visit.setMaintenanceType(rs.getString("MaintenanceType"));

        java.sql.Date visitDate = rs.getDate("VisitDate");

        if (visitDate != null) {
            visit.setVisitDate(visitDate.toLocalDate());
        } else {
            visit.setVisitDate(null);
        }

        visit.setTechnicalReport(rs.getString("TechnicalReport"));

        visit.setElevatorId(rs.getInt("ElevatorID"));

        visit.setAssignedTechnicianId(
                rs.getInt("AssignedTechnicianID")
        );

        return visit;
    }
}
