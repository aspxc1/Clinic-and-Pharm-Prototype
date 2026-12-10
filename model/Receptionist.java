package model;

import model.dao.ReceptionistDAO;

import java.sql.SQLException;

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
        try {
            Receptionist found = ReceptionistDAO.findByCredentials(username, password);
            if (found != null) {
                this.userId = found.userId;
                this.name = found.name;
                this.email = found.email;
                this.password = found.password;
                this.phoneNumber = found.phoneNumber;
                this.deskNo = found.deskNo;
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int getDeskNo() {
        return deskNo;
    }

    public void setDeskNo(int deskNo) {
        this.deskNo = deskNo;
    }
}
