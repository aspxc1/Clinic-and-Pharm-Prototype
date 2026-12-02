package model.dao;

import model.Appointment;
import model.db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    public static boolean insert(Appointment appointment) throws SQLException {
        String sql = """
            INSERT INTO appointments (appointment_id, patient_id, doctor_id, date_time, status, fee)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, appointment.getAppointmentId());
            ps.setString(2, appointment.getPatientId());
            ps.setString(3, appointment.getDoctorId());
            ps.setString(4, appointment.getDateTime() != null ? appointment.getDateTime().toString() : null);
            ps.setString(5, appointment.getStatus());
            ps.setDouble(6, appointment.getFee());
            return ps.executeUpdate() > 0;
        }
    }

    public static Appointment findById(String appointmentId) throws SQLException {
        String sql = "SELECT * FROM appointments WHERE appointment_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public static List<Appointment> findByPatientId(String patientId) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT * FROM appointments WHERE patient_id = ? ORDER BY date_time";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public static List<Appointment> findByDoctorId(String doctorId) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT * FROM appointments WHERE doctor_id = ? ORDER BY date_time";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public static List<Appointment> findAll() throws SQLException {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT * FROM appointments ORDER BY date_time";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public static boolean updateStatus(String appointmentId, String status) throws SQLException {
        String sql = "UPDATE appointments SET status = ? WHERE appointment_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, appointmentId);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean reschedule(String appointmentId, LocalDateTime newDateTime) throws SQLException {
        String sql = "UPDATE appointments SET date_time = ? WHERE appointment_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newDateTime.toString());
            ps.setString(2, appointmentId);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean delete(String appointmentId) throws SQLException {
        String sql = "DELETE FROM appointments WHERE appointment_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, appointmentId);
            return ps.executeUpdate() > 0;
        }
    }

    private static Appointment mapRow(ResultSet rs) throws SQLException {
        String dtStr = rs.getString("date_time");
        LocalDateTime dt = (dtStr != null && !dtStr.isEmpty()) ? LocalDateTime.parse(dtStr) : null;
        return new Appointment(
            rs.getString("appointment_id"),
            rs.getString("patient_id"),
            rs.getString("doctor_id"),
            dt,
            rs.getString("status"),
            rs.getDouble("fee")
        );
    }
}
