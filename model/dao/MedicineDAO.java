package model.dao;

import model.Medicine;
import model.db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MedicineDAO {

    public static boolean insert(Medicine medicine) throws SQLException {
        String sql = """
            INSERT INTO medicines (medicine_id, name, quantity, expiration_date, price)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, medicine.getMedicineId());
            ps.setString(2, medicine.getName());
            ps.setInt(3, medicine.getQuantity());
            ps.setString(4, medicine.getExpirationDate() != null ? medicine.getExpirationDate().toString() : null);
            ps.setDouble(5, medicine.getPrice());
            return ps.executeUpdate() > 0;
        }
    }

    public static Medicine findById(String medicineId) throws SQLException {
        String sql = "SELECT * FROM medicines WHERE medicine_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, medicineId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public static Medicine findByName(String name) throws SQLException {
        String sql = "SELECT * FROM medicines WHERE LOWER(name) LIKE LOWER(?) LIMIT 1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public static List<Medicine> findAll() throws SQLException {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public static List<Medicine> findExpiringBefore(LocalDate cutoffDate) throws SQLException {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines WHERE expiration_date <= ? ORDER BY expiration_date";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cutoffDate.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public static boolean updateQuantity(String medicineId, int newQuantity) throws SQLException {
        String sql = "UPDATE medicines SET quantity = ? WHERE medicine_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newQuantity);
            ps.setString(2, medicineId);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean update(Medicine medicine) throws SQLException {
        String sql = """
            UPDATE medicines
            SET name = ?, quantity = ?, expiration_date = ?, price = ?
            WHERE medicine_id = ?
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, medicine.getName());
            ps.setInt(2, medicine.getQuantity());
            ps.setString(3, medicine.getExpirationDate() != null ? medicine.getExpirationDate().toString() : null);
            ps.setDouble(4, medicine.getPrice());
            ps.setString(5, medicine.getMedicineId());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean delete(String medicineId) throws SQLException {
        String sql = "DELETE FROM medicines WHERE medicine_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, medicineId);
            return ps.executeUpdate() > 0;
        }
    }

    private static Medicine mapRow(ResultSet rs) throws SQLException {
        String expStr = rs.getString("expiration_date");
        LocalDate exp = (expStr != null && !expStr.isEmpty()) ? LocalDate.parse(expStr) : null;
        return new Medicine(
            rs.getString("medicine_id"),
            rs.getString("name"),
            rs.getInt("quantity"),
            exp,
            rs.getDouble("price")
        );
    }
}
