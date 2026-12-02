package model;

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

    public String viewTimeTable() {
        return null;
    }

    public String getDoctorInfo() {
        return null;
    }

    public Patient searchPatient(String name, String id) {
        return null;
    }

    @Override
    public boolean login(String username, String password) {
        return false;
    }

    public void setPrescription(String[] medIdList, String patientId) {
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
