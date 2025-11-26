// CancellationController.java - FIXED (use getDAYS_LEFT() instead of getDaysLeftAsInt())
package com.airlinereservation.controller;

import com.airlinereservation.database.CancellationDAO;
import com.airlinereservation.model.Cancellation;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.List;

public class CancellationController {

    @FXML private TextField pnrField;
    @FXML private TableView<Cancellation> passengerTable;
    @FXML private TableColumn<Cancellation, String> pnrColumn;
    @FXML private TableColumn<Cancellation, String> nameColumn;
    @FXML private TableColumn<Cancellation, String> flightColumn;
    @FXML private TableColumn<Cancellation, String> dateColumn;
    @FXML private TableColumn<Cancellation, String> seatColumn;
    @FXML private Label cancelStatus;
    @FXML private Button deleteButton;
    @FXML private ProgressIndicator progressIndicator;

    private CancellationDAO cancellationDAO = new CancellationDAO();
    private ObservableList<Cancellation> cancellations = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupVisualEffects();
        setupTableColumns();
        loadAllReservations();
    }

    private void setupVisualEffects() {
        // DropShadow effect on delete button
        DropShadow dropShadow = new DropShadow();
        dropShadow.setColor(Color.DARKRED);
        dropShadow.setRadius(8);
        dropShadow.setOffsetX(2);
        dropShadow.setOffsetY(2);
        deleteButton.setEffect(dropShadow);

        // FadeTransition on delete button
        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1.5), deleteButton);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.4);
        fadeTransition.setCycleCount(FadeTransition.INDEFINITE);
        fadeTransition.setAutoReverse(true);
        fadeTransition.play();
    }

    private void setupTableColumns() {
        pnrColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCUST_CODE()));
        nameColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCUST_CODE())); // Using CUST_CODE as name
        flightColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCLASS()));

        // FIXED: Use getDAYS_LEFT() instead of getDaysLeftAsInt()
        dateColumn.setCellValueFactory(cellData -> {
            int daysLeft = cellData.getValue().getDAYS_LEFT(); // Changed from getDaysLeftAsInt()
            return new javafx.beans.property.SimpleStringProperty(daysLeft + " days");
        });

        seatColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(String.valueOf(cellData.getValue().getS_NO())));

        // Make table rows selectable
        passengerTable.setRowFactory(tv -> {
            TableRow<Cancellation> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 1) {
                    Cancellation selected = row.getItem();
                    pnrField.setText(selected.getCUST_CODE());
                }
            });
            return row;
        });
    }

    @FXML
    private void handleShow() {
        String pnr = pnrField.getText().trim();
        if (pnr.isEmpty()) {
            showAlert("Input Error", "Please enter a PNR number or customer name.");
            return;
        }

        try {
            progressIndicator.setVisible(true);
            List<Cancellation> records = cancellationDAO.getPassengerByPNR(pnr);
            cancellations.clear();
            cancellations.addAll(records);
            passengerTable.setItems(cancellations);

            if (records.isEmpty()) {
                cancelStatus.setText("❌ No reservations found for: " + pnr);
                cancelStatus.setStyle("-fx-text-fill: red;");
            } else {
                cancelStatus.setText("✅ Found " + records.size() + " reservation(s)");
                cancelStatus.setStyle("-fx-text-fill: green;");
            }
        } catch (Exception e) {
            showAlert("Database Error", "Failed to retrieve reservations: " + e.getMessage());
            e.printStackTrace();
        } finally {
            progressIndicator.setVisible(false);
        }
    }

    @FXML
    private void handleDelete() {
        Cancellation selected = passengerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Error", "Please select a reservation to cancel.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Cancellation");
        confirmation.setHeaderText("Cancel Reservation");
        confirmation.setContentText("Are you sure you want to cancel reservation for: " +
                selected.getCUST_CODE() + "?\nThis action cannot be undone.");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                cancelReservation(selected);
            }
        });
    }

    private void cancelReservation(Cancellation cancellation) {
        try {
            progressIndicator.setVisible(true);

            boolean success = cancellationDAO.cancelTicket(
                    cancellation.getCUST_CODE(),
                    cancellation.getCLASS(),
                    cancellation.getS_NO()
            );

            if (success) {
                cancelStatus.setText("✅ Reservation cancelled successfully!");
                cancelStatus.setStyle("-fx-text-fill: green;");

                // Calculate refund amount
                double refundAmount = calculateRefundAmount(cancellation);

                // Show refund details
                showAlert("Cancellation Successful",
                        "Reservation cancelled for: " + cancellation.getCUST_CODE() +
                                "\nRefund Amount: ₹" + refundAmount +
                                "\nCancellation fee: ₹" + (cancellation.getBASIC_AMOUNT() - refundAmount));

                // Refresh the table
                handleShow();
            } else {
                cancelStatus.setText("❌ Cancellation failed. Please try again.");
                cancelStatus.setStyle("-fx-text-fill: red;");
            }
        } catch (Exception e) {
            showAlert("Cancellation Error", "Failed to cancel reservation: " + e.getMessage());
            e.printStackTrace();
        } finally {
            progressIndicator.setVisible(false);
        }
    }

    private double calculateRefundAmount(Cancellation cancellation) {
        // FIXED: Use getDAYS_LEFT() directly since it's now an integer
        int daysLeft = cancellation.getDAYS_LEFT(); // Changed from getDaysLeftAsInt()
        double baseAmount = cancellation.getBASIC_AMOUNT();

        if (daysLeft >= 30) {
            return baseAmount * 0.9; // 90% refund
        } else if (daysLeft >= 15) {
            return baseAmount * 0.75; // 75% refund
        } else if (daysLeft >= 7) {
            return baseAmount * 0.5; // 50% refund
        } else if (daysLeft >= 3) {
            return baseAmount * 0.25; // 25% refund
        } else {
            return 0; // No refund
        }
    }

    @FXML
    private void handleShowAll() {
        try {
            progressIndicator.setVisible(true);
            List<Cancellation> allReservations = cancellationDAO.getAllReservations();
            cancellations.clear();
            cancellations.addAll(allReservations);
            passengerTable.setItems(cancellations);

            cancelStatus.setText("📋 Showing all reservations: " + allReservations.size() + " found");
            cancelStatus.setStyle("-fx-text-fill: blue;");
        } catch (Exception e) {
            showAlert("Database Error", "Failed to load all reservations: " + e.getMessage());
            e.printStackTrace();
        } finally {
            progressIndicator.setVisible(false);
        }
    }

    @FXML
    private void handleClear() {
        pnrField.clear();
        cancellations.clear();
        cancelStatus.setText("Cleared. Enter PNR to search.");
        cancelStatus.setStyle("-fx-text-fill: black;");
    }

    private void loadAllReservations() {
        try {
            List<Cancellation> allReservations = cancellationDAO.getAllReservations();
            cancellations.addAll(allReservations);
        } catch (Exception e) {
            System.err.println("Failed to load initial reservations: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}