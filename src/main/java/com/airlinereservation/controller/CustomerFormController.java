// CustomerFormController.java - UPDATED
package com.airlinereservation.controller;

import com.airlinereservation.database.CustomerDAO;
import com.airlinereservation.model.Customer;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CustomerFormController {

    @FXML private TextField fullNameField;
    @FXML private TextField fatherNameField;
    @FXML private ComboBox<String> genderBox;
    @FXML private DatePicker dobPicker;
    @FXML private TextArea addressArea;
    @FXML private TextField phoneField;
    @FXML private TextField professionField;
    @FXML private ComboBox<String> concessionBox;
    @FXML private Button nextButton;
    @FXML private ProgressIndicator progressIndicator;

    private Customer customer;
    private CustomerDAO customerDAO = new CustomerDAO();

    @FXML
    public void initialize() {
        setupVisualEffects();
        setupDatePicker();
        initializeComboBoxes();
    }

    private void setupVisualEffects() {
        // DropShadow effect on next button
        DropShadow dropShadow = new DropShadow();
        dropShadow.setColor(Color.DARKGREEN);
        dropShadow.setRadius(10);
        dropShadow.setOffsetX(3);
        dropShadow.setOffsetY(3);
        nextButton.setEffect(dropShadow);

        // FadeTransition on next button
        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1.5), nextButton);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.4);
        fadeTransition.setCycleCount(FadeTransition.INDEFINITE);
        fadeTransition.setAutoReverse(true);
        fadeTransition.play();
    }

    private void setupDatePicker() {
        // Set up date picker converter
        dobPicker.setConverter(new StringConverter<LocalDate>() {
            private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : dateFormatter.format(date);
            }

            @Override
            public LocalDate fromString(String string) {
                if (string == null || string.isEmpty()) return null;
                return LocalDate.parse(string, dateFormatter);
            }
        });

        // Set date picker to allow only past dates (for date of birth)
        dobPicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isAfter(LocalDate.now()));
            }
        });
    }

    private void initializeComboBoxes() {
        genderBox.setItems(javafx.collections.FXCollections.observableArrayList(
                "Male", "Female", "Other"
        ));

        concessionBox.setItems(javafx.collections.FXCollections.observableArrayList(
                "None", "Student", "Senior Citizen", "Cancer Patient"
        ));

        // Set default values
        concessionBox.setValue("None");
    }

    @FXML
    private void handleReset() {
        clearForm();
        showAlert("Form Reset", "All fields have been cleared.");
    }

    @FXML
    private void handleNext() {
        if (!validateForm()) {
            return;
        }

        try {
            progressIndicator.setVisible(true);

            // Create customer object
            customer = new Customer();
            customer.setCustName(fullNameField.getText().trim());
            customer.setFatherName(fatherNameField.getText().trim());
            customer.setGender(genderBox.getValue());
            customer.setDob(dobPicker.getValue());
            customer.setAddress(addressArea.getText().trim());
            customer.setTelNo(phoneField.getText().trim());
            customer.setProfession(professionField.getText().trim());
            customer.setConcession(concessionBox.getValue());
            customer.setSecurity(generateSecurityCode());
            customer.setTDate(java.time.LocalDate.now().toString()); // Current date as travel date

            // Save to database
            customerDAO.addCustomer(customer);

            showAlert("Success", "Customer details saved successfully!\nSecurity Code: " + customer.getSecurity());

            // Optional: Clear form after successful submission
            // clearForm();

        } catch (Exception e) {
            showAlert("Error", "Failed to save customer details: " + e.getMessage());
            e.printStackTrace();
        } finally {
            progressIndicator.setVisible(false);
        }
    }

    private boolean validateForm() {
        // Validate full name
        if (fullNameField.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Full Name is required.");
            fullNameField.requestFocus();
            return false;
        }

        // Validate phone number
        String phone = phoneField.getText().trim();
        if (phone.isEmpty()) {
            showAlert("Validation Error", "Phone Number is required.");
            phoneField.requestFocus();
            return false;
        }

        if (!phone.matches("\\d{10}")) {
            showAlert("Validation Error", "Phone Number must be 10 digits.");
            phoneField.requestFocus();
            return false;
        }

        // Validate date of birth
        if (dobPicker.getValue() == null) {
            showAlert("Validation Error", "Date of Birth is required.");
            dobPicker.requestFocus();
            return false;
        }

        // Validate age (must be at least 5 years old)
        LocalDate dob = dobPicker.getValue();
        LocalDate minDob = LocalDate.now().minusYears(5);
        if (dob.isAfter(minDob)) {
            showAlert("Validation Error", "Customer must be at least 5 years old.");
            dobPicker.requestFocus();
            return false;
        }

        // Validate address
        if (addressArea.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Address is required.");
            addressArea.requestFocus();
            return false;
        }

        return true;
    }

    private String generateSecurityCode() {
        String namePart = fullNameField.getText().trim().substring(0, Math.min(3, fullNameField.getText().length())).toUpperCase();
        String phonePart = phoneField.getText().trim().substring(Math.max(0, phoneField.getText().length() - 4));
        return namePart + phonePart + System.currentTimeMillis() % 1000;
    }

    private void clearForm() {
        fullNameField.clear();
        fatherNameField.clear();
        genderBox.setValue(null);
        dobPicker.setValue(null);
        addressArea.clear();
        phoneField.clear();
        professionField.clear();
        concessionBox.setValue("None");
        customer = null;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public Customer getCustomer() {
        return customer;
    }

    public boolean isFormValid() {
        return validateForm();
    }

    public void setTravelDate(String travelDate) {
        if (customer != null) {
            customer.setTDate(travelDate);
        }
    }
}