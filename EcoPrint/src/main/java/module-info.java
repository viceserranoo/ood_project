module com.example.ecoprint {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.duoc.ecoprint to javafx.fxml, javafx.graphics;
    opens com.duoc.ecoprint.controller to javafx.fxml;
    opens com.duoc.ecoprint.model to javafx.base;

    exports com.duoc.ecoprint;
}