package model;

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
