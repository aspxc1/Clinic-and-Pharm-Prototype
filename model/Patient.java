package model;

import model.dao.AppointmentDAO;
import model.dao.DoctorDAO;
import model.dao.PatientDAO;
import model.dao.PrescriptionDAO;
import model.dao.QueueDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Vector;

public class Patient extends User {

    public static final int MIN_PASSWORD_LENGTH = 6;

    private String medicalRecords;
    private LocalDate dateOfBirth;
    private String prescriptionId;
    private int age;
    private String lastError;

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
                copyFrom(found);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public String validateForSignUp(String confirmPassword) {
        String cleanName = name == null ? "" : name.trim();
        String cleanEmail = email == null ? "" : email.trim();
        if (cleanName.isEmpty()) {
            return "Please enter your full name.";
        }
        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
            return "Please enter a valid email address.";
        }
        if (dateOfBirth == null || !dateOfBirth.isBefore(LocalDate.now())) {
            return "Please select a valid date of birth.";
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.";
        }
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }
        try {
            if (PatientDAO.emailTaken(cleanEmail, null)) {
                return "An account with that email already exists.";
            }
            if (PatientDAO.nameTaken(cleanName, null)) {
                return "An account with that name already exists.";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Could not verify account details.";
        }
        return null;
    }

    public boolean signUp() {
        this.lastError = null;
        try {
            if (this.userId == null || this.userId.isBlank()) {
                this.userId = PatientDAO.nextId();
            }
            if (this.name != null) {
                this.name = this.name.trim();
            }
            if (this.email != null) {
                this.email = this.email.trim();
            }
            if (this.phoneNumber != null) {
                this.phoneNumber = this.phoneNumber.trim();
            }
            if (this.dateOfBirth != null) {
                this.age = Period.between(this.dateOfBirth, LocalDate.now()).getYears();
            }
            return PatientDAO.insert(this);
        } catch (SQLException e) {
            e.printStackTrace();
            this.lastError = "Could not create account.";
            return false;
        }
    }

    public boolean refresh() {
        if (this.userId == null || this.userId.isBlank()) {
            return false;
        }
        try {
            Patient fresh = PatientDAO.findById(this.userId);
            if (fresh != null) {
                copyFrom(fresh);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void copyFrom(Patient other) {
        this.userId = other.userId;
        this.name = other.name;
        this.email = other.email;
        this.password = other.password;
        this.phoneNumber = other.phoneNumber;
        this.medicalRecords = other.medicalRecords;
        this.dateOfBirth = other.dateOfBirth;
        this.prescriptionId = other.prescriptionId;
        this.age = other.age;
    }

    public void setMedicineAlarm(LocalTime time) {
    }

    public Doctor[] showAvailableDoctors() {
        List<Doctor> available = new ArrayList<>();
        try {
            for (Doctor d : DoctorDAO.findAll()) {
                if (!Appointment.getAvailableSlots(d).isEmpty()) {
                    available.add(d);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return available.toArray(new Doctor[0]);
    }

    public Appointment[] showPastVisits() {
        LocalDateTime now = LocalDateTime.now();
        List<Appointment> past = new ArrayList<>();
        for (Appointment a : getAppointments()) {
            boolean isPast = a.getDateTime() != null && !a.getDateTime().isAfter(now);
            boolean inactive = !Appointment.isActiveStatus(a.getStatus());
            if (isPast || inactive) {
                past.add(a);
            }
        }
        past.sort(Comparator.comparing(Appointment::getDateTime, Comparator.nullsLast(Comparator.reverseOrder())));
        return past.toArray(new Appointment[0]);
    }

    public List<Appointment> getAppointments() {
        if (this.userId == null || this.userId.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return AppointmentDAO.findByPatientId(this.userId);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Appointment> getUpcomingAppointments() {
        LocalDateTime now = LocalDateTime.now();
        List<Appointment> upcoming = new ArrayList<>();
        for (Appointment a : getAppointments()) {
            if (Appointment.isActiveStatus(a.getStatus())
                    && a.getDateTime() != null && a.getDateTime().isAfter(now)) {
                upcoming.add(a);
            }
        }
        upcoming.sort(Comparator.comparing(Appointment::getDateTime));
        return upcoming;
    }

    public Appointment bookAppointment(Doctor doctor, LocalDateTime slot) {
        this.lastError = null;
        if (doctor == null || slot == null) {
            this.lastError = "Select a doctor and time slot.";
            return null;
        }
        Appointment appt = new Appointment(null, this.userId, doctor.getUserId(), slot, "PENDING", Appointment.DEFAULT_FEE);
        if (appt.book()) {
            return appt;
        }
        this.lastError = appt.getLastError() != null ? appt.getLastError() : "Could not book appointment.";
        return null;
    }

    public boolean cancelAppointment(Appointment appointment) {
        this.lastError = null;
        if (appointment == null || !this.userId.equals(appointment.getPatientId())) {
            this.lastError = "Invalid appointment.";
            return false;
        }
        if (appointment.cancel()) {
            return true;
        }
        this.lastError = appointment.getLastError() != null ? appointment.getLastError() : "Could not cancel appointment.";
        return false;
    }

    public int getQueuePosition() {
        if (this.userId == null || this.userId.isBlank()) {
            return 0;
        }
        try {
            Vector<Patient> queued = QueueDAO.findAllOrdered();
            for (int i = 0; i < queued.size(); i++) {
                if (this.userId.equals(queued.get(i).getUserId())) {
                    return i + 1;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public Prescription getActivePrescription() {
        if (this.prescriptionId == null || this.prescriptionId.isBlank()) {
            return null;
        }
        try {
            return PrescriptionDAO.findById(this.prescriptionId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void openFAQMenu() {
    }

    public String getPatientInfo() {
        return name + " (" + userId + ")";
    }

    public String viewMedicalRecords() {
        return medicalRecords;
    }

    public String getLastError() {
        return lastError;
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
