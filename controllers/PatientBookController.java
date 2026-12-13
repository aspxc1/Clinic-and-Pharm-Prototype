package controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.util.StringConverter;
import model.Appointment;
import model.Doctor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

public class PatientBookController extends PatientBaseController {

    private static final String ALL = "All specializations";

    @FXML private ComboBox<String> specializationBox;
    @FXML private ComboBox<Doctor> doctorBox;
    @FXML private ListView<LocalDateTime> slotList;
    @FXML private Label summaryLabel;
    @FXML private Label messageLabel;
    @FXML private Button confirmButton;

    private List<Doctor> doctors = new ArrayList<>();

    @FXML
    public void initialize() {
        if (!requireLogin()) {
            return;
        }
        doctorBox.setConverter(new StringConverter<Doctor>() {
            @Override
            public String toString(Doctor d) {
                return d == null ? "" : displayName(d.getName()) + "  -  " + d.getSpecialization();
            }

            @Override
            public Doctor fromString(String s) {
                return null;
            }
        });
        slotList.setCellFactory(lv -> new ListCell<LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : Appointment.formatTime(item));
            }
        });
        slotList.setPlaceholder(placeholder("Choose a doctor to see free time slots."));

        specializationBox.valueProperty().addListener((o, old, now) -> fillDoctors(null));
        doctorBox.valueProperty().addListener((o, old, now) -> fillSlots());
        slotList.getSelectionModel().selectedItemProperty().addListener((o, old, now) -> updateSummary());

        loadDoctors(null);
    }

    private void loadDoctors(Doctor keep) {
        doctors = Arrays.asList(patient().showAvailableDoctors());
        TreeSet<String> specs = new TreeSet<>();
        for (Doctor d : doctors) {
            if (d.getSpecialization() != null && !d.getSpecialization().isBlank()) {
                specs.add(d.getSpecialization());
            }
        }
        String currentSpec = specializationBox.getValue();
        List<String> items = new ArrayList<>();
        items.add(ALL);
        items.addAll(specs);
        specializationBox.setItems(FXCollections.observableArrayList(items));
        specializationBox.setValue(currentSpec != null && items.contains(currentSpec) ? currentSpec : ALL);
        fillDoctors(keep);
    }

    private void fillDoctors(Doctor keep) {
        String spec = specializationBox.getValue();
        List<Doctor> shown = new ArrayList<>();
        for (Doctor d : doctors) {
            if (spec == null || ALL.equals(spec) || spec.equalsIgnoreCase(d.getSpecialization())) {
                shown.add(d);
            }
        }
        doctorBox.setItems(FXCollections.observableArrayList(shown));
        Doctor select = null;
        if (keep != null) {
            for (Doctor d : shown) {
                if (d.getUserId().equals(keep.getUserId())) {
                    select = d;
                }
            }
        }
        doctorBox.setValue(select);
        fillSlots();
        if (shown.isEmpty() && messageLabel.getText().isEmpty()) {
            showMessage(messageLabel, "No doctors have free slots right now. Please check back later.", false);
        }
    }

    private void fillSlots() {
        Doctor d = doctorBox.getValue();
        slotList.setItems(FXCollections.observableArrayList(d == null
                ? new ArrayList<LocalDateTime>() : Appointment.getAvailableSlots(d)));
        updateSummary();
    }

    private void updateSummary() {
        Doctor d = doctorBox.getValue();
        LocalDateTime slot = slotList.getSelectionModel().getSelectedItem();
        confirmButton.setDisable(d == null || slot == null);
        if (d == null || slot == null) {
            summaryLabel.setText("Select a doctor and a time slot.");
            return;
        }
        summaryLabel.setText(displayName(d.getName()) + "\n" + Appointment.formatTime(slot)
                + "\nConsultation fee: " + String.format(Locale.ENGLISH, "%.2f", Appointment.DEFAULT_FEE)
                + " (paid at reception)");
    }

    @FXML
    public void onConfirm() {
        Doctor d = doctorBox.getValue();
        LocalDateTime slot = slotList.getSelectionModel().getSelectedItem();
        Appointment booked = patient().bookAppointment(d, slot);
        if (booked != null) {
            showMessage(messageLabel, "Request sent for " + Appointment.formatTime(slot)
                    + ". It is PENDING until " + displayName(d.getName()) + " accepts.", true);
        } else {
            showMessage(messageLabel, patient().getLastError(), false);
        }
        loadDoctors(d);
    }
}
