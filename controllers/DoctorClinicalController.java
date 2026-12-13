package controllers;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import model.Doctor;
import model.Medicine;
import model.Patient;
import model.dao.MedicineDAO;
import model.dao.PatientDAO;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class DoctorClinicalController {

    @FXML private AnchorPane root;
    @FXML private Label userLabel;
    @FXML private TextField searchField;
    @FXML private Label patientSummaryLabel;
    @FXML private TextArea recordsArea;
    @FXML private TextArea diagnosisField;
    @FXML private Button addDiagnosisButton;
    @FXML private TextField rxDiagnosisField;
    @FXML private ListView<Medicine> medicineList;
    @FXML private Button createRxButton;
    @FXML private Label messageLabel;

    private Patient selectedPatient;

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

        medicineList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        medicineList.setCellFactory(lv -> new ListCell<Medicine>() {
            @Override
            protected void updateItem(Medicine item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " (" + item.getMedicineId() + ") - Stock: " + item.getQuantity());
                }
            }
        });

        loadMedicines();
        updateSelectedPatient(null);
    }

    private void loadMedicines() {
        try {
            List<Medicine> meds = MedicineDAO.findAll();
            medicineList.setItems(FXCollections.observableArrayList(meds));
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Could not load medicine inventory.", false);
        }
    }

    @FXML
    public void onSearch() {
        Doctor doc = Session.getDoctor();
        if (doc == null) {
            return;
        }
        String query = searchField.getText() == null ? "" : searchField.getText().trim();
        if (query.isEmpty()) {
            showMessage("Enter a patient ID or name to search.", false);
            return;
        }
        Patient found = doc.searchPatient(query, query);
        if (found == null) {
            updateSelectedPatient(null);
            showMessage("No patient found matching \"" + query + "\".", false);
        } else {
            updateSelectedPatient(found);
            showMessage("Loaded patient " + PatientBaseController.displayName(found.getName()) + " (" + found.getUserId() + ").", true);
        }
    }

    private void updateSelectedPatient(Patient patient) {
        this.selectedPatient = patient;
        boolean hasPatient = patient != null;
        addDiagnosisButton.setDisable(!hasPatient);
        createRxButton.setDisable(!hasPatient);
        if (!hasPatient) {
            patientSummaryLabel.setText("No patient selected. Search by ID (e.g. PAT-001) or name (e.g. ali).");
            recordsArea.setText("");
        } else {
            String rxInfo = patient.getPrescriptionId() != null && !patient.getPrescriptionId().isBlank()
                    ? "  |  Active Rx: " + patient.getPrescriptionId() : "";
            patientSummaryLabel.setText(PatientBaseController.displayName(patient.getName())
                    + " (" + patient.getUserId() + ")  |  Age: " + patient.getAge() + rxInfo);
            recordsArea.setText(patient.getMedicalRecords() == null ? "" : patient.getMedicalRecords());
        }
    }

    @FXML
    public void onAddDiagnosis() {
        Doctor doc = Session.getDoctor();
        if (doc == null || selectedPatient == null) {
            return;
        }
        String diag = diagnosisField.getText() == null ? "" : diagnosisField.getText().trim();
        if (diag.isEmpty()) {
            showMessage("Enter a diagnosis before saving.", false);
            return;
        }
        if (doc.addDiagnosis(selectedPatient.getUserId(), diag)) {
            diagnosisField.clear();
            refreshSelectedPatient();
            showMessage("Diagnosis added to " + PatientBaseController.displayName(selectedPatient.getName()) + "'s medical history.", true);
        } else {
            showMessage("Could not save diagnosis.", false);
        }
    }

    @FXML
    public void onCreatePrescription() {
        Doctor doc = Session.getDoctor();
        if (doc == null || selectedPatient == null) {
            return;
        }
        List<Medicine> chosen = medicineList.getSelectionModel().getSelectedItems();
        if (chosen == null || chosen.isEmpty()) {
            showMessage("Select at least one medicine (Ctrl+Click for multiple).", false);
            return;
        }
        String[] medIds = new String[chosen.size()];
        for (int i = 0; i < chosen.size(); i++) {
            medIds[i] = chosen.get(i).getMedicineId();
        }
        String rxDiag = rxDiagnosisField.getText() == null ? "" : rxDiagnosisField.getText().trim();
        if (doc.setPrescription(medIds, selectedPatient.getUserId(), rxDiag)) {
            rxDiagnosisField.clear();
            medicineList.getSelectionModel().clearSelection();
            refreshSelectedPatient();
            showMessage("Prescription created (" + selectedPatient.getPrescriptionId() + ") and sent to pharmacy.", true);
        } else {
            showMessage("Could not create prescription.", false);
        }
    }

    private void refreshSelectedPatient() {
        if (selectedPatient == null) {
            return;
        }
        try {
            Patient fresh = PatientDAO.findById(selectedPatient.getUserId());
            if (fresh != null) {
                updateSelectedPatient(fresh);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void toAppointments(ActionEvent e) {
        navigate("/screens/DoctorDashboard.fxml", (Node) e.getSource());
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
