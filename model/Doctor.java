package model;

import model.dao.DoctorDAO;
import model.dao.PatientDAO;
import model.dao.PrescriptionDAO;

import java.sql.SQLException;
import java.util.UUID;

public class Doctor extends User {

    private String specialization;
    private String timeTable;

    public Doctor() {
    }

    public Doctor(String userId, String name, String email, String password, String phoneNumber,
                  String specialization, String timeTable) {
        super(userId, name, email, password, phoneNumber);
        this.specialization = specialization;
        this.timeTable = timeTable;
    }

    public String getDoctorInfo() {
        return null;
    }

    public Patient searchPatient(String name, String id) {
        try {
            if (id != null && !id.isBlank()) {
                Patient byId = PatientDAO.findById(id.trim());
                if (byId != null) {
                    return byId;
                }
            }
            if (name != null && !name.isBlank()) {
                return PatientDAO.findByName(name.trim());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean login(String username, String password) {
        try {
            Doctor found = DoctorDAO.findByCredentials(username, password);
            if (found != null) {
                this.userId = found.userId;
                this.name = found.name;
                this.email = found.email;
                this.password = found.password;
                this.phoneNumber = found.phoneNumber;
                this.specialization = found.specialization;
                this.timeTable = found.timeTable;
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean addDiagnosis(String patientId, String diagnosis) {
        if (patientId == null || patientId.isBlank() || diagnosis == null || diagnosis.isBlank()) {
            return false;
        }
        try {
            Patient patient = PatientDAO.findById(patientId.trim());
            if (patient == null) {
                return false;
            }
            String existing = patient.getMedicalRecords();
            String updated = (existing == null || existing.isBlank())
                ? diagnosis.trim()
                : existing + "\n" + diagnosis.trim();
            return PatientDAO.updateMedicalRecords(patient.getUserId(), updated);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void setPrescription(String[] medIdList, String patientId) {
        setPrescription(medIdList, patientId, "");
    }

    public boolean setPrescription(String[] medIdList, String patientId, String diagnosis) {
        if (patientId == null || patientId.isBlank() || medIdList == null || medIdList.length == 0) {
            return false;
        }
        try {
            Patient patient = PatientDAO.findById(patientId.trim());
            if (patient == null) {
                return false;
            }
            String prescriptionId = "PRE-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            Prescription prescription = new Prescription(
                prescriptionId,
                diagnosis != null ? diagnosis : "",
                medIdList,
                "PENDING"
            );
            if (PrescriptionDAO.insert(prescription)) {
                return PatientDAO.updatePrescriptionId(patient.getUserId(), prescriptionId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getTimeTable() {
        return timeTable;
    }

    public void setTimeTable(String timeTable) {
        this.timeTable = timeTable;
    }
}
