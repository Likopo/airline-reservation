// FareCalculationController.java - UPDATED
package com.airlinereservation.controller;

import com.airlinereservation.database.FareDAO;
import com.airlinereservation.model.Fare;
import com.airlinereservation.util.FareCalculator;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.sql.SQLException;
import java.util.List;

public class FareCalculationController {

    @FXML private ComboBox<String> sourceBox;
    @FXML private ComboBox<String> destBox;
    @FXML private ComboBox<String> concessionTypeBox;
    @FXML private ComboBox<String> classBox;
    @FXML private Label fareResultLabel;
    @FXML private Button calculateButton;
    @FXML private ProgressIndicator progressIndicator;
    @FXML private VBox fareDetailsContainer;

    private FareDAO fareDAO = new FareDAO();

    @FXML
    public void initialize() {
        setupVisualEffects();
        populateComboBoxes();
        loadInitialData();
    }

    private void setupVisualEffects() {
        // DropShadow effect on calculate button
        DropShadow dropShadow = new DropShadow();
        dropShadow.setColor(Color.DARKGREEN);
        dropShadow.setRadius(8);
        dropShadow.setOffsetX(2);
        dropShadow.setOffsetY(2);
        calculateButton.setEffect(dropShadow);

        // FadeTransition on calculate button
        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1.5), calculateButton);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.5);
        fadeTransition.setCycleCount(FadeTransition.INDEFINITE);
        fadeTransition.setAutoReverse(true);
        fadeTransition.play();
    }

    private void populateComboBoxes() {
        sourceBox.setItems(FXCollections.observableArrayList(
                "Delhi", "Mumbai", "Goa", "Bangalore", "Chennai", "Kolkata"
        ));

        destBox.setItems(FXCollections.observableArrayList(
                "Goa", "Delhi", "Chennai", "Kolkata", "Mumbai", "Bangalore"
        ));

        concessionTypeBox.setItems(FXCollections.observableArrayList(
                "None", "Student", "Senior Citizen", "Cancer Patient"
        ));

        classBox.setItems(FXCollections.observableArrayList("Economic", "Executive"));

        // Set default values
        concessionTypeBox.setValue("None");
        classBox.setValue("Economic");
    }

    private void loadInitialData() {
        // Load some sample fare data if needed
    }

    @FXML
    private void calculateFare() {
        if (!validateInput()) {
            return;
        }

        try {
            progressIndicator.setVisible(true);

            String source = sourceBox.getValue();
            String destination = destBox.getValue();
            String concession = concessionTypeBox.getValue();
            String seatClass = classBox.getValue();

            // Get base fare from database
            List<Fare> fares = fareDAO.getFaresByRoute(source, destination);

            if (fares.isEmpty()) {
                fareResultLabel.setText("❌ No fare found for this route.");
                fareResultLabel.setStyle("-fx-text-fill: red;");
                progressIndicator.setVisible(false);
                return;
            }

            // Find the appropriate fare based on class
            double baseFare = findAppropriateFare(fares, seatClass);

            if (baseFare <= 0) {
                fareResultLabel.setText("❌ No fare found for selected class.");
                fareResultLabel.setStyle("-fx-text-fill: red;");
                progressIndicator.setVisible(false);
                return;
            }

            // Apply concession
            double finalFare = FareCalculator.applyConcession(baseFare, concession);

            // Display results
            displayFareResults(baseFare, finalFare, concession, fares);

        } catch (SQLException e) {
            showAlert("Database Error", "Failed to calculate fare: " + e.getMessage());
            e.printStackTrace();
        } finally {
            progressIndicator.setVisible(false);
        }
    }

    private double findAppropriateFare(List<Fare> fares, String seatClass) {
        for (Fare fare : fares) {
            if ("Executive".equalsIgnoreCase(seatClass) && "X".equalsIgnoreCase(fare.getC_CODE())) {
                return fare.getFARE();
            } else if ("Economic".equalsIgnoreCase(seatClass) && "E".equalsIgnoreCase(fare.getC_CODE())) {
                return fare.getFARE();
            }
        }
        return 0.0;
    }

    private void displayFareResults(double baseFare, double finalFare, String concession, List<Fare> fares) {
        String concessionText = "None".equals(concession) ? "No concession applied" :
                concession + " concession applied";

        double discount = baseFare - finalFare;
        double discountPercentage = (discount / baseFare) * 100;

        String resultText = String.format(
                "✅ Base Fare: ₹%.2f\n" +
                        "🎫 %s\n" +
                        "💰 Final Fare: ₹%.2f\n" +
                        "📉 Discount: ₹%.2f (%.1f%%)",
                baseFare, concessionText, finalFare, discount, discountPercentage
        );

        fareResultLabel.setText(resultText);
        fareResultLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");

        // Display fare details
        displayFareDetails(fares);
    }

    private void displayFareDetails(List<Fare> fares) {
        fareDetailsContainer.getChildren().clear();

        Label header = new Label("Available Fares for Route:");
        header.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        fareDetailsContainer.getChildren().add(header);

        for (Fare fare : fares) {
            String classType = "E".equalsIgnoreCase(fare.getC_CODE()) ? "Economic" : "Executive";
            String fareText = String.format("%s Class: ₹%.2f | Depart: %s | Arrive: %s",
                    classType, fare.getFARE(),
                    fare.getD_TIME() != null ? fare.getD_TIME().toString() : "N/A",
                    fare.getA_TIME() != null ? fare.getA_TIME().toString() : "N/A");

            Label fareLabel = new Label(fareText);
            fareLabel.setStyle("-fx-border-color: #e0e0e0; -fx-padding: 5px; -fx-background-color: #f5f5f5;");
            fareDetailsContainer.getChildren().add(fareLabel);
        }
    }

    @FXML
    private void handleShowAllFares() {
        try {
            progressIndicator.setVisible(true);
            List<Fare> allFares = fareDAO.getAllFares();
            displayAllFares(allFares);
        } catch (SQLException e) {
            showAlert("Database Error", "Failed to load fares: " + e.getMessage());
            e.printStackTrace();
        } finally {
            progressIndicator.setVisible(false);
        }
    }

    private void displayAllFares(List<Fare> fares) {
        fareDetailsContainer.getChildren().clear();

        Label header = new Label("All Available Fares:");
        header.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        fareDetailsContainer.getChildren().add(header);

        if (fares.isEmpty()) {
            Label noDataLabel = new Label("No fare data available.");
            fareDetailsContainer.getChildren().add(noDataLabel);
            return;
        }

        for (Fare fare : fares) {
            String classType = "E".equalsIgnoreCase(fare.getC_CODE()) ? "Economic" : "Executive";
            String fareText = String.format("%s → %s | %s Class: ₹%.2f | Flight: %s",
                    fare.getS_PLACE(), fare.getD_PLACE(), classType, fare.getFARE(), fare.getF_CODE());

            Label fareLabel = new Label(fareText);
            fareLabel.setStyle("-fx-border-color: #e0e0e0; -fx-padding: 5px; -fx-background-color: #f8f8f8;");
            fareDetailsContainer.getChildren().add(fareLabel);
        }
    }

    private boolean validateInput() {
        if (sourceBox.getValue() == null || destBox.getValue() == null ||
                concessionTypeBox.getValue() == null || classBox.getValue() == null) {

            fareResultLabel.setText("⚠️ Please select all options.");
            fareResultLabel.setStyle("-fx-text-fill: orange;");
            return false;
        }

        if (sourceBox.getValue().equals(destBox.getValue())) {
            fareResultLabel.setText("⚠️ Source and destination cannot be the same.");
            fareResultLabel.setStyle("-fx-text-fill: orange;");
            return false;
        }

        return true;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}