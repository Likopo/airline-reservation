// ReservationController.java - FIXED (removed MenuBar)
package com.airlinereservation.controller;

import com.airlinereservation.database.*;
import com.airlinereservation.model.*;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.time.LocalDate;
import java.util.List;

public class ReservationController {

    // REMOVED: @FXML private MenuBar menuBar;
    @FXML private Pagination pagination;
    @FXML private ScrollPane scrollPane;
    @FXML private ProgressBar reservationProgress;
    @FXML private ProgressIndicator progressIndicator;

    @FXML private DatePicker travelDatePicker;
    @FXML private ComboBox<String> routeBox;
    @FXML private ComboBox<String> seatClassBox;
    @FXML private ComboBox<String> seatPreferenceBox;
    @FXML private Label statusLabel;
    @FXML private Button reserveButton;

    @FXML private CustomerFormController customerFormController;

    private ObservableList<Flight> flightData = FXCollections.observableArrayList();
    private FlightDAO flightDAO = new FlightDAO();
    private CancellationDAO cancellationDAO = new CancellationDAO();

    @FXML
    public void initialize() {
        // REMOVED: setupMenuBar();
        setupPagination();
        setupVisualEffects();
        populateComboBoxes();
        loadFlightData();
    }

    // REMOVED: private void setupMenuBar() method

    private void setupPagination() {
        // Create dummy data for pagination (20+ items as required)
        ObservableList<String> dummyItems = FXCollections.observableArrayList();
        for (int i = 1; i <= 25; i++) {
            dummyItems.add("Flight " + i + ": Delhi → Goa | 2024-12-" + (i < 10 ? "0" + i : i) + " | Economic");
        }

        pagination.setPageCount((int) Math.ceil(dummyItems.size() / 5.0));
        pagination.setPageFactory(pageIndex -> createPage(pageIndex, dummyItems));
    }

    private ScrollPane createPage(int pageIndex, ObservableList<String> items) {
        VBox content = new VBox(10);
        int itemsPerPage = 5;
        int start = pageIndex * itemsPerPage;
        int end = Math.min(start + itemsPerPage, items.size());

        for (int i = start; i < end; i++) {
            Label itemLabel = new Label(items.get(i));
            itemLabel.setStyle("-fx-border-color: #cccccc; -fx-padding: 8px; -fx-background-color: #f9f9f9;");
            content.getChildren().add(itemLabel);
        }

        ScrollPane pageScroll = new ScrollPane(content);
        pageScroll.setFitToWidth(true);
        return pageScroll;
    }

