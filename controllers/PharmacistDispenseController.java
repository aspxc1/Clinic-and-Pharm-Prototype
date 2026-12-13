package controllers;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.util.StringConverter;
import model.Medicine;
import model.Patient;
import model.Pharmacist;
import model.Prescription;
import model.Transaction;
import model.dao.MedicineDAO;
import model.dao.PatientDAO;
import model.dao.PrescriptionDAO;
import model.dao.TransactionDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class PharmacistDispenseController {

    @FXML private AnchorPane root;
    @FXML private Label userLabel;
    @FXML private TableView<Prescription> rxTable;
    @FXML private TableColumn<Prescription, String> rxIdCol;
    @FXML private TableColumn<Prescription, String> patientCol;
    @FXML private TableColumn<Prescription, String> diagnosisCol;
    @FXML private TableColumn<Prescription, String> medsCol;
    @FXML private TableColumn<Prescription, String> statusCol;
    @FXML private ComboBox<Medicine> medicineBox;
    @FXML private TextField quantityField;
    @FXML private Button addToCartButton;
    @FXML private Label cartSummaryLabel;
    @FXML private Button approveButton;
    @FXML private Button rejectButton;
    @FXML private Label messageLabel;

    private final Map<String, Patient> patientByRxId = new HashMap<>();
    private final List<String> dispensedItems = new ArrayList<>();
    private double cartTotal = 0.0;

    @FXML
    public void initialize() {
        Pharmacist ph = Session.getPharmacist();
        if (ph == null) {
            Platform.runLater(() -> PharmacistController.loadScreen("/screens/Login.fxml", root));
            return;
        }
        String lic = ph.getLicenceNo() != null && !ph.getLicenceNo().isBlank()
                ? " (" + ph.getLicenceNo() + ")" : "";
        userLabel.setText("Signed in as " + PatientBaseController.displayName(ph.getName()) + lic);
        messageLabel.setText("");

        rxIdCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrescriptionId()));
        patientCol.setCellValueFactory(c -> {
            Patient p = patientByRxId.get(c.getValue().getPrescriptionId());
            return new SimpleStringProperty(p != null ? PatientBaseController.displayName(p.getName()) + " (" + p.getUserId() + ")" : "-");
        });
        diagnosisCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDiagnosis() == null ? "" : c.getValue().getDiagnosis()));
        medsCol.setCellValueFactory(c -> {
            String[] ids = c.getValue().getMedIdList();
            return new SimpleStringProperty(ids == null ? "" : String.join(", ", ids));
        });
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        statusCol.setCellFactory(PatientBaseController.statusCellFactory());

        PatientBaseController.columnRatios(rxTable, 0.14, 0.22, 0.24, 0.22, 0.14);
        rxTable.setPlaceholder(PatientBaseController.placeholder("No prescriptions found."));

        medicineBox.setConverter(new StringConverter<Medicine>() {
            @Override
            public String toString(Medicine m) {
                if (m == null) {
                    return "";
                }
                return m.getName() + " (" + m.getMedicineId() + ") - Stock: " + m.getQuantity()
                        + " | $" + String.format(Locale.ENGLISH, "%.2f", m.getPrice());
            }

            @Override
            public Medicine fromString(String s) {
                return null;
            }
        });

        rxTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> onPrescriptionSelected(newVal));

        loadPrescriptions();
        updateCartSummary();
    }

    private void loadPrescriptions() {
        patientByRxId.clear();
        try {
            for (Patient p : PatientDAO.findAll()) {
                if (p.getPrescriptionId() != null && !p.getPrescriptionId().isBlank()) {
                    patientByRxId.put(p.getPrescriptionId(), p);
                }
            }
            List<Prescription> all = PrescriptionDAO.findAll();
            rxTable.setItems(FXCollections.observableArrayList(all));
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Could not load prescriptions.", false);
        }
        onPrescriptionSelected(rxTable.getSelectionModel().getSelectedItem());
    }

    private void onPrescriptionSelected(Prescription rx) {
        dispensedItems.clear();
        cartTotal = 0.0;
        updateCartSummary();

        boolean pending = rx != null && "PENDING".equalsIgnoreCase(rx.getStatus());
        addToCartButton.setDisable(!pending);
        approveButton.setDisable(!pending);
        rejectButton.setDisable(!pending);

        List<Medicine> meds = new ArrayList<>();
        if (rx != null && rx.getMedIdList() != null) {
            try {
                for (String medId : rx.getMedIdList()) {
                    Medicine m = MedicineDAO.findById(medId.trim());
                    if (m != null) {
                        meds.add(m);
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        medicineBox.setItems(FXCollections.observableArrayList(meds));
        medicineBox.setValue(meds.isEmpty() ? null : meds.get(0));
    }

    @FXML
    public void onAddToCart() {
        Medicine med = medicineBox.getValue();
        if (med == null) {
            showMessage("Select a medicine to dispense.", false);
            return;
        }
        String rawQty = quantityField.getText() == null ? "" : quantityField.getText().trim();
        int qty;
        try {
            qty = Integer.parseInt(rawQty);
        } catch (NumberFormatException ex) {
            showMessage("Enter a valid positive quantity.", false);
            return;
        }

        if (!med.validateAmount(qty)) {
            showMessage("Insufficient stock or expired medicine for " + med.getName()
                    + " (requested " + qty + "). You can reject the prescription.", false);
            return;
        }

        if (med.addToCart(qty)) {
            cartTotal += med.getPrice() * qty;
            dispensedItems.add(qty + "x " + med.getName());
            updateCartSummary();
            showMessage("Dispensed " + qty + "x " + med.getName() + " (remaining stock: " + med.getQuantity() + ").", true);
            refreshMedicineBoxSelection(med.getMedicineId());
        } else {
            showMessage("Could not dispense " + med.getName() + ".", false);
        }
    }

    private void refreshMedicineBoxSelection(String medId) {
        Prescription rx = rxTable.getSelectionModel().getSelectedItem();
        if (rx == null || rx.getMedIdList() == null) {
            return;
        }
        List<Medicine> refreshed = new ArrayList<>();
        Medicine reselect = null;
        try {
            for (String id : rx.getMedIdList()) {
                Medicine m = MedicineDAO.findById(id.trim());
                if (m != null) {
                    refreshed.add(m);
                    if (m.getMedicineId().equals(medId)) {
                        reselect = m;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        medicineBox.setItems(FXCollections.observableArrayList(refreshed));
        medicineBox.setValue(reselect);
    }

    @FXML
    public void onApprove() {
        Prescription rx = rxTable.getSelectionModel().getSelectedItem();
        Pharmacist ph = Session.getPharmacist();
        if (rx == null || ph == null) {
            return;
        }
        if (rx.accept()) {
            Patient patient = patientByRxId.get(rx.getPrescriptionId());
            if (patient != null) {
                String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                Transaction tx = new Transaction(
                        txnId,
                        rx.getPrescriptionId(),
                        cartTotal,
                        patient.getUserId(),
                        ph.getUserId(),
                        LocalDate.now()
                );
                try {
                    TransactionDAO.insert(tx);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            showMessage("Prescription " + rx.getPrescriptionId() + " marked DISPENSED"
                    + (cartTotal > 0 ? " (Total: $" + String.format(Locale.ENGLISH, "%.2f", cartTotal) + ")." : "."), true);
            loadPrescriptions();
        } else {
            showMessage("Could not dispense prescription.", false);
        }
    }

    @FXML
    public void onReject() {
        Prescription rx = rxTable.getSelectionModel().getSelectedItem();
        if (rx == null) {
            return;
        }
        if (rx.reject()) {
            showMessage("Prescription " + rx.getPrescriptionId() + " rejected. Doctor notified for alternatives.", true);
            loadPrescriptions();
        } else {
            showMessage("Could not reject prescription.", false);
        }
    }

    private void updateCartSummary() {
        if (dispensedItems.isEmpty()) {
            cartSummaryLabel.setText("Cart: empty ($0.00)");
        } else {
            cartSummaryLabel.setText("Cart: " + String.join(", ", dispensedItems)
                    + "  |  Total: $" + String.format(Locale.ENGLISH, "%.2f", cartTotal));
        }
    }

    @FXML
    public void toDashboard(ActionEvent e) {
        PharmacistController.loadScreen("/screens/PharmacistDashboard.fxml", (Node) e.getSource());
    }

    @FXML
    public void toMedsupply(ActionEvent e) {
        PharmacistController.loadScreen("/screens/MedicineSupply.fxml", (Node) e.getSource());
    }

    @FXML
    public void logout(ActionEvent e) {
        Session.logout();
        PharmacistController.loadScreen("/screens/Login.fxml", (Node) e.getSource());
    }

    private void showMessage(String text, boolean ok) {
        PatientBaseController.showMessage(messageLabel, text, ok);
    }
}
