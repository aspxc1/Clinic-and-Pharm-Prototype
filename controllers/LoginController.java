package controllers;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import model.Doctor;
import model.Patient;
import model.Pharmacist;
import model.Receptionist;

public class LoginController extends PatientBaseController {

    private static final String ROLE_PATIENT = "Patient";
    private static final String ROLE_RECEPTIONIST = "Receptionist";
    private static final String ROLE_DOCTOR = "Doctor";
    private static final String ROLE_PHARMACIST = "Pharmacist";

    @FXML private ComboBox<String> roleBox;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private HBox signUpRow;

    @FXML
    public void initialize() {
        errorLabel.setText("");
        roleBox.setItems(FXCollections.observableArrayList(
                ROLE_PATIENT, ROLE_RECEPTIONIST, ROLE_DOCTOR, ROLE_PHARMACIST));
        roleBox.setValue(ROLE_PATIENT);
        updateSignUpVisibility(ROLE_PATIENT);
        roleBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            updateSignUpVisibility(newVal);
            errorLabel.setText("");
        });
    }

    private void updateSignUpVisibility(String role) {
        boolean isPatient = ROLE_PATIENT.equals(role);
        if (signUpRow != null) {
            signUpRow.setVisible(isPatient);
            signUpRow.setManaged(isPatient);
        }
    }

    @FXML
    public void onLogin(ActionEvent e) {
        String role = roleBox.getValue();
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (role == null || role.isBlank()) {
            showMessage(errorLabel, "Please select a role.", false);
            return;
        }
        if (username.isEmpty() || password.isEmpty()) {
            showMessage(errorLabel, "Enter your name or email and your password.", false);
            return;
        }

        Node source = (Node) e.getSource();
        switch (role) {
            case ROLE_PATIENT: {
                Patient patient = new Patient();
                if (patient.login(username, password)) {
                    Session.login(patient);
                    navigate("PatientDashboard.fxml", source);
                    return;
                }
                break;
            }
            case ROLE_PHARMACIST: {
                Pharmacist pharmacist = new Pharmacist();
                if (pharmacist.login(username, password)) {
                    Session.login(pharmacist);
                    navigate("PharmacistDashboard.fxml", source);
                    return;
                }
                break;
            }
            case ROLE_DOCTOR: {
                Doctor doctor = new Doctor();
                if (doctor.login(username, password)) {
                    Session.login(doctor);
                    navigateOrNotify("DoctorDashboard.fxml", source,
                            "Logged in as " + displayName(doctor.getName()) + ". Doctor dashboard screen is not built yet.");
                    return;
                }
                break;
            }
            case ROLE_RECEPTIONIST: {
                Receptionist receptionist = new Receptionist();
                if (receptionist.login(username, password)) {
                    Session.login(receptionist);
                    navigateOrNotify("ReceptionistDashboard.fxml", source,
                            "Logged in as " + displayName(receptionist.getName()) + ". Receptionist dashboard screen is not built yet.");
                    return;
                }
                break;
            }
            default:
                break;
        }

        passwordField.clear();
        showMessage(errorLabel, "Wrong name/email or password for " + role + ".", false);
    }

    private void navigateOrNotify(String fxmlFile, Node source, String fallbackMessage) {
        if (LoginController.class.getResource(SCREENS + fxmlFile) != null) {
            navigate(fxmlFile, source);
        } else {
            showMessage(errorLabel, fallbackMessage, true);
        }
    }
}
