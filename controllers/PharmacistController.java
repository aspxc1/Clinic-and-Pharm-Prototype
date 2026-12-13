package controllers;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import model.Patient;
import model.Pharmacist;
import model.Prescription;
import model.Transaction;
import model.dao.MedicineDAO;
import model.dao.PrescriptionDAO;
import model.dao.TransactionDAO;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class PharmacistController {

    @FXML private AnchorPane root;
    @FXML private Label userLabel;
    @FXML private Label pendingRxLabel;
    @FXML private Label expiryCountLabel;
    @FXML private Label inventoryCountLabel;
    @FXML private TableView<Transaction> transactionTable;
    @FXML private TableColumn<Transaction, String> txnIdCol;
    @FXML private TableColumn<Transaction, String> dateCol;
    @FXML private TableColumn<Transaction, String> patientCol;
    @FXML private TableColumn<Transaction, String> rxCol;
    @FXML private TableColumn<Transaction, String> totalCol;

    @FXML
    public void initialize() {
        Pharmacist ph = Session.getPharmacist();
        if (ph == null) {
            Platform.runLater(() -> loadScreen("/screens/Login.fxml", root));
            return;
        }
        String lic = ph.getLicenceNo() != null && !ph.getLicenceNo().isBlank()
                ? " (" + ph.getLicenceNo() + ")" : "";
        userLabel.setText("Signed in as " + PatientBaseController.displayName(ph.getName()) + lic);

        txnIdCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTransactionId()));
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDate() == null ? "" : c.getValue().getDate().toString()));
        patientCol.setCellValueFactory(c -> {
            Patient p = c.getValue().viewPatient();
            String name = p != null ? PatientBaseController.displayName(p.getName()) : c.getValue().getPatientId();
            return new SimpleStringProperty(name);
        });
        rxCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrescriptionId()));
        totalCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ENGLISH, "%.2f", c.getValue().getTotalPrice())));

        PatientBaseController.columnRatios(transactionTable, 0.20, 0.18, 0.26, 0.18, 0.14);
        transactionTable.setPlaceholder(PatientBaseController.placeholder("No dispensed transactions yet."));

        loadSummary(ph);
    }

    private void loadSummary(Pharmacist ph) {
        try {
            int pendingRx = 0;
            for (Prescription rx : PrescriptionDAO.findAll()) {
                if ("PENDING".equalsIgnoreCase(rx.getStatus())) {
                    pendingRx++;
                }
            }
            int expiryWarnings = ph.checkExpiryWarnings().length;
            int totalMeds = MedicineDAO.findAll().size();
            List<Transaction> txns = TransactionDAO.findAll();

            pendingRxLabel.setText(pendingRx + (pendingRx == 1 ? " pending" : " pending"));
            expiryCountLabel.setText(expiryWarnings + (expiryWarnings == 1 ? " expiring soon" : " expiring soon"));
            inventoryCountLabel.setText(totalMeds + " medicines");
            transactionTable.setItems(FXCollections.observableArrayList(txns));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static void loadScreen(String path, Node node) {
        try {
            Parent next = FXMLLoader.load(PharmacistController.class.getResource(path));
            Scene scene = node.getScene();
            if (scene != null) {
                scene.setRoot(next);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void go(String path, Event e) {
        loadScreen(path, (Node) e.getSource());
    }

    @FXML
    public void toDashboard(ActionEvent e) {
        go("/screens/PharmacistDashboard.fxml", e);
    }

    @FXML
    public void toDispensemed(ActionEvent e) {
        go("/screens/DispenseMedication.fxml", e);
    }

    @FXML
    public void toMedsupply(ActionEvent e) {
        go("/screens/MedicineSupply.fxml", e);
    }

    @FXML
    public void logout(ActionEvent e) {
        Session.logout();
        go("/screens/Login.fxml", e);
    }
}
