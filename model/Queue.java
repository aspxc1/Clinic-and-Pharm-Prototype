package model;

import java.util.Vector;

public class Queue {

    private static Vector<Patient> patients = new Vector<>();

    public Queue() {
    }

    public void display() {
    }

    public void enqueue(Patient patient) {
    }

    public Patient dequeue() {
        return null;
    }

    public void changeOrder(Patient patient, int position) {
    }

    public static Vector<Patient> getPatients() {
        return patients;
    }

    public static void setPatients(Vector<Patient> patients) {
        Queue.patients = patients;
    }
}
