module com.example.ecoprint {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.duoc.ecoprint to javafx.fxml;
    exports com.duoc.ecoprint;
}