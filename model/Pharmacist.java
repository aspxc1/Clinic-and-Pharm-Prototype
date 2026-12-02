package model;

public class Pharmacist extends User {

    private String licenceNo;

    public Pharmacist() {
    }

    public Pharmacist(String userId, String name, String email, String password, String phoneNumber, String licenceNo) {
        super(userId, name, email, password, phoneNumber);
        this.licenceNo = licenceNo;
    }

    public int checkMedicineSupply(Medicine medicine) {
        return 0;
    }

    public Medicine[] checkExpiryWarnings() {
        return new Medicine[0];
    }

    @Override
    public boolean login(String username, String password) {
        return false;
    }

    public String getLicenceNo() {
        return licenceNo;
    }

    public void setLicenceNo(String licenceNo) {
        this.licenceNo = licenceNo;
    }
}
