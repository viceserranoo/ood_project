package com.duoc.ecoprint;

import com.duoc.ecoprint.controller.EcoprintController;
import com.duoc.ecoprint.dao.ClienteDAO;
import com.duoc.ecoprint.dao.OrdenDAO;
import com.duoc.ecoprint.dao.impl.ClienteDAOImpl;
import com.duoc.ecoprint.dao.impl.OrdenDAOImpl;
import com.duoc.ecoprint.repository.EcoprintRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        try {
            OrdenDAO ordenDAO = new OrdenDAOImpl();
            ClienteDAO clienteDAO = new ClienteDAOImpl();
            EcoprintRepository repository = new EcoprintRepository(ordenDAO, clienteDAO);

            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/duoc/ecoprint/MainView.fxml"));
            Parent root = fxmlLoader.load();

            EcoprintController mainController = fxmlLoader.getController();
            mainController.setRepository(repository);

            Scene scene = new Scene(root, 950, 620);
            stage.setTitle("EcoPrint - Gestión de Órdenes de Impresión");
            stage.setScene(scene);
            stage.setMinWidth(850);
            stage.setMinHeight(550);
            stage.show();

        } catch (IOException e) {
            System.err.println("Error crítico al cargar la interfaz JavaFX: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}