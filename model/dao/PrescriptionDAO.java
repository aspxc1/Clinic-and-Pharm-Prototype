package model.dao;

import model.Prescription;
import model.db.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PrescriptionDAO {

    public static boolean insert(Prescription prescription) throws SQLException {
        String sql = """
            INSERT INTO prescriptions (prescription_id, diagnosis, med_id_list, status)
            VALUES (?, ?, ?, ?)
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prescription.getPrescriptionId());
            ps.setString(2, prescription.getDiagnosis());
            ps.setString(3, joinMedIds(prescription.getMedIdList()));
            ps.setString(4, prescription.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    public static Prescription findById(String prescriptionId) throws SQLException {
        String sql = "SELECT * FROM prescriptions WHERE prescription_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prescriptionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public static List<Prescription> findAll() throws SQLException {
        List<Prescription> list = new ArrayList<>();
        String sql = "SELECT * FROM prescriptions";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public static boolean update(Prescription prescription) throws SQLException {
        String sql = """
            UPDATE prescriptions
            SET diagnosis = ?, med_id_list = ?, status = ?
            WHERE prescription_id = ?
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prescription.getDiagnosis());
            ps.setString(2, joinMedIds(prescription.getMedIdList()));
            ps.setString(3, prescription.getStatus());
            ps.setString(4, prescription.getPrescriptionId());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean updateStatus(String prescriptionId, String status) throws SQLException {
        String sql = "UPDATE prescriptions SET status = ? WHERE prescription_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, prescriptionId);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean delete(String prescriptionId) throws SQLException {
        String sql = "DELETE FROM prescriptions WHERE prescription_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prescriptionId);
            return ps.executeUpdate() > 0;
        }
    }

    private static Prescription mapRow(ResultSet rs) throws SQLException {
        String rawList = rs.getString("med_id_list");
        String[] medIds = (rawList != null && !rawList.isEmpty()) ? rawList.split(",") : new String[0];
        return new Prescription(
            rs.getString("prescription_id"),
            rs.getString("diagnosis"),
            medIds,
            rs.getString("status")
        );
    }

    private static String joinMedIds(String[] medIdList) {
        if (medIdList == null || medIdList.length == 0) {
            return "";
        }
        return String.join(",", medIdList);
    }
}
