package model;

import model.dao.MedicineDAO;

import java.sql.SQLException;
import java.time.LocalDate;

public class Medicine {

    private String medicineId;
    private String name;
    private int quantity;
    private LocalDate expirationDate;
    private double price;

    public Medicine() {
    }

    public Medicine(String medicineId, String name, int quantity, LocalDate expirationDate, double price) {
        this.medicineId = medicineId;
        this.name = name;
        this.quantity = quantity;
        this.expirationDate = expirationDate;
        this.price = price;
    }

    public boolean checkAvailability() {
        try {
            Medicine found = findInDatabase();
            return found != null && found.getQuantity() > 0 && !isExpired(found);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean validateAmount(int amount) {
        if (amount <= 0) {
            return false;
        }
        try {
            Medicine found = findInDatabase();
            return found != null && !isExpired(found) && found.getQuantity() >= amount;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean addToCart(int quantity) {
        if (quantity <= 0) {
            return false;
        }
        try {
            Medicine found = findInDatabase();
            if (found == null || isExpired(found) || found.getQuantity() < quantity) {
                return false;
            }
            int updatedQty = found.getQuantity() - quantity;
            if (MedicineDAO.updateQuantity(found.getMedicineId(), updatedQty)) {
                this.medicineId = found.getMedicineId();
                this.quantity = updatedQty;
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Medicine findInDatabase() throws SQLException {
        if (this.medicineId != null && !this.medicineId.isBlank()) {
            Medicine byId = MedicineDAO.findById(this.medicineId.trim());
            if (byId != null) {
                return byId;
            }
        }
        if (this.name != null && !this.name.isBlank()) {
            return MedicineDAO.findByName(this.name.trim());
        }
        return null;
    }

    private static boolean isExpired(Medicine med) {
        return med.getExpirationDate() != null && med.getExpirationDate().isBefore(LocalDate.now());
    }

    public String getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(String medicineId) {
        this.medicineId = medicineId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
