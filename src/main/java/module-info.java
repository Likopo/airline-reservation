module com.airlinereservation {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports com.airlinereservation;
    opens com.airlinereservation to javafx.fxml;
    opens com.airlinereservation.controller to javafx.fxml;
}