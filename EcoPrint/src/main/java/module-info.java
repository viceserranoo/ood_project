module com.example.ecoprint {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.duoc.ecoprint to javafx.fxml;
    exports com.duoc.ecoprint;
}