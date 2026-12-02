package model;

public class Queue {

    private Patient[] patients;

    public Queue() {
        this.patients = new Patient[0];
    }

    public Queue(Patient[] patients) {
        this.patients = patients;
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

    public Patient[] getPatients() {
        return patients;
    }

    public void setPatients(Patient[] patients) {
        this.patients = patients;
    }
}
