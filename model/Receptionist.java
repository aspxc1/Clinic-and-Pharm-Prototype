package model;

public class Receptionist extends User {

    private int deskNo;

    public Receptionist() {
    }

    public Receptionist(String userId, String name, String email, String password, String phoneNumber, int deskNo) {
        super(userId, name, email, password, phoneNumber);
        this.deskNo = deskNo;
    }

    public boolean signUp() {
        return false;
    }

    public Patient searchForPatient(String name) {
        return null;
    }

    public boolean addNewPatient(Patient patient) {
        return false;
    }

    public void printDailyReport() {
    }

    public void checkInPatient(Patient patient) {
    }

    public boolean recordPatientPayment(double amount) {
        return false;
    }

    @Override
    public boolean login(String username, String password) {
        return false;
    }

    public int getDeskNo() {
        return deskNo;
    }

    public void setDeskNo(int deskNo) {
        this.deskNo = deskNo;
    }
}
