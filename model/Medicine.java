package model;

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
        return false;
    }

    public boolean validateAmount(int amount) {
        return false;
    }

    public LocalDate viewExpirationDate() {
        return null;
    }

    public boolean addToCart(int quantity) {
        return false;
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
