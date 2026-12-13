package model.dao;

import model.Pharmacist;
import model.db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PharmacistDAO {

    public static boolean insert(Pharmacist pharmacist) throws SQLException {
        String sql = """
            INSERT INTO pharmacists (user_id, name, email, password, phone_number, licence_no)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pharmacist.getUserId());
            ps.setString(2, pharmacist.getName());
            ps.setString(3, pharmacist.getEmail());
            ps.setString(4, pharmacist.getPassword());
            ps.setString(5, pharmacist.getPhoneNumber());
            ps.setString(6, pharmacist.getLicenceNo());
            return ps.executeUpdate() > 0;
        }
    }

    public static Pharmacist findById(String userId) throws SQLException {
        String sql = "SELECT * FROM pharmacists WHERE user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public static Pharmacist findByCredentials(String username, String password) throws SQLException {
        String sql = "SELECT * FROM pharmacists WHERE (LOWER(name) = LOWER(?) OR LOWER(email) = LOWER(?)) AND password = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, username);
            ps.setString(3, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public static List<Pharmacist> findAll() throws SQLException {
        List<Pharmacist> list = new ArrayList<>();
        String sql = "SELECT * FROM pharmacists";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public static boolean update(Pharmacist pharmacist) throws SQLException {
        String sql = """
            UPDATE pharmacists
            SET name = ?, email = ?, password = ?, phone_number = ?, licence_no = ?
            WHERE user_id = ?
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pharmacist.getName());
            ps.setString(2, pharmacist.getEmail());
            ps.setString(3, pharmacist.getPassword());
            ps.setString(4, pharmacist.getPhoneNumber());
            ps.setString(5, pharmacist.getLicenceNo());
            ps.setString(6, pharmacist.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean delete(String userId) throws SQLException {
        String sql = "DELETE FROM pharmacists WHERE user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private static Pharmacist mapRow(ResultSet rs) throws SQLException {
        return new Pharmacist(
            rs.getString("user_id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("password"),
            rs.getString("phone_number"),
            rs.getString("licence_no")
        );
    }
}
