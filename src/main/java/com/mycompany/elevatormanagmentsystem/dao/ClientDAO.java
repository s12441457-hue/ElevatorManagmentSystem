
package com.mycompany.elevatormanagmentsystem.dao;

import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

   
    public List<Client> getAllClients() throws SQLException {

        List<Client> list = new ArrayList<>();

        String sql = "SELECT ClientID, FirstName, MiddleName, LastName, "
                   + "Phone, Email, City, Street "
                   + "FROM Clients ORDER BY ClientID";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Client c = new Client();

                c.setClientId(rs.getInt("ClientID"));
                c.setFirstName(rs.getString("FirstName"));
                c.setMiddleName(rs.getString("MiddleName"));
                c.setLastName(rs.getString("LastName"));
                c.setPhone(rs.getString("Phone"));
                c.setEmail(rs.getString("Email"));
                c.setCity(rs.getString("City"));
                c.setStreet(rs.getString("Street"));

                list.add(c);
            }
        }

        return list;
    }

   
    public boolean addClient(Client c) throws SQLException {

        validateClient(c);

        String sql = "INSERT INTO Clients "
                   + "(ClientID, FirstName, MiddleName, LastName, "
                   + "Phone, Email, City, Street) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, c.getClientId());
            ps.setString(2, c.getFirstName().trim());

            setNullableString(ps, 3, c.getMiddleName());

            ps.setString(4, c.getLastName().trim());
            ps.setString(5, c.getPhone().trim());

            setNullableString(ps, 6, c.getEmail());

            ps.setString(7, c.getCity().trim());
            ps.setString(8, c.getStreet().trim());

            return ps.executeUpdate() > 0;
        }
    }

 
    public boolean updateClient(Client c) throws SQLException {

        validateClient(c);

        String sql = "UPDATE Clients SET "
                   + "FirstName = ?, MiddleName = ?, LastName = ?, "
                   + "Phone = ?, Email = ?, City = ?, Street = ? "
                   + "WHERE ClientID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getFirstName().trim());

            setNullableString(ps, 2, c.getMiddleName());

            ps.setString(3, c.getLastName().trim());
            ps.setString(4, c.getPhone().trim());

            setNullableString(ps, 5, c.getEmail());

            ps.setString(6, c.getCity().trim());
            ps.setString(7, c.getStreet().trim());
            ps.setInt(8, c.getClientId());

            return ps.executeUpdate() > 0;
        }
    }

    
    public boolean deleteClient(int clientId) throws SQLException {

        if (clientId <= 0) {
            throw new IllegalArgumentException(
                    "Client ID must be greater than 0."
            );
        }

        String sql = "DELETE FROM Clients WHERE ClientID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, clientId);

            return ps.executeUpdate() > 0;
        }
    }

    private void validateClient(Client c) {

        if (c == null) {
            throw new IllegalArgumentException(
                    "Client information cannot be null."
            );
        }

        if (c.getClientId() <= 0) {
            throw new IllegalArgumentException(
                    "Client ID must be greater than 0."
            );
        }

        if (isEmpty(c.getFirstName())) {
            throw new IllegalArgumentException(
                    "First Name is required."
            );
        }

        if (isEmpty(c.getLastName())) {
            throw new IllegalArgumentException(
                    "Last Name is required."
            );
        }

        if (isEmpty(c.getPhone())) {
            throw new IllegalArgumentException(
                    "Phone is required."
            );
        }

        if (isEmpty(c.getCity())) {
            throw new IllegalArgumentException(
                    "City is required."
            );
        }

        if (isEmpty(c.getStreet())) {
            throw new IllegalArgumentException(
                    "Street is required."
            );
        }

        if (c.getFirstName().trim().length() > 50
                || c.getLastName().trim().length() > 50
                || (c.getMiddleName() != null
                    && c.getMiddleName().trim().length() > 50)) {

            throw new IllegalArgumentException(
                    "Names must not exceed 50 characters."
            );
        }

        if (c.getPhone().trim().length() > 20) {
            throw new IllegalArgumentException(
                    "Phone must not exceed 20 characters."
            );
        }

        if (c.getEmail() != null && c.getEmail().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Email must not exceed 100 characters."
            );
        }

        if (c.getCity().trim().length() > 50) {
            throw new IllegalArgumentException(
                    "City must not exceed 50 characters."
            );
        }

        if (c.getStreet().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Street must not exceed 100 characters."
            );
        }
    }

   
    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    
    private void setNullableString(
            PreparedStatement ps,
            int parameterIndex,
            String value
    ) throws SQLException {

        if (value == null || value.trim().isEmpty()) {
            ps.setNull(parameterIndex, Types.VARCHAR);
        } else {
            ps.setString(parameterIndex, value.trim());
        }
    }
    public int getNextClientId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(ClientID), 0) + 1 FROM Clients";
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
