package com.duoc.ecoprint.controller;

import com.duoc.ecoprint.dao.PersistenciaException;
import com.duoc.ecoprint.model.Afiche;
import com.duoc.ecoprint.model.Documento;
import com.duoc.ecoprint.model.OrdenImpresion;
import com.duoc.ecoprint.repository.EcoprintRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class EcoprintController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenImpresion> tblOrdenes;
    @FXML private TableColumn<OrdenImpresion, String> colCodigo;
    @FXML private TableColumn<OrdenImpresion, String> colTipo;
    @FXML private TableColumn<OrdenImpresion, String> colCliente;
    @FXML private TableColumn<OrdenImpresion, String> colEstado;
    @FXML private TableColumn<OrdenImpresion, String> colValorTotal;

    @FXML private Button btnNuevaOrden;
    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnEditarOrden;
    @FXML private Button btnEliminarOrden;

    private EcoprintRepository repository;
    private final ObservableList<OrdenImpresion> listaOrdenes = FXCollections.observableArrayList();
    private FilteredList<OrdenImpresion> listaFiltrada;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltroEnTiempoReal();
    }

    public void setRepository(EcoprintRepository repository) {
        this.repository = repository;
        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        NumberFormat formatoClp = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> {
            OrdenImpresion o = cell.getValue();
            String tipo = (o instanceof Documento) ? "Documento" : (o instanceof Afiche) ? "Afiche" : "Otro";
            return new SimpleStringProperty(tipo);
        });
        colCliente.setCellValueFactory(cell -> {
            if (cell.getValue().getCliente() != null) {
                return new SimpleStringProperty(cell.getValue().getCliente().toString());
            }
            return new SimpleStringProperty("Sin cliente");
        });
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado()));
        colValorTotal.setCellValueFactory(cell ->
                new SimpleStringProperty(formatoClp.format(cell.getValue().calcularValor()))
        );
    }

    private void configurarFiltroEnTiempoReal() {
        listaFiltrada = new FilteredList<>(listaOrdenes, p -> true);

        txtBuscar.textProperty().addListener((observable, oldValue, newValue) -> {
            listaFiltrada.setPredicate(orden -> {
                if (newValue == null || newValue.trim().isEmpty()) {
                    return true;
                }
                String filtro = newValue.trim().toLowerCase();
                boolean coincideCodigo = orden.getCodigo() != null &&
                        orden.getCodigo().toLowerCase().contains(filtro);
                boolean coincideCliente = orden.getCliente() != null &&
                        orden.getCliente().getNombre().toLowerCase().contains(filtro);
                return coincideCodigo || coincideCliente;
            });
        });

        SortedList<OrdenImpresion> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tblOrdenes.comparatorProperty());
        tblOrdenes.setItems(listaOrdenada);
    }

    public void cargarDatosDesdeBD() {
        if (repository == null) return;
        try {
            listaOrdenes.setAll(repository.listarOrdenes());
            tblOrdenes.refresh();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar las órdenes desde MySQL:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleNuevaOrden() {
        abrirFormularioOrden(null);
    }

    @FXML
    private void handleEditarOrden() {
        OrdenImpresion seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una orden de la tabla para editar.");
            return;
        }
        if (!seleccionada.editableOEliminable()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operación no permitida (R1)",
                    "La orden " + seleccionada.getCodigo() + " está Finalizada y no puede editarse.");
            return;
        }
        abrirFormularioOrden(seleccionada);
    }

    @FXML
    private void handleAvanzarEstado() {
        OrdenImpresion seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una orden para avanzar su estado.");
            return;
        }
        try {
            repository.avanzarEstadoOrden(seleccionada);
            cargarDatosDesdeBD();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado actualizado",
                    "La orden " + seleccionada.getCodigo() + " pasó a estado: " + seleccionada.getEstado());
        } catch (IllegalStateException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Orden Finalizada (R1)", e.getMessage());
        } catch (PersistenciaException e) {
            cargarDatosDesdeBD(); // Revierte en vista si falló en BD
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Persistencia", e.getMessage());
        }
    }

    @FXML
    private void handleEliminarOrden() {
        OrdenImpresion seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una orden de la tabla para eliminar.");
            return;
        }
        if (!seleccionada.editableOEliminable()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operación no permitida (R1)",
                    "La orden " + seleccionada.getCodigo() + " está Finalizada y no puede eliminarse.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la orden " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro permanentemente de la base de datos.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada);
                cargarDatosDesdeBD();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Orden eliminada",
                        "La orden " + seleccionada.getCodigo() + " fue eliminada correctamente.");
            } catch (PersistenciaException | IllegalStateException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormularioOrden(OrdenImpresion ordenAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/duoc/ecoprint/OrdenFormView.fxml"));
            Parent root = loader.load();

            OrdenFormController formController = loader.getController();
            formController.inicializarDatos(repository, ordenAEditar, this::cargarDatosDesdeBD);

            Stage modalStage = new Stage();
            modalStage.setTitle(ordenAEditar == null ? "EcoPrint - Nueva Orden" : "EcoPrint - Editar Orden " + ordenAEditar.getCodigo());
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(btnNuevaOrden.getScene().getWindow());
            modalStage.setScene(new Scene(root));
            modalStage.setResizable(false);
            modalStage.showAndWait();

        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz",
                    "No se pudo abrir el formulario de orden:\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}