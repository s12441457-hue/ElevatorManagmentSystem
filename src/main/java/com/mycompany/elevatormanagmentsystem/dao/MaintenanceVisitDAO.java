
package com.mycompany.elevatormanagmentsystem.dao;

import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.MaintenanceVisit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.sql.Date;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceVisitDAO {

    private static final String INSERT_SQL =
            "INSERT INTO Maintenance_and_Visits "
            + "(MaintenanceID, StartDate, EndDate, Cost, MaintenanceType, "
            + "VisitDate, TechnicalReport, ElevatorID, AssignedTechnicianID) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_SQL =
            "UPDATE Maintenance_and_Visits SET "
            + "StartDate = ?, "
            + "EndDate = ?, "
            + "Cost = ?, "
            + "MaintenanceType = ?, "
            + "VisitDate = ?, "
            + "TechnicalReport = ?, "
            + "ElevatorID = ?, "
            + "AssignedTechnicianID = ? "
            + "WHERE MaintenanceID = ?";

    private static final String DELETE_SQL =
            "DELETE FROM Maintenance_and_Visits "
            + "WHERE MaintenanceID = ?";

    private static final String SELECT_BY_ID_SQL =
            "SELECT MaintenanceID, StartDate, EndDate, Cost, "
            + "MaintenanceType, VisitDate, TechnicalReport, "
            + "ElevatorID, AssignedTechnicianID "
            + "FROM Maintenance_and_Visits "
            + "WHERE MaintenanceID = ?";

    private static final String SELECT_ALL_SQL =
            "SELECT MaintenanceID, StartDate, EndDate, Cost, "
            + "MaintenanceType, VisitDate, TechnicalReport, "
            + "ElevatorID, AssignedTechnicianID "
            + "FROM Maintenance_and_Visits "
            + "ORDER BY MaintenanceID";


    public boolean addMaintenanceVisit(MaintenanceVisit visit)
            throws SQLException {

        validateVisit(visit);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(INSERT_SQL)) {

            pst.setInt(1, visit.getMaintenanceId());

            bindVisitFields(pst, visit, 2);

            return pst.executeUpdate() > 0;
        }
    }

    public boolean updateMaintenanceVisit(MaintenanceVisit visit)
            throws SQLException {

        validateVisit(visit);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(UPDATE_SQL)) {

            int nextIndex = bindVisitFields(pst, visit, 1);

            pst.setInt(nextIndex, visit.getMaintenanceId());

            return pst.executeUpdate() > 0;
        }
    }

    public boolean deleteMaintenanceVisit(int maintenanceId)
            throws SQLException {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(DELETE_SQL)) {

            pst.setInt(1, maintenanceId);

            return pst.executeUpdate() > 0;
        }
    }
    public MaintenanceVisit getMaintenanceVisitById(int maintenanceId)
            throws SQLException {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(SELECT_BY_ID_SQL)) {

            pst.setInt(1, maintenanceId);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return mapResultSetToMaintenanceVisit(rs);
                }
            }
        }

        return null;
    }

    public List<MaintenanceVisit> getAllMaintenanceVisits()
            throws SQLException {

        List<MaintenanceVisit> visits = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                visits.add(mapResultSetToMaintenanceVisit(rs));
            }
        }

        return visits;
    }
    private int bindVisitFields(
            PreparedStatement pst,
            MaintenanceVisit visit,
            int startIndex) throws SQLException {

        int index = startIndex;

        setNullableDate(pst, index++, visit.getStartDate());

        setNullableDate(pst, index++, visit.getEndDate());

        pst.setBigDecimal(index++, visit.getCost());

        pst.setString(index++, visit.getMaintenanceType());

        setNullableDate(pst, index++, visit.getVisitDate());

        pst.setString(index++, visit.getTechnicalReport());

        pst.setInt(index++, visit.getElevatorId());

        pst.setInt(index++, visit.getAssignedTechnicianId());

        return index;
    }

    private void setNullableDate(
            PreparedStatement pst,
            int parameterIndex,
            LocalDate date) throws SQLException {

        if (date == null) {
            pst.setNull(parameterIndex, Types.DATE);
        } else {
            pst.setDate(parameterIndex, Date.valueOf(date));
        }
    }

    private LocalDate toLocalDate(Date sqlDate) {

        if (sqlDate == null) {
            return null;
        }

        return sqlDate.toLocalDate();
    }

    private MaintenanceVisit mapResultSetToMaintenanceVisit(ResultSet rs)
            throws SQLException {

        MaintenanceVisit visit = new MaintenanceVisit();

        visit.setMaintenanceId(
                rs.getInt("MaintenanceID")
        );

        visit.setStartDate(
                toLocalDate(rs.getDate("StartDate"))
        );

        visit.setEndDate(
                toLocalDate(rs.getDate("EndDate"))
        );

        visit.setCost(
                rs.getBigDecimal("Cost")
        );

        visit.setMaintenanceType(
                rs.getString("MaintenanceType")
        );

        visit.setVisitDate(
                toLocalDate(rs.getDate("VisitDate"))
        );

        visit.setTechnicalReport(
                rs.getString("TechnicalReport")
        );

        visit.setElevatorId(
                rs.getInt("ElevatorID")
        );

        visit.setAssignedTechnicianId(
                rs.getInt("AssignedTechnicianID")
        );

        return visit;
    }


    private void validateVisit(MaintenanceVisit visit) {

        if (visit == null) {
            throw new IllegalArgumentException(
                    "Maintenance visit cannot be null."
            );
        }

        if (visit.getCost() == null) {
            throw new IllegalArgumentException(
                    "Cost is required."
            );
        }

        if (visit.getCost().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Cost cannot be negative."
            );
        }

        if (visit.getMaintenanceType() == null) {
            throw new IllegalArgumentException(
                    "Maintenance type is required."
            );
        }

        if (visit.getVisitDate() == null) {
            throw new IllegalArgumentException(
                    "Visit date is required."
            );
        }

        if (visit.getStartDate() != null
                && visit.getEndDate() != null
                && visit.getEndDate().isBefore(visit.getStartDate())) {

            throw new IllegalArgumentException(
                    "End date cannot be before start date."
            );
        }
    }
public int getNextMaintenanceId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(MaintenanceID), 0) + 1 FROM Maintenance_and_Visits";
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
