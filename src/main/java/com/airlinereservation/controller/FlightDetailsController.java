// FlightDetailsController.java - FIXED (F_CODE as integer)
package com.airlinereservation.controller;

import com.airlinereservation.database.FlightDAO;
import com.airlinereservation.model.Flight;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.sql.SQLException;
import java.util.List;

public class FlightDetailsController {

    @FXML private TextField flightNameField;
    @FXML private TextField flightCodeField;  // This will now accept numbers
    @FXML private TextField classCodeField;
    @FXML private TextField executiveSeatsField;
    @FXML private TextField economicSeatsField;
    @FXML private VBox flightListContainer;
    @FXML private Button saveButton;
    @FXML private ProgressIndicator progressIndicator;

    private FlightDAO flightDAO = new FlightDAO();
    private ObservableList<Flight> flights;
    private int currentIndex = 0;

    @FXML
    public void initialize() {
        setupVisualEffects();
        loadFlights();
        displayCurrentFlight();
        populateFlightList();
    }

    private void setupVisualEffects() {
        // DropShadow effect on save button
        DropShadow dropShadow = new DropShadow();
        dropShadow.setColor(Color.DARKBLUE);
        dropShadow.setRadius(10);
        dropShadow.setOffsetX(3);
        dropShadow.setOffsetY(3);
        saveButton.setEffect(dropShadow);

        // FadeTransition on save button
        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(2), saveButton);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.4);
        fadeTransition.setCycleCount(FadeTransition.INDEFINITE);
        fadeTransition.setAutoReverse(true);
        fadeTransition.play();
    }

    private void loadFlights() {
        try {
            progressIndicator.setVisible(true);
            List<Flight> flightList = flightDAO.getAllFlights();
            flights = FXCollections.observableArrayList(flightList);

            if (flights.isEmpty()) {
                showAlert("Info", "No flights found. Add new flights using the form.");
            }
        } catch (SQLException e) {
            showAlert("Database Error", "Failed to load flights: " + e.getMessage());
            e.printStackTrace();
        } finally {
            progressIndicator.setVisible(false);
        }
    }

    private void displayCurrentFlight() {
        if (!flights.isEmpty() && currentIndex >= 0 && currentIndex < flights.size()) {
            Flight flight = flights.get(currentIndex);
            flightNameField.setText(flight.getF_NAME());
            flightCodeField.setText(String.valueOf(flight.getF_CODE()));  // Convert int to String
            classCodeField.setText(flight.getC_CODE());
            executiveSeatsField.setText(String.valueOf(flight.getT_EXE_SEAT_NO()));
            economicSeatsField.setText(String.valueOf(flight.getT_ECO_SEAT_NO()));
        } else {
            clearForm();
        }
    }

    private void populateFlightList() {
        flightListContainer.getChildren().clear();
        if (flights != null) {
            for (int i = 0; i < flights.size(); i++) {
                Flight flight = flights.get(i);
                Label label = new Label((i + 1) + ". " + flight.getF_NAME() +
                        " (Code: " + flight.getF_CODE() + ") - " +  // Now showing numeric code
                        "Class: " + flight.getC_CODE() + " - " +
                        "Exec: " + flight.getT_EXE_SEAT_NO() + ", " +
                        "Eco: " + flight.getT_ECO_SEAT_NO());

                label.setStyle("-fx-border-color: #dddddd; -fx-padding: 8px; -fx-background-color: " +
                        (i == currentIndex ? "#e3f2fd" : "#f9f9f9") + ";");
                label.setPrefWidth(500);

                final int index = i;
                label.setOnMouseClicked(e -> {
                    currentIndex = index;
                    displayCurrentFlight();
                    populateFlightList(); // Refresh to update highlighting
                });

                flightListContainer.getChildren().add(label);
            }
        }
    }

    private void clearForm() {
        flightNameField.clear();
        flightCodeField.clear();
        classCodeField.clear();
        executiveSeatsField.clear();
        economicSeatsField.clear();
    }

    private boolean validateForm() {
        if (flightNameField.getText().trim().isEmpty() ||
                flightCodeField.getText().trim().isEmpty() ||
                classCodeField.getText().trim().isEmpty() ||
                executiveSeatsField.getText().trim().isEmpty() ||
                economicSeatsField.getText().trim().isEmpty()) {

            showAlert("Validation Error", "All fields are required.");
            return false;
        }

        try {
            // Validate that flight code is a valid integer
            Integer.parseInt(flightCodeField.getText());
            Integer.parseInt(executiveSeatsField.getText());
            Integer.parseInt(economicSeatsField.getText());
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Flight Code and Seat numbers must be valid integers.");
            return false;
        }

        return true;
    }

    @FXML
    private void handleSave() {
        if (!validateForm()) {
            return;
        }

        try {
            Flight flight = new Flight();
            flight.setF_NAME(flightNameField.getText().trim());
            flight.setF_CODE(Integer.parseInt(flightCodeField.getText().trim()));  // Parse to int
            flight.setC_CODE(classCodeField.getText().trim());
            flight.setT_EXE_SEAT_NO(Integer.parseInt(executiveSeatsField.getText()));
            flight.setT_ECO_SEAT_NO(Integer.parseInt(economicSeatsField.getText()));

            if (currentIndex == -1) {
                // New flight
                flightDAO.addFlight(flight);
                showAlert("Success", "Flight added successfully!");
            } else {
                // Update existing flight
                flightDAO.updateFlight(flight);
                showAlert("Success", "Flight updated successfully!");
            }

            loadFlights();
            if (currentIndex == -1) {
                currentIndex = flights.size() - 1; // Select the newly added flight
            }
            displayCurrentFlight();
            populateFlightList();

        } catch (SQLException e) {
            showAlert("Database Error", "Failed to save flight: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            showAlert("Error", "An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDelete() {
        if (flights.isEmpty() || currentIndex < 0) {
            showAlert("Error", "No flight selected to delete.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Delete");
        confirmation.setHeaderText("Delete Flight");
        confirmation.setContentText("Are you sure you want to delete flight: " +
                flights.get(currentIndex).getF_NAME() + "?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    Flight flight = flights.get(currentIndex);
                    flightDAO.deleteFlight(flight.getF_CODE());  // Now passing int

                    showAlert("Success", "Flight deleted successfully!");
                    loadFlights();

                    if (!flights.isEmpty()) {
                        currentIndex = Math.min(currentIndex, flights.size() - 1);
                        displayCurrentFlight();
                    } else {
                        handleNew();
                    }
                    populateFlightList();

                } catch (SQLException e) {
                    showAlert("Database Error", "Failed to delete flight: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }

    // ... rest of the methods remain the same (goFirst, goPrevious, etc.)
    @FXML
    private void goFirst() {
        if (!flights.isEmpty()) {
            currentIndex = 0;
            displayCurrentFlight();
            populateFlightList();
        }
    }

    @FXML
    private void goPrevious() {
        if (currentIndex > 0) {
            currentIndex--;
            displayCurrentFlight();
            populateFlightList();
        }
    }

    @FXML
    private void goNext() {
        if (!flights.isEmpty() && currentIndex < flights.size() - 1) {
            currentIndex++;
            displayCurrentFlight();
            populateFlightList();
        }
    }

    @FXML
    private void goLast() {
        if (!flights.isEmpty()) {
            currentIndex = flights.size() - 1;
            displayCurrentFlight();
            populateFlightList();
        }
    }

    @FXML
    private void handleNew() {
        currentIndex = -1; // Indicates new record
        clearForm();
        flightListContainer.getChildren().forEach(node -> {
            if (node instanceof Label) {
                node.setStyle("-fx-border-color: #dddddd; -fx-padding: 8px; -fx-background-color: #f9f9f9;");
            }
        });
    }

    @FXML
    private void handleUpdate() {
        if (flights.isEmpty() || currentIndex < 0) {
            showAlert("Error", "No flight selected to update.");
            return;
        }
        handleSave(); // Update uses the same logic as save for existing records
    }

    @FXML
    private void handleRefresh() {
        loadFlights();
        if (!flights.isEmpty()) {
            currentIndex = 0;
            displayCurrentFlight();
        }
        populateFlightList();
        showAlert("Info", "Flight list refreshed.");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}