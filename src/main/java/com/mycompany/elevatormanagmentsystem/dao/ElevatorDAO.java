package com.mycompany.elevatormanagmentsystem.dao;
import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.Elevator;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ElevatorDAO {
    public boolean addElevator(Elevator elevator) throws SQLException {
        String sql = "INSERT INTO elevators "
                + "(elevatorid, model, type, capacity_kg, speed, "
                + "installationyear, status, serialnumber, projectid, buildingid) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, elevator.getElevatorId());
            ps.setString(2, elevator.getModel());
            ps.setString(3, elevator.getType());
            ps.setInt(4, elevator.getCapacityKg());
            ps.setBigDecimal(5, elevator.getSpeed());

            if (elevator.getInstallationYear() == null) {
                ps.setNull(6, Types.INTEGER);
            } else {
                ps.setInt(6, elevator.getInstallationYear());
            }

            ps.setString(7, elevator.getStatus());
            ps.setString(8, elevator.getSerialNumber());

            if (elevator.getProjectId() == null) {
                ps.setNull(9, Types.INTEGER);
            } else {
                ps.setInt(9, elevator.getProjectId());
            }

            ps.setInt(10, elevator.getBuildingId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateElevator(Elevator elevator) throws SQLException {
        String sql = "UPDATE elevators SET "
                + "model = ?, type = ?, capacity_kg = ?, speed = ?, "
                + "installationyear = ?, status = ?, serialnumber = ?, "
                + "projectid = ?, buildingid = ? "
                + "WHERE elevatorid = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, elevator.getModel());
            ps.setString(2, elevator.getType());
            ps.setInt(3, elevator.getCapacityKg());
            ps.setBigDecimal(4, elevator.getSpeed());

            if (elevator.getInstallationYear() == null) {
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(5, elevator.getInstallationYear());
            }
            ps.setString(6, elevator.getStatus());
            ps.setString(7, elevator.getSerialNumber());
            if (elevator.getProjectId() == null) {
                ps.setNull(8, Types.INTEGER);
            } else {
                ps.setInt(8, elevator.getProjectId());
            }

            ps.setInt(9, elevator.getBuildingId());
            ps.setInt(10, elevator.getElevatorId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteElevator(int elevatorId) throws SQLException {

        String sql = "DELETE FROM elevators WHERE elevatorid = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, elevatorId);

            return ps.executeUpdate() > 0;
        }
    }
    public Elevator getElevatorById(int elevatorId) throws SQLException {

        String sql = "SELECT elevatorid, model, type, capacity_kg, speed, "
                + "installationyear, status, serialnumber, projectid, buildingid "
                + "FROM elevators WHERE elevatorid = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, elevatorId);
            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {  return mapResultSetToElevator(rs); }
            }
        }
        return null;
    }
    public List<Elevator> getAllElevators() throws SQLException {
        List<Elevator> elevators = new ArrayList<>();

        String sql = "SELECT elevatorid, model, type, capacity_kg, speed, "
                + "installationyear, status, serialnumber, projectid, buildingid "
                + "FROM elevators ORDER BY elevatorid";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {elevators.add(mapResultSetToElevator(rs)); }
        }
        return elevators;
    }
    private Elevator mapResultSetToElevator(ResultSet rs)
            throws SQLException {

        Elevator elevator = new Elevator();
        elevator.setElevatorId(rs.getInt("elevatorid"));
        elevator.setModel(rs.getString("model"));
        elevator.setType(rs.getString("type"));
        elevator.setCapacityKg(rs.getInt("capacity_kg"));
        elevator.setSpeed(rs.getBigDecimal("speed"));

        int installationYear = rs.getInt("installationyear");

        if (rs.wasNull()) { elevator.setInstallationYear(null);
        } else {
            elevator.setInstallationYear(installationYear);
        }

        elevator.setStatus(rs.getString("status"));
        elevator.setSerialNumber(rs.getString("serialnumber"));

        int projectId = rs.getInt("projectid");

        if (rs.wasNull()) {    elevator.setProjectId(null);
        } else {
            elevator.setProjectId(projectId);
        }

        elevator.setBuildingId(rs.getInt("buildingid"));

        return elevator;
    }
    public int getNextElevatorId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(ElevatorID), 0) + 1 FROM Elevators";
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
