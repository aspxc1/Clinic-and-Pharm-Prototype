package model;

import model.dao.PrescriptionDAO;

import java.sql.SQLException;
import java.time.LocalTime;

public class Prescription {

    private String prescriptionId;
    private String diagnosis;
    private String[] medIdList;
    private String status;

    public Prescription() {
    }

    public Prescription(String prescriptionId, String diagnosis, String[] medIdList, String status) {
        this.prescriptionId = prescriptionId;
        this.diagnosis = diagnosis;
        this.medIdList = medIdList;
        this.status = status;
    }

    public void addMedicine(Medicine medicine) {
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
        if (this.prescriptionId != null && !this.prescriptionId.isEmpty()) {
            try {
                PrescriptionDAO.update(this);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public boolean accept() {
        if (this.prescriptionId == null || this.prescriptionId.isEmpty()) {
            return false;
        }
        try {
            if (PrescriptionDAO.updateStatus(this.prescriptionId, "DISPENSED")) {
                this.status = "DISPENSED";
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean reject() {
        if (this.prescriptionId == null || this.prescriptionId.isEmpty()) {
            return false;
        }
        try {
            if (PrescriptionDAO.updateStatus(this.prescriptionId, "REJECTED")) {
                this.status = "REJECTED";
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public String getDetails() {
        return null;
    }

    public void setReminder(LocalTime time) {
    }

    public String getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(String prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String[] getMedIdList() {
        return medIdList;
    }

    public void setMedIdList(String[] medIdList) {
        this.medIdList = medIdList;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
