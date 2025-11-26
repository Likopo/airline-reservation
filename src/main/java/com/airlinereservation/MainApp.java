package com.airlinereservation;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // ✅ Correct path: Include the full package path relative to src/main/resources
        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("/com/airlinereservation/view/main-view.fxml"));

        // 🛡️ Safety Check: Verify the FXML file was found
        if (fxmlLoader.getLocation() == null) {
            throw new RuntimeException("FXML file not found: /com/airlinereservation/view/main-view.fxml");
        }

        Scene scene = new Scene(fxmlLoader.load(), 900, 600);
        stage.setTitle("Airline Reservation System");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}