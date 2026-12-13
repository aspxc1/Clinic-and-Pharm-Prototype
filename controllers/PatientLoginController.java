package controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import model.Patient;

public class PatientLoginController extends PatientBaseController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        errorLabel.setText("");
    }

    @FXML
    public void onLogin(ActionEvent e) {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            showMessage(errorLabel, "Enter your name or email and your password.", false);
            return;
        }
        Patient patient = new Patient();
        if (patient.login(username, password)) {
            Session.login(patient);
            navigate("PatientDashboard.fxml", (Node) e.getSource());
        } else {
            passwordField.clear();
            showMessage(errorLabel, "Wrong name/email or password.", false);
        }
    }
}
