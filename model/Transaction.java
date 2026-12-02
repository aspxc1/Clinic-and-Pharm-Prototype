package model;

import java.time.LocalDate;

public class Transaction {

    private String transactionId;
    private String prescriptionId;
    private double totalPrice;
    private String patientId;
    private String pharmacistId;
    private LocalDate date;

    public Transaction() {
    }

    public Transaction(String transactionId, String prescriptionId, double totalPrice,
                       String patientId, String pharmacistId, LocalDate date) {
        this.transactionId = transactionId;
        this.prescriptionId = prescriptionId;
        this.totalPrice = totalPrice;
        this.patientId = patientId;
        this.pharmacistId = pharmacistId;
        this.date = date;
    }

    public boolean createTransaction() {
        return false;
    }

    public LocalDate viewDate() {
        return null;
    }

    public Patient viewPatient() {
        return null;
    }

    public Pharmacist viewPharmacist() {
        return null;
    }

    public Prescription viewPrescription() {
        return null;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(String prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getPharmacistId() {
        return pharmacistId;
    }

    public void setPharmacistId(String pharmacistId) {
        this.pharmacistId = pharmacistId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
