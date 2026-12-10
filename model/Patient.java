package model;

import model.dao.PatientDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

public class Patient extends User {

    private String medicalRecords;
    private LocalDate dateOfBirth;
    private String prescriptionId;
    private int age;

    public Patient() {
    }

    public Patient(String userId, String name, String email, String password, String phoneNumber,
                   String medicalRecords, LocalDate dateOfBirth, String prescriptionId, int age) {
        super(userId, name, email, password, phoneNumber);
        this.medicalRecords = medicalRecords;
        this.dateOfBirth = dateOfBirth;
        this.prescriptionId = prescriptionId;
        this.age = age;
    }

    @Override
    public boolean login(String username, String password) {
        try {
            Patient found = PatientDAO.findByCredentials(username, password);
            if (found != null) {
                this.userId = found.userId;
                this.name = found.name;
                this.email = found.email;
                this.password = found.password;
                this.phoneNumber = found.phoneNumber;
                this.medicalRecords = found.medicalRecords;
                this.dateOfBirth = found.dateOfBirth;
                this.prescriptionId = found.prescriptionId;
                this.age = found.age;
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean signUp() {
        return false;
    }

    public void setMedicineAlarm(LocalTime time) {
    }

    public Doctor[] showAvailableDoctors() {
        return new Doctor[0];
    }

    public Appointment[] showPastVisits() {
        return new Appointment[0];
    }

    public void openFAQMenu() {
    }

    public String getPatientInfo() {
        return null;
    }

    public String viewMedicalRecords() {
        return null;
    }

    public String getMedicalRecords() {
        return medicalRecords;
    }

    public void setMedicalRecords(String medicalRecords) {
        this.medicalRecords = medicalRecords;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(String prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }
}
