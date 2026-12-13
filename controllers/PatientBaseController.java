package controllers;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import javafx.util.Callback;
import model.Doctor;
import model.Patient;
import model.dao.DoctorDAO;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public abstract class PatientBaseController {

    protected static final String SCREENS = "/screens/";

    @FXML protected AnchorPane root;
    @FXML protected Label userLabel;

    protected Patient patient() {
        return Session.getPatient();
    }

    protected boolean requireLogin() {
        if (patient() == null) {
            Platform.runLater(() -> navigate("PatientLogin.fxml", root));
            return false;
        }
        patient().refresh();
        if (userLabel != null) {
            userLabel.setText("Signed in as " + displayName(patient().getName()));
        }
        return true;
    }

    protected void navigate(String fxmlFile, Node anyNodeOnScreen) {
        try {
            Parent next = FXMLLoader.load(PatientBaseController.class.getResource(SCREENS + fxmlFile));
            Scene scene = anyNodeOnScreen.getScene();
            if (scene != null) {
                scene.setRoot(next);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
            showError("Could not open the screen", "Missing or invalid screen file: " + fxmlFile);
        }
    }

    private void go(String fxmlFile, Event e) {
        navigate(fxmlFile, (Node) e.getSource());
    }

    @FXML public void toDashboard(ActionEvent e)    { go("PatientDashboard.fxml", e); }
    @FXML public void toBook(ActionEvent e)         { go("PatientBook.fxml", e); }
    @FXML public void toAppointments(ActionEvent e) { go("PatientAppointments.fxml", e); }
    @FXML public void toLogin(ActionEvent e)        { go("PatientLogin.fxml", e); }
    @FXML public void toSignUp(ActionEvent e)       { go("PatientSignUp.fxml", e); }

    @FXML
    public void logout(ActionEvent e) {
        Session.logout();
        go("PatientLogin.fxml", e);
    }

    protected void showError(String header, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        a.setHeaderText(header);
        style(a);
        a.showAndWait();
    }

    protected boolean confirm(String header, String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        a.setHeaderText(header);
        style(a);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    protected void style(Dialog<?> dialog) {
        dialog.getDialogPane().getStylesheets().addAll(
                PatientBaseController.class.getResource("/styles/style.css").toExternalForm(),
                PatientBaseController.class.getResource("/styles/patient.css").toExternalForm());
    }

    protected static void showMessage(Label label, String text, boolean ok) {
        label.getStyleClass().removeAll("msg-ok", "msg-error");
        label.getStyleClass().add(ok ? "msg-ok" : "msg-error");
        label.setText(text == null ? "" : text);
    }

    public static String displayName(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String name = raw.trim();
        String lower = name.toLowerCase();
        String prefix = "";
        if (lower.startsWith("dr.") || lower.startsWith("dr ")) {
            prefix = "Dr. ";
            name = name.substring(3).trim();
        }
        StringBuilder sb = new StringBuilder(prefix);
        for (String word : name.split("\\s+")) {
            if (!word.isEmpty()) {
                sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1)).append(' ');
            }
        }
        return sb.toString().trim();
    }

    protected static void columnRatios(TableView<?> table, double... ratios) {
        for (int i = 0; i < ratios.length && i < table.getColumns().size(); i++) {
            table.getColumns().get(i).prefWidthProperty().bind(table.widthProperty().multiply(ratios[i]));
        }
    }

    protected static Label placeholder(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("muted");
        return l;
    }

    protected static Map<String, Doctor> doctorsById() {
        Map<String, Doctor> map = new HashMap<>();
        try {
            for (Doctor d : DoctorDAO.findAll()) {
                map.put(d.getUserId(), d);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    protected static <S> Callback<javafx.scene.control.TableColumn<S, String>, TableCell<S, String>> statusCellFactory() {
        return col -> new TableCell<S, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(item);
                String color;
                switch (item.toUpperCase()) {
                    case "ACCEPTED":
                    case "DISPENSED":
                        color = "#0a7a3d";
                        break;
                    case "PENDING":
                        color = "#b45309";
                        break;
                    case "REJECTED":
                    case "CANCELLED":
                        color = "#b42318";
                        break;
                    default:
                        color = "#111827";
                }
                setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
            }
        };
    }
}
