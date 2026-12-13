package controllers;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import model.Medicine;
import model.Pharmacist;
import model.dao.MedicineDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class PharmacistSupplyController {

    @FXML private AnchorPane root;
    @FXML private Label userLabel;
    @FXML private TextField searchField;
    @FXML private TableView<Medicine> supplyTable;
    @FXML private TableColumn<Medicine, String> idCol;
    @FXML private TableColumn<Medicine, String> nameCol;
    @FXML private TableColumn<Medicine, String> qtyCol;
    @FXML private TableColumn<Medicine, String> priceCol;
    @FXML private TableColumn<Medicine, String> expCol;
    @FXML private TableColumn<Medicine, String> availCol;
    @FXML private Label messageLabel;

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

        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMedicineId()));
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        qtyCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantity())));
        priceCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.ENGLISH, "%.2f", c.getValue().getPrice())));
        expCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getExpirationDate() == null ? "" : c.getValue().getExpirationDate().toString()));
        availCol.setCellValueFactory(c -> {
            Medicine m = c.getValue();
            if (m.getExpirationDate() != null && m.getExpirationDate().isBefore(LocalDate.now())) {
                return new SimpleStringProperty("Expired");
            }
            return new SimpleStringProperty(m.checkAvailability() ? "Available" : "Out of stock");
        });

        PatientBaseController.columnRatios(supplyTable, 0.13, 0.30, 0.10, 0.11, 0.17, 0.15);
        supplyTable.setPlaceholder(PatientBaseController.placeholder("No medicines found."));

        onShowAll();
    }

    @FXML
    public void onCheckSupply() {
        Pharmacist ph = Session.getPharmacist();
        if (ph == null) {
            return;
        }
        String query = searchField.getText() == null ? "" : searchField.getText().trim();
        if (query.isEmpty()) {
            onShowAll();
            return;
        }
        try {
            Medicine found = MedicineDAO.findById(query);
            if (found == null) {
                found = MedicineDAO.findByName(query);
            }
            if (found == null) {
                supplyTable.setItems(FXCollections.observableArrayList());
                showMessage("Medicine \"" + query + "\" not found in inventory.", false);
                return;
            }
            int stock = ph.checkMedicineSupply(found);
            boolean available = found.checkAvailability();
            supplyTable.setItems(FXCollections.observableArrayList(Collections.singletonList(found)));
            if (available) {
                showMessage(found.getName() + " — Available (" + stock + " in stock).", true);
            } else {
                showMessage(found.getName() + " — Out of stock or expired (stock: " + stock + ").", false);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Database error while checking supply.", false);
        }
    }

    @FXML
    public void onShowAll() {
        try {
            List<Medicine> all = MedicineDAO.findAll();
            supplyTable.setItems(FXCollections.observableArrayList(all));
            showMessage("Showing all " + all.size() + " medicines in inventory.", true);
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Could not load medicine inventory.", false);
        }
    }

    @FXML
    public void onExpiryWarnings() {
        Pharmacist ph = Session.getPharmacist();
        if (ph == null) {
            return;
        }
        Medicine[] expiring = ph.checkExpiryWarnings();
        supplyTable.setItems(FXCollections.observableArrayList(Arrays.asList(expiring)));
        if (expiring.length == 0) {
            showMessage("No medicines expiring within the next 30 days.", true);
        } else {
            showMessage(expiring.length + " medicine(s) expiring within 30 days!", false);
        }
    }

    @FXML
    public void toDashboard(ActionEvent e) {
        PharmacistController.loadScreen("/screens/PharmacistDashboard.fxml", (Node) e.getSource());
    }

    @FXML
    public void toDispensemed(ActionEvent e) {
        PharmacistController.loadScreen("/screens/DispenseMedication.fxml", (Node) e.getSource());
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
