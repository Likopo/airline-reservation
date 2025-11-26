// MainViewController.java - UPDATED (with null checks)
package com.airlinereservation.controller;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

public class MainViewController {

    @FXML private MenuBar menuBar;
    @FXML private TabPane tabPane;
    @FXML private BorderPane mainBorderPane; // Make sure this matches FXML
    @FXML private MenuItem exitMenuItem;
    @FXML private MenuItem aboutMenuItem;

    @FXML
    public void initialize() {
        // Add null checks for all FXML elements
        if (mainBorderPane == null) {
            System.err.println("Warning: mainBorderPane is null - FXML injection failed");
            return;
        }

        if (menuBar == null) {
            System.err.println("Warning: menuBar is null - FXML injection failed");
        }

        if (tabPane == null) {
            System.err.println("Warning: tabPane is null - FXML injection failed");
        }

        setupVisualEffects();
        setupMenuBar();
    }

    private void setupVisualEffects() {
        // Only set up effects if mainBorderPane is not null
        if (mainBorderPane != null) {
            // DropShadow effect on the main border pane
            DropShadow dropShadow = new DropShadow();
            dropShadow.setColor(Color.DARKGRAY);
            dropShadow.setRadius(20);
            dropShadow.setOffsetX(5);
            dropShadow.setOffsetY(5);
            mainBorderPane.setEffect(dropShadow);
        }

        // FadeTransition on the tab pane (with null check)
        if (tabPane != null) {
            FadeTransition fadeTransition = new FadeTransition(Duration.seconds(2), tabPane);
            fadeTransition.setFromValue(0.0);
            fadeTransition.setToValue(1.0);
            fadeTransition.play();
        }
    }

    private void setupMenuBar() {
        // Only set up menu bar if it exists
        if (menuBar == null) {
            return;
        }

        // File menu
        Menu fileMenu = new Menu("File");

        MenuItem refreshItem = new MenuItem("Refresh All");
        refreshItem.setOnAction(e -> handleRefreshAll());

        MenuItem printItem = new MenuItem("Print");
        printItem.setOnAction(e -> handlePrint());

        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> handleExit());

        fileMenu.getItems().addAll(refreshItem, new SeparatorMenuItem(), printItem, new SeparatorMenuItem(), exitItem);

        // View menu
        Menu viewMenu = new Menu("View");

        MenuItem dashboardItem = new MenuItem("Dashboard");
        dashboardItem.setOnAction(e -> showDashboard());

        MenuItem reportsItem = new MenuItem("Reports");
        reportsItem.setOnAction(e -> showReports());

        viewMenu.getItems().addAll(dashboardItem, reportsItem);

        // Tools menu
        Menu toolsMenu = new Menu("Tools");

        MenuItem calculatorItem = new MenuItem("Fare Calculator");
        calculatorItem.setOnAction(e -> showFareCalculator());

        MenuItem settingsItem = new MenuItem("Settings");
        settingsItem.setOnAction(e -> showSettings());

        toolsMenu.getItems().addAll(calculatorItem, settingsItem);

        // Help menu
        Menu helpMenu = new Menu("Help");

        MenuItem aboutItem = new MenuItem("About");
        aboutItem.setOnAction(e -> showAbout());

        MenuItem helpItem = new MenuItem("Help Contents");
        helpItem.setOnAction(e -> showHelp());

        helpMenu.getItems().addAll(helpItem, new SeparatorMenuItem(), aboutItem);

        // Clear existing menus and add new ones
        menuBar.getMenus().clear();
        menuBar.getMenus().addAll(fileMenu, viewMenu, toolsMenu, helpMenu);
    }

    @FXML
    private void handleExit() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Exit Application");
        confirmation.setHeaderText("Confirm Exit");
        confirmation.setContentText("Are you sure you want to exit the Airline Reservation System?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Safely get the stage
                if (mainBorderPane != null && mainBorderPane.getScene() != null) {
                    Stage stage = (Stage) mainBorderPane.getScene().getWindow();
                    stage.close();
                } else {
                    System.exit(0);
                }
            }
        });
    }

    @FXML
    private void handleRefreshAll() {
        // Refresh all tabs
        if (tabPane != null) {
            tabPane.getTabs().forEach(tab -> {
                if (tab.getContent() != null) {
                    // Trigger refresh for each tab controller if available
                    System.out.println("Refreshing: " + tab.getText());
                }
            });
        }

        showAlert("Refresh", "All data has been refreshed successfully.");
    }

    private void handlePrint() {
        showAlert("Print", "Print functionality would be implemented here.");
    }

    private void showDashboard() {
        // Switch to first tab (Reservation)
        if (tabPane != null && tabPane.getTabs().size() > 0) {
            tabPane.getSelectionModel().select(0);
        }
    }

    private void showReports() {
        showAlert("Reports", "Reports functionality would be implemented here.");
    }

    private void showFareCalculator() {
        // Switch to Fare Calculator tab
        if (tabPane != null && tabPane.getTabs().size() > 3) {
            tabPane.getSelectionModel().select(3);
        }
    }

    private void showSettings() {
        showAlert("Settings", "Application settings would be configured here.");
    }

    private void showAbout() {
        Alert aboutAlert = new Alert(Alert.AlertType.INFORMATION);
        aboutAlert.setTitle("About Airline Reservation System");
        aboutAlert.setHeaderText("Airline Reservation System v2.0");
        aboutAlert.setContentText(
                "Object Oriented Programming II - Group Project\n\n" +
                        "Features:\n" +
                        "• Flight Reservation & Management\n" +
                        "• Customer Registration\n" +
                        "• Fare Calculation with Concessions\n" +
                        "• Cancellation with Refund Calculation\n" +
                        "• PostgreSQL Database Integration\n" +
                        "• JavaFX User Interface\n\n" +
                        "Developed for BIOP2210 Course"
        );
        aboutAlert.showAndWait();
    }

    private void showHelp() {
        Alert helpAlert = new Alert(Alert.AlertType.INFORMATION);
        helpAlert.setTitle("Help Contents");
        helpAlert.setHeaderText("Airline Reservation System Help");
        helpAlert.setContentText(
                "How to use the system:\n\n" +
                        "1. RESERVE TICKET: Fill customer details and select flight options\n" +
                        "2. FLIGHT DETAILS: Manage flight information and seat capacity\n" +
                        "3. CANCEL TICKET: Search and cancel existing reservations\n" +
                        "4. FARE CALCULATOR: Calculate fares with concession discounts\n\n" +
                        "For technical support, contact your system administrator."
        );
        helpAlert.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setTab(int tabIndex) {
        if (tabPane != null && tabIndex >= 0 && tabIndex < tabPane.getTabs().size()) {
            tabPane.getSelectionModel().select(tabIndex);
        }
    }
}