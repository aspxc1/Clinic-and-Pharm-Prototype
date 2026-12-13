package model;

import model.dao.AppointmentDAO;
import model.dao.DoctorDAO;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class Appointment {

    public static final double DEFAULT_FEE = 50.0;
    public static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("EEE, MMM d yyyy 'at' HH:mm", Locale.ENGLISH);

    private String appointmentId;
    private String patientId;
    private String doctorId;
    private LocalDateTime dateTime;
    private String status;
    private double fee;
    private String lastError;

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
        this.lastError = null;
        if (this.patientId == null || this.doctorId == null || this.dateTime == null) {
            this.lastError = "Missing patient, doctor, or time slot.";
            return false;
        }
        try {
            Doctor doctor = DoctorDAO.findById(this.doctorId);
            if (doctor == null) {
                this.lastError = "Selected doctor was not found.";
                return false;
            }

            List<String> slots = parseSlots(doctor.getTimeTable());
            String requestedSlot = this.dateTime.toString();
            if (!slots.remove(requestedSlot)) {
                this.lastError = "That time slot is no longer available.";
                return false;
            }

            if (this.appointmentId == null || this.appointmentId.isEmpty()) {
                this.appointmentId = "APT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            }
            if (this.status == null || this.status.isEmpty()) {
                this.status = "PENDING";
            }

            if (AppointmentDAO.insert(this)) {
                doctor.setTimeTable(String.join(",", slots));
                DoctorDAO.update(doctor);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            this.lastError = "Database error while booking appointment.";
        }
        return false;
    }

    public boolean cancel() {
        this.lastError = null;
        if (this.appointmentId == null || this.appointmentId.isEmpty()) {
            this.lastError = "Missing appointment ID.";
            return false;
        }
        try {
            Appointment existing = AppointmentDAO.findById(this.appointmentId);
            if (existing == null || "CANCELLED".equalsIgnoreCase(existing.getStatus())) {
                this.lastError = "Appointment is already cancelled or not found.";
                return false;
            }

            if (AppointmentDAO.updateStatus(this.appointmentId, "CANCELLED")) {
                this.status = "CANCELLED";
                restoreSlotToDoctor(existing);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            this.lastError = "Database error while cancelling appointment.";
        }
        return false;
    }

    private static void restoreSlotToDoctor(Appointment appointment) throws SQLException {
        Doctor doctor = DoctorDAO.findById(appointment.getDoctorId());
        if (doctor != null && appointment.getDateTime() != null) {
            List<String> slots = parseSlots(doctor.getTimeTable());
            String freedSlot = appointment.getDateTime().toString();
            if (!slots.contains(freedSlot)) {
                slots.add(freedSlot);
                Collections.sort(slots);
                doctor.setTimeTable(String.join(",", slots));
                DoctorDAO.update(doctor);
            }
        }
    }

    private static List<String> parseSlots(String timeTable) {
        List<String> slots = new ArrayList<>();
        if (timeTable == null || timeTable.isBlank()) {
            return slots;
        }
        for (String s : timeTable.split(",")) {
            String trimmed = s.trim();
            if (!trimmed.isEmpty()) {
                slots.add(trimmed);
            }
        }
        return slots;
    }

    public static List<LocalDateTime> getAvailableSlots(Doctor doctor) {
        List<LocalDateTime> result = new ArrayList<>();
        if (doctor == null) {
            return result;
        }
        LocalDateTime now = LocalDateTime.now();
        for (String raw : parseSlots(doctor.getTimeTable())) {
            try {
                LocalDateTime dt = LocalDateTime.parse(raw);
                if (dt.isAfter(now)) {
                    result.add(dt);
                }
            } catch (DateTimeParseException ignored) {
            }
        }
        Collections.sort(result);
        return result;
    }

    public static String formatTime(LocalDateTime time) {
        return time == null ? "" : DISPLAY_FORMAT.format(time);
    }

    public static boolean isActiveStatus(String status) {
        return "PENDING".equalsIgnoreCase(status) || "ACCEPTED".equalsIgnoreCase(status);
    }

    public String getLastError() {
        return lastError;
    }

    public boolean reschedule(LocalDateTime newTime) {
        return false;
    }

    public LocalDateTime getAppointmentTime() {
        return dateTime;
    }

    public String getInfo() {
        return appointmentId + " | " + formatTime(dateTime) + " | " + status;
    }

    public boolean accept() {
        if (this.appointmentId == null || this.appointmentId.isEmpty()) {
            return false;
        }
        try {
            Appointment existing = AppointmentDAO.findById(this.appointmentId);
            if (existing == null || "CANCELLED".equalsIgnoreCase(existing.getStatus())
                    || "REJECTED".equalsIgnoreCase(existing.getStatus())) {
                return false;
            }
            if (AppointmentDAO.updateStatus(this.appointmentId, "ACCEPTED")) {
                this.status = "ACCEPTED";
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean reject() {
        if (this.appointmentId == null || this.appointmentId.isEmpty()) {
            return false;
        }
        try {
            Appointment existing = AppointmentDAO.findById(this.appointmentId);
            if (existing == null || "CANCELLED".equalsIgnoreCase(existing.getStatus())
                    || "REJECTED".equalsIgnoreCase(existing.getStatus())) {
                return false;
            }
            if (AppointmentDAO.updateStatus(this.appointmentId, "REJECTED")) {
                this.status = "REJECTED";
                restoreSlotToDoctor(existing);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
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
