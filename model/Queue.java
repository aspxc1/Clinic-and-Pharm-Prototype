package model;

import model.dao.PatientDAO;
import model.dao.QueueDAO;

import java.sql.SQLException;
import java.util.Vector;

public class Queue {

    private static Vector<Patient> patients = new Vector<>();

    public Queue() {
    }

    public void display() {
        try {
            patients = QueueDAO.findAllOrdered();
            for (int i = 0; i < patients.size(); i++) {
                System.out.println(i + ". " + patients.get(i).getName() + " (" + patients.get(i).getUserId() + ")");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean enqueue(Patient patient) {
        if (patient == null || patient.getUserId() == null || patient.getUserId().isEmpty()) {
            return false;
        }
        try {
            if (PatientDAO.findById(patient.getUserId()) == null) {
                return false;
            }
            Vector<Patient> current = QueueDAO.findAllOrdered();
            for (Patient p : current) {
                if (p.getUserId().equals(patient.getUserId())) {
                    return false;
                }
            }
            if (QueueDAO.enqueue(patient.getUserId())) {
                patients = QueueDAO.findAllOrdered();
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Patient dequeue() {
        try {
            Patient removed = QueueDAO.dequeue();
            patients = QueueDAO.findAllOrdered();
            return removed;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean changeOrder(Patient patient, int position) {
        if (patient == null || patient.getUserId() == null) {
            return false;
        }
        try {
            Vector<Patient> current = QueueDAO.findAllOrdered();
            if (position < 0 || position >= current.size()) {
                return false;
            }
            int existingIndex = -1;
            for (int i = 0; i < current.size(); i++) {
                if (current.get(i).getUserId().equals(patient.getUserId())) {
                    existingIndex = i;
                    break;
                }
            }
            if (existingIndex == -1) {
                return false;
            }
            Patient target = current.remove(existingIndex);
            current.add(position, target);
            QueueDAO.replaceQueue(current);
            patients = current;
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Vector<Patient> getPatients() {
        return patients;
    }

    public static void setPatients(Vector<Patient> patients) {
        Queue.patients = patients;
    }
}
