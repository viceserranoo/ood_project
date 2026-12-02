module com.example.ecoprint {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.ecoprint to javafx.fxml;
    exports com.example.ecoprint;
}