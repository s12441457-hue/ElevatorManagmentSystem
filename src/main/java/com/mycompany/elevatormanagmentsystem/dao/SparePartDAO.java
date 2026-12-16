package com.mycompany.elevatormanagmentsystem.dao;

import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.SparePart;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SparePartDAO {

    public boolean addSparePart(SparePart part) throws SQLException {
        String sql = "INSERT INTO Spare_Parts "
                + "(PartID, PartName, UnitPrice, StockQuantity, ReorderLevel) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, part.getPartId());
            ps.setString(2, part.getPartName());
            ps.setBigDecimal(3, part.getUnitPrice());
            ps.setInt(4, part.getStockQuantity());
            ps.setInt(5, part.getReorderLevel());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateSparePart(SparePart part) throws SQLException {
        String sql = "UPDATE Spare_Parts SET "
                + "PartName = ?, UnitPrice = ?, StockQuantity = ?, ReorderLevel = ? "
                + "WHERE PartID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, part.getPartName());
            ps.setBigDecimal(2, part.getUnitPrice());
            ps.setInt(3, part.getStockQuantity());
            ps.setInt(4, part.getReorderLevel());
            ps.setInt(5, part.getPartId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteSparePart(int partId) throws SQLException {
        String sql = "DELETE FROM Spare_Parts WHERE PartID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, partId);
            return ps.executeUpdate() > 0;
        }
    }

    public SparePart getSparePartById(int partId) throws SQLException {
        String sql = "SELECT PartID, PartName, UnitPrice, StockQuantity, ReorderLevel "
                + "FROM Spare_Parts WHERE PartID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, partId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSparePart(rs);
                }
            }
        }
        return null;
    }

    public List<SparePart> getAllSpareParts() throws SQLException {
        List<SparePart> list = new ArrayList<>();
        String sql = "SELECT PartID, PartName, UnitPrice, StockQuantity, ReorderLevel "
                + "FROM Spare_Parts ORDER BY PartID";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToSparePart(rs));
            }
        }
        return list;
    }

    private SparePart mapResultSetToSparePart(ResultSet rs) throws SQLException {
        SparePart part = new SparePart();
        part.setPartId(rs.getInt("PartID"));
        part.setPartName(rs.getString("PartName"));
        part.setUnitPrice(rs.getBigDecimal("UnitPrice"));
        part.setStockQuantity(rs.getInt("StockQuantity"));
        part.setReorderLevel(rs.getInt("ReorderLevel"));
        return part;
    }
    public int getNextPartId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(PartID), 0) + 1 FROM Spare_Parts";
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