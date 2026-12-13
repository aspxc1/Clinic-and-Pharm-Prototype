package controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import model.Appointment;
import model.Doctor;
import model.Prescription;

import java.util.List;
import java.util.Map;

public class PatientDashboardController extends PatientBaseController {

    @FXML private Label welcomeLabel;
    @FXML private Label nextApptLabel;
    @FXML private Label nextApptDetail;
    @FXML private Label queueLabel;
    @FXML private Label queueDetail;
    @FXML private Label rxLabel;
    @FXML private Label rxDetail;
    @FXML private TableView<Appointment> upcomingTable;
    @FXML private TableColumn<Appointment, String> whenCol;
    @FXML private TableColumn<Appointment, String> doctorCol;
    @FXML private TableColumn<Appointment, String> specCol;
    @FXML private TableColumn<Appointment, String> statusCol;

    @FXML
    public void initialize() {
        if (!requireLogin()) {
            return;
        }
        welcomeLabel.setText("Welcome back, " + displayName(patient().getName()) + ".");
        Map<String, Doctor> doctors = doctorsById();

        List<Appointment> upcoming = patient().getUpcomingAppointments();
        whenCol.setCellValueFactory(c -> new SimpleStringProperty(Appointment.formatTime(c.getValue().getDateTime())));
        doctorCol.setCellValueFactory(c -> new SimpleStringProperty(doctorName(doctors, c.getValue())));
        specCol.setCellValueFactory(c -> new SimpleStringProperty(specialization(doctors, c.getValue())));
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        statusCol.setCellFactory(statusCellFactory());
        columnRatios(upcomingTable, 0.30, 0.24, 0.26, 0.15);
        upcomingTable.setPlaceholder(placeholder("No upcoming appointments - book one from the sidebar."));
        upcomingTable.setItems(FXCollections.observableArrayList(upcoming));

        if (upcoming.isEmpty()) {
            nextApptLabel.setText("None booked");
            nextApptDetail.setText("Book a visit with one of our doctors.");
        } else {
            Appointment next = upcoming.get(0);
            nextApptLabel.setText(Appointment.formatTime(next.getDateTime()));
            nextApptDetail.setText(doctorName(doctors, next) + "  -  "
                    + ("PENDING".equalsIgnoreCase(next.getStatus()) ? "waiting for the doctor" : "confirmed"));
        }

        int pos = patient().getQueuePosition();
        if (pos == 0) {
            queueLabel.setText("Not checked in");
            queueDetail.setText("The receptionist checks you in when you arrive.");
        } else {
            queueLabel.setText("You are #" + pos);
            queueDetail.setText(pos == 1 ? "You are next!" : (pos - 1) + " patient(s) ahead of you.");
        }

        Prescription rx = patient().getActivePrescription();
        if (rx == null) {
            rxLabel.setText("None");
            rxDetail.setText("No prescription from your doctor yet.");
        } else {
            String status = rx.getStatus() == null ? "" : rx.getStatus().toUpperCase();
            switch (status) {
                case "DISPENSED":
                    rxLabel.setText("Dispensed");
                    rxDetail.setText(rx.getDiagnosis());
                    break;
                case "REJECTED":
                    rxLabel.setText("Rejected");
                    rxDetail.setText("Please contact your doctor.");
                    break;
                default:
                    rxLabel.setText("Ready at pharmacy");
                    rxDetail.setText("ID " + rx.getPrescriptionId() + "  -  " + rx.getDiagnosis());
            }
        }
    }

    static String doctorName(Map<String, Doctor> doctors, Appointment a) {
        Doctor d = doctors.get(a.getDoctorId());
        return d == null ? a.getDoctorId() : displayName(d.getName());
    }

    static String specialization(Map<String, Doctor> doctors, Appointment a) {
        Doctor d = doctors.get(a.getDoctorId());
        return d == null || d.getSpecialization() == null ? "" : d.getSpecialization();
    }
}