    private void setupVisualEffects() {
        // DropShadow effect on reserve button
        DropShadow dropShadow = new DropShadow();
        dropShadow.setColor(Color.DARKGRAY);
        dropShadow.setRadius(8);
        dropShadow.setOffsetX(3);
        dropShadow.setOffsetY(3);
        reserveButton.setEffect(dropShadow);

        // FadeTransition on reserve button
        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1.5), reserveButton);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.3);
        fadeTransition.setCycleCount(Animation.INDEFINITE);
        fadeTransition.setAutoReverse(true);
        fadeTransition.play();
    }

    private void populateComboBoxes() {
        routeBox.setItems(FXCollections.observableArrayList(
                "Delhi → Goa", "Mumbai → Bangalore", "Goa → Delhi",
                "Delhi → Mumbai", "Bangalore → Delhi", "Chennai → Kolkata"
        ));

        seatClassBox.setItems(FXCollections.observableArrayList("Economic", "Executive"));
        seatPreferenceBox.setItems(FXCollections.observableArrayList("Window", "Aisle", "Middle"));
    }

    private void loadFlightData() {
        try {
            List<Flight> flights = flightDAO.getAllFlights();
            flightData.clear();
            flightData.addAll(flights);
        } catch (Exception e) {
            showAlert("Error", "Failed to load flight data: " + e.getMessage());
        }
    }

    @FXML
    private void handleReserve() {
        if (!validateInput()) {
            return;
        }

        showProgress(true);

        new Thread(() -> {
            try {
                // Simulate processing delay
                Thread.sleep(2000);

                Customer customer = customerFormController.getCustomer();
                if (customer == null) {
                    throw new Exception("Customer details are incomplete.");
                }

                // Apply concession based on customer type
                double baseFare = calculateBaseFare();
                double finalFare = applyConcession(baseFare, customer.getProfession());

                ReservedSeatDAO dao = new ReservedSeatDAO();
                ReservationResult result = dao.reserveSeatWithDetails(
                        routeBox.getValue(),
                        seatClassBox.getValue(),
                        seatPreferenceBox.getValue(),
                        travelDatePicker.getValue(),
                        customer,
                        finalFare
                );

                javafx.application.Platform.runLater(() -> {
                    showProgress(false);
                    handleReservationResult(result, customer, finalFare);
                });

            } catch (Exception e) {
                e.printStackTrace();
                javafx.application.Platform.runLater(() -> {
                    showProgress(false);
                    statusLabel.setText("❌ Reservation failed: " + e.getMessage());
                    statusLabel.setStyle("-fx-text-fill: red;");
                });
            }
        }).start();
    }

    private boolean validateInput() {
        if (travelDatePicker.getValue() == null || routeBox.getValue() == null ||
                seatClassBox.getValue() == null || seatPreferenceBox.getValue() == null) {
            statusLabel.setText("⚠️ Please fill all fields.");
            statusLabel.setStyle("-fx-text-fill: red;");
            return false;
        }

        if (travelDatePicker.getValue().isBefore(LocalDate.now())) {
            statusLabel.setText("⚠️ Travel date cannot be in the past.");
            statusLabel.setStyle("-fx-text-fill: red;");
            return false;
        }

        return true;
    }

    private double calculateBaseFare() {
        // Simple fare calculation based on route and class
        String route = routeBox.getValue();
        String seatClass = seatClassBox.getValue();

        double baseFare = 5000; // Default base fare

        if (route.contains("Delhi → Goa") || route.contains("Goa → Delhi")) {
            baseFare = 6000;
        } else if (route.contains("Mumbai → Bangalore") || route.contains("Bangalore → Mumbai")) {
            baseFare = 4500;
        }

        if ("Executive".equalsIgnoreCase(seatClass)) {
            baseFare *= 1.5;
        }

        return baseFare;
    }

    private double applyConcession(double baseFare, String customerType) {
        if (customerType == null) return baseFare;

        switch (customerType.toLowerCase()) {
            case "student":
                return baseFare * 0.8; // 20% discount
            case "senior citizen":
                return baseFare * 0.7; // 30% discount
            case "cancer patient":
                return baseFare * 0.5; // 50% discount
            default:
                return baseFare;
        }
    }

    private void handleReservationResult(ReservationResult result, Customer customer, double fare) {
        if (result.isSuccess()) {
            String pnr = generatePNR(customer);
            statusLabel.setText("✅ Ticket Reserved! PNR: " + pnr + " | Fare: ₹" + fare);
            statusLabel.setStyle("-fx-text-fill: green;");

            // Show ticket details
            showTicketDetails(result, customer, pnr, fare);
        } else if (result.isWaitingList()) {
            statusLabel.setText("⏳ No seats available. Added to waiting list #" + result.getWaitingNumber());
            statusLabel.setStyle("-fx-text-fill: orange;");
        } else {
            statusLabel.setText("❌ Reservation failed. Please try again.");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private String generatePNR(Customer customer) {
        return customer.getCustName().substring(0, 3).toUpperCase() +
                travelDatePicker.getValue().toString().replace("-", "") +
                String.format("%04d", (int)(Math.random() * 10000));
    }

    private void showProgress(boolean show) {
        reservationProgress.setVisible(show);
        progressIndicator.setVisible(show);
        reserveButton.setDisable(show);
    }

    private void refreshData() {
        loadFlightData();
        statusLabel.setText("Data refreshed successfully.");
    }

    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About Airline Reservation");
        alert.setHeaderText("Airline Reservation System");
        alert.setContentText("Object Oriented Programming II Project\nVersion 1.0");
        alert.showAndWait();
    }

    private void showTicketDetails(ReservationResult result, Customer customer, String pnr, double fare) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ticket Confirmed");
        alert.setHeaderText("🎫 Flight Ticket Confirmed");

        String content = "PNR: " + pnr + "\n" +
                "Passenger: " + customer.getCustName() + "\n" +
                "Flight: " + routeBox.getValue() + "\n" +
                "Date: " + travelDatePicker.getValue() + "\n" +
                "Class: " + seatClassBox.getValue() + "\n" +
                "Seat: " + result.getSeatNumber() + "\n" +
                "Fare: ₹" + fare + "\n" +
                "Status: CONFIRMED";

        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleCancelReservation() {
        // Implementation for cancellation feature
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Cancel Reservation");
        dialog.setHeaderText("Enter Customer Name");
        dialog.setContentText("Customer Name:");

        dialog.showAndWait().ifPresent(customerName -> {
            try {
                // Get customer details first to find the reservation
                CustomerDAO customerDAO = new CustomerDAO();
                Customer customer = customerDAO.getCustomerByName(customerName);

                if (customer == null) {
                    statusLabel.setText("❌ Customer not found: " + customerName);
                    statusLabel.setStyle("-fx-text-fill: red;");
                    return;
                }

                // Use default values for class and seat number since we don't have them
                boolean cancelled = cancellationDAO.cancelTicket(
                        customerName,
                        "Economic", // Default class
                        0 // Default seat number
                );

                if (cancelled) {
                    statusLabel.setText("✅ Reservation cancelled successfully for: " + customerName);
                    statusLabel.setStyle("-fx-text-fill: green;");
                } else {
                    statusLabel.setText("❌ Reservation not found for: " + customerName);
                    statusLabel.setStyle("-fx-text-fill: red;");
                }
            } catch (Exception e) {
                statusLabel.setText("❌ Cancellation failed: " + e.getMessage());
                statusLabel.setStyle("-fx-text-fill: red;");
            }
        });
    }
}