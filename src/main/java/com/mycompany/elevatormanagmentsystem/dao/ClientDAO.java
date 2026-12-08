package com.mycompany.elevatormanagmentsystem.dao;

import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.Client;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public List<Client> getAllClients() throws SQLException {
        List<Client> list = new ArrayList<>();
        String sql = "SELECT client_id, first_name, middle_name, last_name, phone, email, city, street "
                   + "FROM clients ORDER BY client_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Client c = new Client();
                c.setClientId(rs.getInt("client_id"));
                c.setFirstName(rs.getString("first_name"));
                c.setMiddleName(rs.getString("middle_name"));
                c.setLastName(rs.getString("last_name"));
                c.setPhone(rs.getString("phone"));
                c.setEmail(rs.getString("email"));
                c.setCity(rs.getString("city"));
                c.setStreet(rs.getString("street"));
                list.add(c);
            }
        }
        return list;
    }

    public boolean addClient(Client c) throws SQLException {
        String sql = "INSERT INTO clients (client_id, first_name, middle_name, last_name, phone, email, city, street) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, c.getClientId());
            ps.setString(2, c.getFirstName());
            ps.setString(3, c.getMiddleName());
            ps.setString(4, c.getLastName());
            ps.setString(5, c.getPhone());
            ps.setString(6, c.getEmail());
            ps.setString(7, c.getCity());
            ps.setString(8, c.getStreet());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateClient(Client c) throws SQLException {
        String sql = "UPDATE clients SET first_name=?, middle_name=?, last_name=?, phone=?, email=?, city=?, street=? "
                   + "WHERE client_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getFirstName());
            ps.setString(2, c.getMiddleName());
            ps.setString(3, c.getLastName());
            ps.setString(4, c.getPhone());
            ps.setString(5, c.getEmail());
            ps.setString(6, c.getCity());
            ps.setString(7, c.getStreet());
            ps.setInt(8, c.getClientId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteClient(int clientId) throws SQLException {
        String sql = "DELETE FROM clients WHERE client_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, clientId);
            return ps.executeUpdate() > 0;
        }
    }
}