package model.dao;

import model.Patient;
import model.db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    public static boolean insert(Patient patient) throws SQLException {
        String sql = """
            INSERT INTO patients (user_id, name, email, password, phone_number, medical_records, date_of_birth, age, prescription_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patient.getUserId());
            ps.setString(2, patient.getName());
            ps.setString(3, patient.getEmail());
            ps.setString(4, patient.getPassword());
            ps.setString(5, patient.getPhoneNumber());
            ps.setString(6, patient.getMedicalRecords());
            ps.setString(7, patient.getDateOfBirth() != null ? patient.getDateOfBirth().toString() : null);
            ps.setInt(8, patient.getAge());
            ps.setString(9, patient.getPrescriptionId());
            return ps.executeUpdate() > 0;
        }
    }

    public static Patient findById(String userId) throws SQLException {
        String sql = "SELECT * FROM patients WHERE user_id = ?";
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

    public static Patient findByName(String name) throws SQLException {
        String sql = "SELECT * FROM patients WHERE LOWER(name) LIKE LOWER(?) LIMIT 1";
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

    public static Patient findByCredentials(String username, String password) throws SQLException {
        String sql = "SELECT * FROM patients WHERE (LOWER(name) = LOWER(?) OR LOWER(email) = LOWER(?)) AND password = ?";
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

    public static List<Patient> findAll() throws SQLException {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public static boolean update(Patient patient) throws SQLException {
        String sql = """
            UPDATE patients
            SET name = ?, email = ?, password = ?, phone_number = ?, medical_records = ?, date_of_birth = ?, age = ?, prescription_id = ?
            WHERE user_id = ?
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patient.getName());
            ps.setString(2, patient.getEmail());
            ps.setString(3, patient.getPassword());
            ps.setString(4, patient.getPhoneNumber());
            ps.setString(5, patient.getMedicalRecords());
            ps.setString(6, patient.getDateOfBirth() != null ? patient.getDateOfBirth().toString() : null);
            ps.setInt(7, patient.getAge());
            ps.setString(8, patient.getPrescriptionId());
            ps.setString(9, patient.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean updatePrescriptionId(String patientId, String prescriptionId) throws SQLException {
        String sql = "UPDATE patients SET prescription_id = ? WHERE user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prescriptionId);
            ps.setString(2, patientId);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean updateMedicalRecords(String patientId, String medicalRecords) throws SQLException {
        String sql = "UPDATE patients SET medical_records = ? WHERE user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, medicalRecords);
            ps.setString(2, patientId);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean delete(String userId) throws SQLException {
        String sql = "DELETE FROM patients WHERE user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean emailTaken(String email, String exceptUserId) throws SQLException {
        return exists("SELECT 1 FROM patients WHERE LOWER(email) = LOWER(?) AND user_id <> ?", email, exceptUserId);
    }

    public static boolean nameTaken(String name, String exceptUserId) throws SQLException {
        return exists("SELECT 1 FROM patients WHERE LOWER(name) = LOWER(?) AND user_id <> ?", name, exceptUserId);
    }

    private static boolean exists(String sql, String value, String exceptUserId) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            ps.setString(2, exceptUserId == null ? "" : exceptUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static String nextId() throws SQLException {
        int max = 0;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT user_id FROM patients");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString(1);
                if (id != null && id.startsWith("PAT-")) {
                    try {
                        max = Math.max(max, Integer.parseInt(id.substring(4)));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return String.format("PAT-%03d", max + 1);
    }

    public static Patient mapRow(ResultSet rs) throws SQLException {
        String dobStr = rs.getString("date_of_birth");
        LocalDate dob = (dobStr != null && !dobStr.isEmpty()) ? LocalDate.parse(dobStr) : null;
        return new Patient(
            rs.getString("user_id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("password"),
            rs.getString("phone_number"),
            rs.getString("medical_records"),
            dob,
            rs.getString("prescription_id"),
            rs.getInt("age")
        );
    }
}
