package model.dao;

import model.Doctor;
import model.db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {

    public static boolean insert(Doctor doctor) throws SQLException {
        String sql = """
            INSERT INTO doctors (user_id, name, email, password, phone_number, specialization, timetable)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctor.getUserId());
            ps.setString(2, doctor.getName());
            ps.setString(3, doctor.getEmail());
            ps.setString(4, doctor.getPassword());
            ps.setString(5, doctor.getPhoneNumber());
            ps.setString(6, doctor.getSpecialization());
            ps.setString(7, doctor.getTimeTable());
            return ps.executeUpdate() > 0;
        }
    }

    public static Doctor findById(String userId) throws SQLException {
        String sql = "SELECT * FROM doctors WHERE user_id = ?";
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

    public static Doctor findByCredentials(String username, String password) throws SQLException {
        String sql = "SELECT * FROM doctors WHERE (LOWER(name) = LOWER(?) OR LOWER(email) = LOWER(?)) AND password = ?";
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

    public static List<Doctor> findAll() throws SQLException {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM doctors";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public static boolean update(Doctor doctor) throws SQLException {
        String sql = """
            UPDATE doctors
            SET name = ?, email = ?, password = ?, phone_number = ?, specialization = ?, timetable = ?
            WHERE user_id = ?
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctor.getName());
            ps.setString(2, doctor.getEmail());
            ps.setString(3, doctor.getPassword());
            ps.setString(4, doctor.getPhoneNumber());
            ps.setString(5, doctor.getSpecialization());
            ps.setString(6, doctor.getTimeTable());
            ps.setString(7, doctor.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean delete(String userId) throws SQLException {
        String sql = "DELETE FROM doctors WHERE user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private static Doctor mapRow(ResultSet rs) throws SQLException {
        return new Doctor(
            rs.getString("user_id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("password"),
            rs.getString("phone_number"),
            rs.getString("specialization"),
            rs.getString("timetable")
        );
    }
}
