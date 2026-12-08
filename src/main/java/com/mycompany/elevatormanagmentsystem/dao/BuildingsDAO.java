package com.mycompany.elevatormanagmentsystem.dao;

import com.mycompany.elevatormanagmentsystem.model.Building;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BuildingsDAO {
    private final Connection connection;

    public BuildingsDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean addBuilding(Building building) throws SQLException {
        if (building.getBuildingName() == null || building.getBuildingName().trim().length() < 2) {
            throw new IllegalArgumentException("BuildingName must be at least 2 characters long.");
        }
        if (building.getFloorsCount() <= 0) {
            throw new IllegalArgumentException("FloorsCount must be greater than 0.");
        }

        String sql = "INSERT INTO Buildings (BuildingID, BuildingName, City, Street, FloorsCount, ContactPerson, ClientID) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, building.getBuildingId());
            stmt.setString(2, building.getBuildingName().trim());
            stmt.setString(3, building.getCity().trim());
            stmt.setString(4, building.getStreet().trim());
            stmt.setInt(5, building.getFloorsCount());

            if (building.getContactPerson() != null && !building.getContactPerson().trim().isEmpty()) {
                stmt.setString(6, building.getContactPerson().trim());
            } else {
                stmt.setNull(6, Types.VARCHAR);
            }

            stmt.setInt(7, building.getClientId());
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Building> getBuildings() throws SQLException {
        List<Building> buildings = new ArrayList<>();
        String sql = "SELECT BuildingID, BuildingName, City, Street, FloorsCount, ContactPerson, ClientID " +
                     "FROM Buildings ORDER BY BuildingID";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                buildings.add(mapRowToBuilding(rs));
            }
        }
        return buildings;
    }

    public List<Building> getBuildingsByClientId(int clientId) throws SQLException {
        List<Building> buildings = new ArrayList<>();
        String sql = "SELECT BuildingID, BuildingName, City, Street, FloorsCount, ContactPerson, ClientID " +
                     "FROM Buildings WHERE ClientID = ? ORDER BY BuildingID";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    buildings.add(mapRowToBuilding(rs));
                }
            }
        }
        return buildings;
    }

    public Building getBuildingById(int buildingId) throws SQLException {
        String sql = "SELECT BuildingID, BuildingName, City, Street, FloorsCount, ContactPerson, ClientID " +
                     "FROM Buildings WHERE BuildingID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, buildingId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBuilding(rs);
                }
            }
        }
        return null;
    }

    public boolean updateBuilding(Building building) throws SQLException {
        if (building.getBuildingName() == null || building.getBuildingName().trim().length() < 2) {
            throw new IllegalArgumentException("BuildingName must be at least 2 characters long.");
        }
        if (building.getFloorsCount() <= 0) {
            throw new IllegalArgumentException("FloorsCount must be greater than 0.");
        }

        String sql = "UPDATE Buildings SET BuildingName = ?, City = ?, Street = ?, " +
                     "FloorsCount = ?, ContactPerson = ?, ClientID = ? WHERE BuildingID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, building.getBuildingName().trim());
            stmt.setString(2, building.getCity().trim());
            stmt.setString(3, building.getStreet().trim());
            stmt.setInt(4, building.getFloorsCount());

            if (building.getContactPerson() != null && !building.getContactPerson().trim().isEmpty()) {
                stmt.setString(5, building.getContactPerson().trim());
            } else {
                stmt.setNull(5, Types.VARCHAR);
            }

            stmt.setInt(6, building.getClientId());
            stmt.setInt(7, building.getBuildingId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteBuilding(int buildingId) throws SQLException {
        String sql = "DELETE FROM Buildings WHERE BuildingID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, buildingId);
            return stmt.executeUpdate() > 0;
        }
    }

    private Building mapRowToBuilding(ResultSet rs) throws SQLException {
        return new Building(
                rs.getInt("BuildingID"),
                rs.getString("BuildingName"),
                rs.getString("City"),
                rs.getString("Street"),
                rs.getInt("FloorsCount"),
                rs.getString("ContactPerson"),
                rs.getInt("ClientID")
        );
    }
}