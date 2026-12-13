package controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import model.Appointment;
import model.Doctor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PatientAppointmentsController extends PatientBaseController {

    @FXML private ToggleGroup filterGroup;
    @FXML private ToggleButton upcomingToggle;
    @FXML private ToggleButton pastToggle;
    @FXML private ToggleButton allToggle;
    @FXML private TableView<Appointment> table;
    @FXML private TableColumn<Appointment, String> whenCol;
    @FXML private TableColumn<Appointment, String> doctorCol;
    @FXML private TableColumn<Appointment, String> specCol;
    @FXML private TableColumn<Appointment, String> feeCol;
    @FXML private TableColumn<Appointment, String> statusCol;
    @FXML private Button cancelButton;
    @FXML private Label messageLabel;

    private Map<String, Doctor> doctors;

    @FXML
    public void initialize() {
        if (!requireLogin()) {
            return;
        }
        doctors = doctorsById();
        whenCol.setCellValueFactory(c -> new SimpleStringProperty(Appointment.formatTime(c.getValue().getDateTime())));
        doctorCol.setCellValueFactory(c -> new SimpleStringProperty(PatientDashboardController.doctorName(doctors, c.getValue())));
        specCol.setCellValueFactory(c -> new SimpleStringProperty(PatientDashboardController.specialization(doctors, c.getValue())));
        feeCol.setCellValueFactory(c -> new SimpleStringProperty(String.format(Locale.ENGLISH, "%.2f", c.getValue().getFee())));
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        statusCol.setCellFactory(statusCellFactory());
        columnRatios(table, 0.29, 0.19, 0.21, 0.09, 0.17);

        filterGroup.selectedToggleProperty().addListener((o, old, now) -> {
            if (now == null && old != null) {
                old.setSelected(true);
            }
        });
        table.getSelectionModel().selectedItemProperty().addListener((o, old, now) -> updateButtons());
        upcomingToggle.setSelected(true);
        onFilterChanged();
    }

    @FXML
    public void onFilterChanged() {
        List<Appointment> rows;
        String empty;
        if (pastToggle.isSelected()) {
            rows = new ArrayList<>(Arrays.asList(patient().showPastVisits()));
            empty = "No past visits yet.";
        } else if (allToggle.isSelected()) {
            rows = patient().getAppointments();
            rows.sort(Comparator.comparing(Appointment::getDateTime).reversed());
            empty = "You have no appointments yet.";
        } else {
            rows = patient().getUpcomingAppointments();
            empty = "No upcoming appointments - book one from the sidebar.";
        }
        table.setPlaceholder(placeholder(empty));
        table.setItems(FXCollections.observableArrayList(rows));
        updateButtons();
    }

    private void updateButtons() {
        Appointment a = table.getSelectionModel().getSelectedItem();
        boolean cancellable = a != null && Appointment.isActiveStatus(a.getStatus())
                && a.getDateTime() != null && a.getDateTime().isAfter(LocalDateTime.now());
        cancelButton.setDisable(!cancellable);
    }

    @FXML
    public void onCancel() {
        Appointment a = table.getSelectionModel().getSelectedItem();
        if (a == null) {
            return;
        }
        String who = PatientDashboardController.doctorName(doctors, a);
        if (!confirm("Cancel this appointment?", who + "\n" + Appointment.formatTime(a.getDateTime()))) {
            return;
        }
        if (patient().cancelAppointment(a)) {
            showMessage(messageLabel, "Appointment cancelled.", true);
        } else {
            showMessage(messageLabel, patient().getLastError(), false);
        }
        onFilterChanged();
    }
}
