package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import model.Patient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class PatientSignUpController extends PatientBaseController {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private DatePicker dobPicker;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmField;
    @FXML private TextArea notesArea;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        errorLabel.setText("");
        dobPicker.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : ISO.format(date);
            }

            @Override
            public LocalDate fromString(String text) {
                try {
                    return text == null || text.isBlank() ? null : LocalDate.parse(text.trim(), ISO);
                } catch (DateTimeParseException ex) {
                    return null;
                }
            }
        });
        dobPicker.setDayCellFactory(picker -> new javafx.scene.control.DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || !date.isBefore(LocalDate.now()));
            }
        });
    }

    @FXML
    public void onCreate(ActionEvent e) {
        dobPicker.setValue(dobPicker.getConverter().fromString(dobPicker.getEditor().getText()));

        Patient p = new Patient();
        p.setName(nameField.getText());
        p.setEmail(emailField.getText());
        p.setPhoneNumber(phoneField.getText());
        p.setDateOfBirth(dobPicker.getValue());
        p.setPassword(passwordField.getText());
        p.setMedicalRecords(notesArea.getText() == null ? "" : notesArea.getText().trim());

        String problem = p.validateForSignUp(confirmField.getText());
        if (problem != null) {
            showMessage(errorLabel, problem, false);
            return;
        }
        if (!p.signUp()) {
            showMessage(errorLabel, "Could not create the account. Please try again.", false);
            return;
        }
        Session.login(p);
        navigate("PatientDashboard.fxml", (Node) e.getSource());
    }
}
