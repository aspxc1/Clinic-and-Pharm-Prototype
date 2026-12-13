package controllers;

import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class PharmacistController {

    private void loadScreen(String path, Event e) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(path));
            Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
            if (stage != null) {
                stage.setScene(new Scene(root));
                stage.show();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    public void toDispensemed(ActionEvent e) {
        loadScreen("/screens/DispenseMedication.fxml", e);
    }

    @FXML
    public void toDashboard(ActionEvent e) {
        loadScreen("/screens/PharmacistDashboard.fxml", e);
    }

    @FXML
    public void toMedsupply(ActionEvent e) {
        loadScreen("/screens/MedicineSupply.fxml", e);
    }
}
