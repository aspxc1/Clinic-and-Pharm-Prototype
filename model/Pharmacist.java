package model;

import model.dao.MedicineDAO;
import model.dao.PharmacistDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class Pharmacist extends User {

    private String licenceNo;

    public Pharmacist() {
    }

    public Pharmacist(String userId, String name, String email, String password, String phoneNumber, String licenceNo) {
        super(userId, name, email, password, phoneNumber);
        this.licenceNo = licenceNo;
    }

    public int checkMedicineSupply(Medicine medicine) {
        if (medicine == null) {
            return 0;
        }
        try {
            Medicine found = null;
            if (medicine.getMedicineId() != null && !medicine.getMedicineId().isBlank()) {
                found = MedicineDAO.findById(medicine.getMedicineId().trim());
            }
            if (found == null && medicine.getName() != null && !medicine.getName().isBlank()) {
                found = MedicineDAO.findByName(medicine.getName().trim());
            }
            return found != null ? found.getQuantity() : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public Medicine[] checkExpiryWarnings() {
        try {
            List<Medicine> expiring = MedicineDAO.findExpiringBefore(LocalDate.now().plusDays(30));
            return expiring.toArray(new Medicine[0]);
        } catch (SQLException e) {
            e.printStackTrace();
            return new Medicine[0];
        }
    }

    @Override
    public boolean login(String username, String password) {
        try {
            Pharmacist found = PharmacistDAO.findByCredentials(username, password);
            if (found != null) {
                this.userId = found.userId;
                this.name = found.name;
                this.email = found.email;
                this.password = found.password;
                this.phoneNumber = found.phoneNumber;
                this.licenceNo = found.licenceNo;
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public String getLicenceNo() {
        return licenceNo;
    }

    public void setLicenceNo(String licenceNo) {
        this.licenceNo = licenceNo;
    }
}
