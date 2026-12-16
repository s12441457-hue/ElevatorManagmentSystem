
package com.mycompany.elevatormanagmentsystem.dao;

import com.mycompany.elevatormanagmentsystem.model.Building;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BuildingsDAO {

    private final Connection connection;

    public BuildingsDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Database connection cannot be null."
            );
        }

        this.connection = connection;
    }

    
    public boolean addBuilding(Building building) throws SQLException {

        validateBuilding(building);

        String sql = "INSERT INTO Buildings "
                   + "(BuildingID, BuildingName, City, Street, "
                   + "FloorsCount, ContactPerson, ClientID) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, building.getBuildingId());
            stmt.setString(2, building.getBuildingName().trim());
            stmt.setString(3, building.getCity().trim());
            stmt.setString(4, building.getStreet().trim());
            stmt.setInt(5, building.getFloorsCount());

            setNullableString(
                    stmt,
                    6,
                    building.getContactPerson()
            );

            stmt.setInt(7, building.getClientId());

            return stmt.executeUpdate() > 0;
        }
    }

  
    public List<Building> getBuildings() throws SQLException {

        List<Building> buildings = new ArrayList<>();

        String sql = "SELECT BuildingID, BuildingName, City, Street, "
                   + "FloorsCount, ContactPerson, ClientID "
                   + "FROM Buildings ORDER BY BuildingID";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                buildings.add(mapRowToBuilding(rs));
            }
        }

        return buildings;
    }

    
    public List<Building> getBuildingsByClientId(int clientId)
            throws SQLException {

        if (clientId <= 0) {
            throw new IllegalArgumentException(
                    "Client ID must be greater than 0."
            );
        }

        List<Building> buildings = new ArrayList<>();

        String sql = "SELECT BuildingID, BuildingName, City, Street, "
                   + "FloorsCount, ContactPerson, ClientID "
                   + "FROM Buildings WHERE ClientID = ? "
                   + "ORDER BY BuildingID";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {

            stmt.setInt(1, clientId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    buildings.add(mapRowToBuilding(rs));
                }
            }
        }

        return buildings;
    }

   
    public Building getBuildingById(int buildingId)
            throws SQLException {

        if (buildingId <= 0) {
            throw new IllegalArgumentException(
                    "Building ID must be greater than 0."
            );
        }

        String sql = "SELECT BuildingID, BuildingName, City, Street, "
                   + "FloorsCount, ContactPerson, ClientID "
                   + "FROM Buildings WHERE BuildingID = ?";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {

            stmt.setInt(1, buildingId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return mapRowToBuilding(rs);
                }
            }
        }

        return null;
    }

  
    public boolean updateBuilding(Building building)
            throws SQLException {

        validateBuilding(building);

        String sql = "UPDATE Buildings SET "
                   + "BuildingName = ?, City = ?, Street = ?, "
                   + "FloorsCount = ?, ContactPerson = ?, ClientID = ? "
                   + "WHERE BuildingID = ?";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {

            stmt.setString(1, building.getBuildingName().trim());
            stmt.setString(2, building.getCity().trim());
            stmt.setString(3, building.getStreet().trim());
            stmt.setInt(4, building.getFloorsCount());

            setNullableString(
                    stmt,
                    5,
                    building.getContactPerson()
            );

            stmt.setInt(6, building.getClientId());
            stmt.setInt(7, building.getBuildingId());

            return stmt.executeUpdate() > 0;
        }
    }

   
    public boolean deleteBuilding(int buildingId)
            throws SQLException {

        if (buildingId <= 0) {
            throw new IllegalArgumentException(
                    "Building ID must be greater than 0."
            );
        }

        String sql = "DELETE FROM Buildings WHERE BuildingID = ?";

        try (PreparedStatement stmt =
                     connection.prepareStatement(sql)) {

            stmt.setInt(1, buildingId);

            return stmt.executeUpdate() > 0;
        }
    }

    
    private void validateBuilding(Building building) {

        if (building == null) {
            throw new IllegalArgumentException(
                    "Building information cannot be null."
            );
        }

        if (building.getBuildingId() <= 0) {
            throw new IllegalArgumentException(
                    "Building ID must be greater than 0."
            );
        }

        if (isEmpty(building.getBuildingName())) {
            throw new IllegalArgumentException(
                    "Building Name is required."
            );
        }

        if (building.getBuildingName().trim().length() < 2) {
            throw new IllegalArgumentException(
                    "Building Name must be at least 2 characters long."
            );
        }

        if (building.getBuildingName().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Building Name must not exceed 100 characters."
            );
        }

        if (isEmpty(building.getCity())) {
            throw new IllegalArgumentException(
                    "City is required."
            );
        }

        if (building.getCity().trim().length() > 50) {
            throw new IllegalArgumentException(
                    "City must not exceed 50 characters."
            );
        }

        if (isEmpty(building.getStreet())) {
            throw new IllegalArgumentException(
                    "Street is required."
            );
        }

        if (building.getStreet().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Street must not exceed 100 characters."
            );
        }

        if (building.getFloorsCount() <= 0) {
            throw new IllegalArgumentException(
                    "Floors Count must be greater than 0."
            );
        }

        if (building.getClientId() <= 0) {
            throw new IllegalArgumentException(
                    "Please select a valid client."
            );
        }

        if (building.getContactPerson() != null
                && building.getContactPerson().trim().length() > 100) {

            throw new IllegalArgumentException(
                    "Contact Person must not exceed 100 characters."
            );
        }
    }

    // Check for null, empty, or spaces-only values.
    private boolean isEmpty(String value) {

        return value == null || value.trim().isEmpty();
    }


    private void setNullableString(
            PreparedStatement stmt,
            int parameterIndex,
            String value
    ) throws SQLException {

        if (value == null || value.trim().isEmpty()) {
            stmt.setNull(parameterIndex, Types.VARCHAR);
        } else {
            stmt.setString(parameterIndex, value.trim());
        }
    }

    private Building mapRowToBuilding(ResultSet rs)
            throws SQLException {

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
     public int getNextBuildingId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(BuildingID), 0) + 1 FROM Buildings";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 1;
    }
}
