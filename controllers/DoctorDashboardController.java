package controllers;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.AnchorPane;
import model.Appointment;
import model.Doctor;
import model.Patient;
import model.dao.AppointmentDAO;
import model.dao.PatientDAO;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DoctorDashboardController {

    @FXML private AnchorPane root;
    @FXML private Label userLabel;
    @FXML private Label pendingCountLabel;
    @FXML private Label acceptedCountLabel;
    @FXML private ToggleGroup filterGroup;
    @FXML private ToggleButton pendingToggle;
    @FXML private ToggleButton allToggle;
    @FXML private TableView<Appointment> appointmentTable;
    @FXML private TableColumn<Appointment, String> whenCol;
    @FXML private TableColumn<Appointment, String> patientCol;
    @FXML private TableColumn<Appointment, String> patientIdCol;
    @FXML private TableColumn<Appointment, String> feeCol;
    @FXML private TableColumn<Appointment, String> statusCol;
    @FXML private Button acceptButton;
    @FXML private Button rejectButton;
    @FXML private Label messageLabel;

    private Map<String, Patient> patientsById = new HashMap<>();
    private List<Appointment> allAppointments = new ArrayList<>();

    @FXML
    public void initialize() {
        Doctor doc = Session.getDoctor();
        if (doc == null) {
            Platform.runLater(() -> navigate("/screens/Login.fxml", root));
            return;
        }
        String spec = doc.getSpecialization() != null && !doc.getSpecialization().isBlank()
                ? " (" + doc.getSpecialization() + ")" : "";
        userLabel.setText("Signed in as " + PatientBaseController.displayName(doc.getName()) + spec);
        messageLabel.setText("");

        whenCol.setCellValueFactory(c -> new SimpleStringProperty(Appointment.formatTime(c.getValue().getDateTime())));
        patientCol.setCellValueFactory(c -> {
            Patient p = patientsById.get(c.getValue().getPatientId());
            String name = p != null ? PatientBaseController.displayName(p.getName()) : c.getValue().getPatientId();
            return new SimpleStringProperty(name);
        });
        patientIdCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatientId()));
        feeCol.setCellValueFactory(c -> new SimpleStringProperty(String.format(Locale.ENGLISH, "%.2f", c.getValue().getFee())));
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        statusCol.setCellFactory(PatientBaseController.statusCellFactory());

        PatientBaseController.columnRatios(appointmentTable, 0.30, 0.24, 0.16, 0.10, 0.16);
        appointmentTable.setPlaceholder(PatientBaseController.placeholder("No appointments to show."));

        filterGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null && oldVal != null) {
                oldVal.setSelected(true);
            }
        });
        appointmentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> updateButtons());

        pendingToggle.setSelected(true);
        loadData();
    }

    private void loadData() {
        Doctor doc = Session.getDoctor();
        if (doc == null) {
            return;
        }
        patientsById.clear();
        try {
            for (Patient p : PatientDAO.findAll()) {
                patientsById.put(p.getUserId(), p);
            }
            allAppointments = AppointmentDAO.findByDoctorId(doc.getUserId());
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Could not load appointments from database.", false);
            return;
        }

        int pending = 0;
        int accepted = 0;
        for (Appointment a : allAppointments) {
            if ("PENDING".equalsIgnoreCase(a.getStatus())) {
                pending++;
            } else if ("ACCEPTED".equalsIgnoreCase(a.getStatus())) {
                accepted++;
            }
        }
        pendingCountLabel.setText(pending + (pending == 1 ? " request" : " requests"));
        acceptedCountLabel.setText(accepted + (accepted == 1 ? " appointment" : " appointments"));
        onFilterChanged();
    }

    @FXML
    public void onFilterChanged() {
        List<Appointment> shown = new ArrayList<>();
        if (pendingToggle.isSelected()) {
            for (Appointment a : allAppointments) {
                if ("PENDING".equalsIgnoreCase(a.getStatus())) {
                    shown.add(a);
                }
            }
        } else {
            shown.addAll(allAppointments);
        }
        appointmentTable.setItems(FXCollections.observableArrayList(shown));
        updateButtons();
    }

    private void updateButtons() {
        Appointment selected = appointmentTable.getSelectionModel().getSelectedItem();
        boolean actionable = selected != null && "PENDING".equalsIgnoreCase(selected.getStatus());
        acceptButton.setDisable(!actionable);
        rejectButton.setDisable(!actionable);
    }

    @FXML
    public void onAccept() {
        Appointment selected = appointmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        if (selected.accept()) {
            showMessage("Accepted appointment " + selected.getAppointmentId() + ".", true);
            loadData();
        } else {
            showMessage("Could not accept appointment.", false);
        }
    }

    @FXML
    public void onReject() {
        Appointment selected = appointmentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        if (selected.reject()) {
            showMessage("Rejected appointment " + selected.getAppointmentId() + " and freed the time slot.", true);
            loadData();
        } else {
            showMessage("Could not reject appointment.", false);
        }
    }

    @FXML
    public void onRefresh() {
        loadData();
        showMessage("Appointments refreshed.", true);
    }

    @FXML
    public void toClinical(ActionEvent e) {
        navigate("/screens/DoctorClinical.fxml", (Node) e.getSource());
    }

    @FXML
    public void logout(ActionEvent e) {
        Session.logout();
        navigate("/screens/Login.fxml", (Node) e.getSource());
    }

    private void navigate(String path, Node node) {
        try {
            Parent next = FXMLLoader.load(getClass().getResource(path));
            Scene scene = node.getScene();
            if (scene != null) {
                scene.setRoot(next);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void showMessage(String text, boolean ok) {
        PatientBaseController.showMessage(messageLabel, text, ok);
    }
}
