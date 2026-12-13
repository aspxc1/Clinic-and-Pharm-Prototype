package model.dao;

import model.Receptionist;
import model.db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReceptionistDAO {

    public static boolean insert(Receptionist receptionist) throws SQLException {
        String sql = """
            INSERT INTO receptionists (user_id, name, email, password, phone_number, desk_no)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, receptionist.getUserId());
            ps.setString(2, receptionist.getName());
            ps.setString(3, receptionist.getEmail());
            ps.setString(4, receptionist.getPassword());
            ps.setString(5, receptionist.getPhoneNumber());
            ps.setInt(6, receptionist.getDeskNo());
            return ps.executeUpdate() > 0;
        }
    }

    public static Receptionist findById(String userId) throws SQLException {
        String sql = "SELECT * FROM receptionists WHERE user_id = ?";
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

    public static Receptionist findByCredentials(String username, String password) throws SQLException {
        String sql = "SELECT * FROM receptionists WHERE (LOWER(name) = LOWER(?) OR LOWER(email) = LOWER(?)) AND password = ?";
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

    public static List<Receptionist> findAll() throws SQLException {
        List<Receptionist> list = new ArrayList<>();
        String sql = "SELECT * FROM receptionists";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public static boolean update(Receptionist receptionist) throws SQLException {
        String sql = """
            UPDATE receptionists
            SET name = ?, email = ?, password = ?, phone_number = ?, desk_no = ?
            WHERE user_id = ?
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, receptionist.getName());
            ps.setString(2, receptionist.getEmail());
            ps.setString(3, receptionist.getPassword());
            ps.setString(4, receptionist.getPhoneNumber());
            ps.setInt(5, receptionist.getDeskNo());
            ps.setString(6, receptionist.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean delete(String userId) throws SQLException {
        String sql = "DELETE FROM receptionists WHERE user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private static Receptionist mapRow(ResultSet rs) throws SQLException {
        return new Receptionist(
            rs.getString("user_id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("password"),
            rs.getString("phone_number"),
            rs.getInt("desk_no")
        );
    }
}
