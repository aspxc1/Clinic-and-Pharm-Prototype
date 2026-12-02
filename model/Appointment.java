package model;

import java.time.LocalDateTime;

public class Appointment {

    private String appointmentId;
    private String patientId;
    private String doctorId;
    private LocalDateTime dateTime;
    private String status;
    private double fee;

    public Appointment() {
    }

    public Appointment(String appointmentId, String patientId, String doctorId,
                       LocalDateTime dateTime, String status, double fee) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.dateTime = dateTime;
        this.status = status;
        this.fee = fee;
    }

    public boolean book() {
        return false;
    }

    public boolean cancel() {
        return false;
    }

    public boolean reschedule(LocalDateTime newTime) {
        return false;
    }

    public LocalDateTime getAppointmentTime() {
        return null;
    }

    public String getInfo() {
        return null;
    }

    public boolean accept() {
        return false;
    }

    public boolean reject() {
        return false;
    }

    public boolean payAppointment(double amount) {
        return false;
    }

    public boolean scheduleFollowUp(LocalDateTime dateTime) {
        return false;
    }

    public String getReminder() {
        return null;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }
}
