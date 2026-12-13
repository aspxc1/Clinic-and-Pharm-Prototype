package controllers;

import model.Doctor;
import model.Patient;
import model.Pharmacist;
import model.Receptionist;
import model.User;

public final class Session {

    private static User currentUser;

    private Session() {
    }

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static Patient getPatient() {
        return currentUser instanceof Patient ? (Patient) currentUser : null;
    }

    public static Doctor getDoctor() {
        return currentUser instanceof Doctor ? (Doctor) currentUser : null;
    }

    public static Receptionist getReceptionist() {
        return currentUser instanceof Receptionist ? (Receptionist) currentUser : null;
    }

    public static Pharmacist getPharmacist() {
        return currentUser instanceof Pharmacist ? (Pharmacist) currentUser : null;
    }
}
