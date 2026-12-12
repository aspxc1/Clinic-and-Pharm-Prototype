package model.controllers;

import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.io.IOException;

public class GoatControllerpt2 {
    private Stage stage;
    private Scene scene;
    private Parent root;

    void loadScreen(String path, Event e) {
        try {
            root = FXMLLoader.load(getClass().getResource(path));
            stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
        } catch (IOException e1) {
            // TODO Auto-generated catch block
            System.out.println("SIKEEEEE DIGGER u entered a wrong path");
            e1.printStackTrace();
        }

        scene = new Scene(root);
        if (stage != null) {
            stage.setScene(scene);
            stage.show();
        }
    }
    public void toDispensemed(ActionEvent e) throws IOException {loadScreen("/model/screens/pharmacist1.fxml",e);}
    public void toDashboard(ActionEvent e) throws IOException {loadScreen("/model/screens/Dashboard.fxml",e);}
    public void toMedsupply(ActionEvent e) throws IOException {loadScreen("/model/screens/MedicineSupply.fxml",e);}
}

