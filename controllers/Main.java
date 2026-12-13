package controllers;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import model.db.Database;

import java.io.IOException;
import java.sql.SQLException;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws IOException {
        try {
            Database.initialize();
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Could not open the clinic database:\n" + e.getMessage()).showAndWait();
            return;
        }
        Parent root = FXMLLoader.load(getClass().getResource("/screens/PatientLogin.fxml"));
        stage.setTitle("CliniPharm Manager");
        stage.setScene(new Scene(root, 1024, 650));
        stage.setResizable(false);
        stage.show();
    }
}
