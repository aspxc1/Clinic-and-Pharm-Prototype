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
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.util.StringConverter;
import model.Patient;
import model.Queue;
import model.Receptionist;
import model.dao.PatientDAO;
import model.dao.QueueDAO;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Vector;

public class ReceptionistController {

    @FXML private AnchorPane root;
    @FXML private Label userLabel;
    @FXML private Label queueCountLabel;
    @FXML private Label nextPatientLabel;
    @FXML private ComboBox<Patient> patientBox;
    @FXML private Button enqueueButton;
    @FXML private TableView<Patient> queueTable;
    @FXML private TableColumn<Patient, String> indexCol;
    @FXML private TableColumn<Patient, String> idCol;
    @FXML private TableColumn<Patient, String> nameCol;
    @FXML private TableColumn<Patient, String> phoneCol;
    @FXML private TableColumn<Patient, String> ageCol;
    @FXML private Button dequeueButton;
    @FXML private TextField positionField;
    @FXML private Button moveButton;
    @FXML private Label messageLabel;

    private final Queue queue = new Queue();

    @FXML
    public void initialize() {
        Receptionist rec = Session.getReceptionist();
        if (rec == null) {
            Platform.runLater(() -> navigateToLogin(root));
            return;
        }
        userLabel.setText("Signed in as " + PatientBaseController.displayName(rec.getName())
                + " (Desk #" + rec.getDeskNo() + ")");
        messageLabel.setText("");

        patientBox.setConverter(new StringConverter<Patient>() {
            @Override
            public String toString(Patient p) {
                return p == null ? "" : PatientBaseController.displayName(p.getName()) + " (" + p.getUserId() + ")";
            }

            @Override
            public Patient fromString(String s) {
                return null;
            }
        });

        indexCol.setCellValueFactory(c -> {
            int idx = queueTable.getItems().indexOf(c.getValue());
            return new SimpleStringProperty(idx >= 0 ? String.valueOf(idx) : "");
        });
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUserId()));
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(PatientBaseController.displayName(c.getValue().getName())));
        phoneCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPhoneNumber() == null ? "" : c.getValue().getPhoneNumber()));
        ageCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getAge())));

        PatientBaseController.columnRatios(queueTable, 0.10, 0.18, 0.34, 0.24, 0.10);
        queueTable.setPlaceholder(PatientBaseController.placeholder("The waiting queue is empty."));

        queueTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> updateActionButtons());

        loadPatients();
        refreshQueue();
    }

    private void loadPatients() {
        try {
            List<Patient> all = PatientDAO.findAll();
            patientBox.setItems(FXCollections.observableArrayList(all));
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Could not load patients from database.", false);
        }
    }

    private void refreshQueue() {
        try {
            Vector<Patient> ordered = QueueDAO.findAllOrdered();
            Queue.setPatients(ordered);
            queueTable.setItems(FXCollections.observableArrayList(ordered));
            queueCountLabel.setText(ordered.size() + (ordered.size() == 1 ? " patient waiting" : " patients waiting"));
            if (ordered.isEmpty()) {
                nextPatientLabel.setText("Queue is empty");
            } else {
                Patient first = ordered.get(0);
                nextPatientLabel.setText(PatientBaseController.displayName(first.getName()) + " (" + first.getUserId() + ")");
            }
            updateActionButtons();
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Could not load queue from database.", false);
        }
    }

    private void updateActionButtons() {
        boolean hasItems = !queueTable.getItems().isEmpty();
        boolean hasSelection = queueTable.getSelectionModel().getSelectedItem() != null;
        dequeueButton.setDisable(!hasItems);
        moveButton.setDisable(!hasSelection || queueTable.getItems().size() < 2);
    }

    @FXML
    public void onEnqueue() {
        Patient selected = patientBox.getValue();
        if (selected == null) {
            showMessage("Please choose a patient to add to the queue.", false);
            return;
        }
        if (queue.enqueue(selected)) {
            showMessage(PatientBaseController.displayName(selected.getName()) + " added to the back of the queue.", true);
            patientBox.setValue(null);
            refreshQueue();
        } else {
            showMessage("Could not enqueue " + PatientBaseController.displayName(selected.getName())
                    + " (already in queue or invalid patient).", false);
        }
    }

    @FXML
    public void onDequeue() {
        Patient called = queue.dequeue();
        if (called != null) {
            showMessage("Called next patient: " + PatientBaseController.displayName(called.getName())
                    + " (" + called.getUserId() + ").", true);
            refreshQueue();
        } else {
            showMessage("Queue is already empty.", false);
        }
    }

    @FXML
    public void onChangeOrder() {
        Patient selected = queueTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Select a patient in the queue first.", false);
            return;
        }
        String raw = positionField.getText() == null ? "" : positionField.getText().trim();
        int newPos;
        try {
            newPos = Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            showMessage("Enter a valid index number (0 to " + (queueTable.getItems().size() - 1) + ").", false);
            return;
        }
        if (queue.changeOrder(selected, newPos)) {
            showMessage("Moved " + PatientBaseController.displayName(selected.getName()) + " to index " + newPos + ".", true);
            positionField.clear();
            refreshQueue();
        } else {
            showMessage("Invalid index. Enter a number between 0 and " + (queueTable.getItems().size() - 1) + ".", false);
        }
    }

    @FXML
    public void onRefresh() {
        loadPatients();
        refreshQueue();
        showMessage("Queue refreshed.", true);
    }

    @FXML
    public void logout(ActionEvent e) {
        Session.logout();
        navigateToLogin((Node) e.getSource());
    }

    private void navigateToLogin(Node node) {
        try {
            Parent next = FXMLLoader.load(getClass().getResource("/screens/Login.fxml"));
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
