package model.dao;

import model.Patient;
import model.db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class QueueDAO {

    public static Vector<Patient> findAllOrdered() throws SQLException {
        Vector<Patient> patients = new Vector<>();
        String sql = """
            SELECT p.*
            FROM queue q
            JOIN patients p ON q.patient_id = p.user_id
            ORDER BY q.position ASC
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                patients.add(PatientDAO.mapRow(rs));
            }
        }
        return patients;
    }

    public static boolean enqueue(String patientId) throws SQLException {
        String sql = """
            INSERT INTO queue (position, patient_id)
            VALUES (COALESCE((SELECT MAX(position) FROM queue), 0) + 1, ?)
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patientId);
            return ps.executeUpdate() > 0;
        }
    }

    public static Patient dequeue() throws SQLException {
        Vector<Patient> current = findAllOrdered();
        if (current.isEmpty()) {
            return null;
        }
        Patient first = current.remove(0);
        replaceQueue(current);
        return first;
    }

    public static void replaceQueue(Vector<Patient> patients) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement clearPs = conn.prepareStatement("DELETE FROM queue");
             PreparedStatement insertPs = conn.prepareStatement("INSERT INTO queue (position, patient_id) VALUES (?, ?)")) {
            clearPs.executeUpdate();
            for (int i = 0; i < patients.size(); i++) {
                insertPs.setInt(1, i + 1);
                insertPs.setString(2, patients.get(i).getUserId());
                insertPs.executeUpdate();
            }
        }
    }

    public static void clear() throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM queue")) {
            ps.executeUpdate();
        }
    }
}
