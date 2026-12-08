package com.mycompany.elevatormanagmentsystem.dao;

import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.VisitSparePart;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VisitSparePartDAO {

    private final Connection externalConnection;

    public VisitSparePartDAO() {
        this.externalConnection = null;
    }

    public VisitSparePartDAO(Connection connection) {
        this.externalConnection = connection;
    }

    private Connection getConnection() throws SQLException {
        return (externalConnection != null) ? externalConnection : DBConnection.getConnection();
    }

    private void closeIfInternal(Connection conn) {
        if (externalConnection == null && conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

   
    public List<Object[]> getAllDetailed() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = """
            SELECT vsp.MaintenanceID,
                   vsp.PartID,
                   sp.PartName,
                   vsp.QuantityUsed,
                   sp.StockQuantity
            FROM Visit_SpareParts vsp
            JOIN Spare_Parts sp ON vsp.PartID = sp.PartID
            ORDER BY vsp.MaintenanceID ASC, vsp.PartID ASC
            """;
        Connection conn = null;
        try {
            conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getInt("MaintenanceID"),
                        rs.getInt("PartID"),
                        rs.getString("PartName"),
                        rs.getInt("QuantityUsed"),
                        rs.getInt("StockQuantity")
                    });
                }
            }
        } finally {
            closeIfInternal(conn);
        }
        return list;
    }

    public List<Object[]> searchDetailed(String keyword) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = """
            SELECT vsp.MaintenanceID,
                   vsp.PartID,
                   sp.PartName,
                   vsp.QuantityUsed,
                   sp.StockQuantity
            FROM Visit_SpareParts vsp
            JOIN Spare_Parts sp ON vsp.PartID = sp.PartID
            WHERE CAST(vsp.MaintenanceID AS TEXT) ILIKE ?
               OR CAST(vsp.PartID AS TEXT) ILIKE ?
               OR sp.PartName ILIKE ?
            ORDER BY vsp.MaintenanceID ASC, vsp.PartID ASC
            """;
        Connection conn = null;
        try {
            conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(new Object[]{
                            rs.getInt("MaintenanceID"),
                            rs.getInt("PartID"),
                            rs.getString("PartName"),
                            rs.getInt("QuantityUsed"),
                            rs.getInt("StockQuantity")
                        });
                    }
                }
            }
        } finally {
            closeIfInternal(conn);
        }
        return list;
    }

   
    public void insert(VisitSparePart vsp) throws SQLException {
        String sql = "INSERT INTO Visit_SpareParts (MaintenanceID, PartID, QuantityUsed) VALUES (?, ?, ?)";
        Connection conn = null;
        try {
            conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, vsp.getMaintenanceId());
                ps.setInt(2, vsp.getPartId());
                ps.setInt(3, vsp.getQuantityUsed());
                ps.executeUpdate();
            }
        } finally {
            closeIfInternal(conn);
        }
    }

    public void updateQuantity(int maintenanceId, int partId, int newQuantity) throws SQLException {
        Connection conn = null;
        boolean oldAutoCommit = true;
        try {
            conn = getConnection();
            oldAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement del = conn.prepareStatement(
                    "DELETE FROM Visit_SpareParts WHERE MaintenanceID = ? AND PartID = ?")) {
                del.setInt(1, maintenanceId);
                del.setInt(2, partId);
                int deleted = del.executeUpdate();
                if (deleted == 0) {
                    throw new SQLException("The selected record no longer exists.");
                }
            }

            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO Visit_SpareParts (MaintenanceID, PartID, QuantityUsed) VALUES (?, ?, ?)")) {
                ins.setInt(1, maintenanceId);
                ins.setInt(2, partId);
                ins.setInt(3, newQuantity);
                ins.executeUpdate();
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(oldAutoCommit);
                } catch (SQLException ignored) {
                }
            }
            closeIfInternal(conn);
        }
    }

    public void delete(int maintenanceId, int partId) throws SQLException {
        String sql = "DELETE FROM Visit_SpareParts WHERE MaintenanceID = ? AND PartID = ?";
        Connection conn = null;
        try {
            conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, maintenanceId);
                ps.setInt(2, partId);
                ps.executeUpdate();
            }
        } finally {
            closeIfInternal(conn);
        }
    }

    public List<String> getMaintenanceOptions() throws SQLException {
        List<String> items = new ArrayList<>();
        String sql = """
            SELECT mv.MaintenanceID, mv.MaintenanceType, mv.VisitDate
            FROM Maintenance_and_Visits mv
            ORDER BY mv.MaintenanceID ASC
            """;
        Connection conn = null;
        try {
            conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(rs.getInt("MaintenanceID") + " - "
                            + rs.getString("MaintenanceType") + " (" + rs.getDate("VisitDate") + ")");
                }
            }
        } finally {
            closeIfInternal(conn);
        }
        return items;
    }

    public List<String> getSparePartOptions() throws SQLException {
        List<String> items = new ArrayList<>();
        String sql = """
            SELECT PartID, PartName, StockQuantity
            FROM Spare_Parts
            ORDER BY PartID ASC
            """;
        Connection conn = null;
        try {
            conn = getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(rs.getInt("PartID") + " - " + rs.getString("PartName")
                            + " (Stock: " + rs.getInt("StockQuantity") + ")");
                }
            }
        } finally {
            closeIfInternal(conn);
        }
        return items;
    }
}