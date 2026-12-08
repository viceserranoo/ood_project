package com.duoc.ecoprint.controller;

import com.duoc.ecoprint.dao.PersistenciaException;
import com.duoc.ecoprint.model.Afiche;
import com.duoc.ecoprint.model.Cliente;
import com.duoc.ecoprint.model.Documento;
import com.duoc.ecoprint.model.OrdenImpresion;
import com.duoc.ecoprint.repository.EcoprintRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class OrdenFormController {

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtClienteCodigo;
    @FXML private TextField txtClienteNombre;
    @FXML private TextField txtClienteCorreo;

    @FXML private TextField txtCodigoOrden;
    @FXML private TextArea txtDescripcion;
    @FXML private Spinner<Integer> spnCopias;
    @FXML private RadioButton rbDocumento;
    @FXML private RadioButton rbAfiche;
    @FXML private ToggleGroup tgTipoTrabajo;

    @FXML private VBox panelDocumento;
    @FXML private Spinner<Integer> spnPaginas;
    @FXML private ComboBox<String> cmbModalidadColor;

    @FXML private VBox panelAfiche;
    @FXML private ComboBox<String> cmbTamano;
    @FXML private ComboBox<String> cmbAcabado;

    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    private EcoprintRepository repository;
    private OrdenImpresion ordenEnEdicion;
    private Runnable onGuardadoExitoso;

    @FXML
    public void initialize() {
        spnCopias.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
        spnPaginas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 500, 1));

        cmbModalidadColor.setItems(FXCollections.observableArrayList("Blanco y negro", "Color"));
        cmbModalidadColor.getSelectionModel().selectFirst();

        cmbTamano.setItems(FXCollections.observableArrayList("A3", "A2"));
        cmbTamano.getSelectionModel().selectFirst();

        cmbAcabado.setItems(FXCollections.observableArrayList("Mate", "Brillante"));
        cmbAcabado.getSelectionModel().selectFirst();

        tgTipoTrabajo.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            boolean esDocumento = (newVal == rbDocumento);
            panelDocumento.setVisible(esDocumento);
            panelDocumento.setManaged(esDocumento);
            panelDocumento.setDisable(!esDocumento);

            panelAfiche.setVisible(!esDocumento);
            panelAfiche.setManaged(!esDocumento);
            panelAfiche.setDisable(esDocumento);
        });

        cmbCliente.valueProperty().addListener((obs, oldCli, newCli) -> {
            boolean haySeleccionado = (newCli != null && newCli.getCodigo() != null && !newCli.getCodigo().isEmpty());
            txtClienteCodigo.setDisable(haySeleccionado);
            txtClienteNombre.setDisable(haySeleccionado);
            txtClienteCorreo.setDisable(haySeleccionado);
            if (haySeleccionado) {
                txtClienteCodigo.setText(newCli.getCodigo());
                txtClienteNombre.setText(newCli.getNombre());
                txtClienteCorreo.setText(newCli.getCorreo());
            } else {
                txtClienteCodigo.clear();
                txtClienteNombre.clear();
                txtClienteCorreo.clear();
            }
        });
    }

    public void inicializarDatos(EcoprintRepository repository, OrdenImpresion ordenEnEdicion, Runnable onGuardadoExitoso) {
        this.repository = repository;
        this.ordenEnEdicion = ordenEnEdicion;
        this.onGuardadoExitoso = onGuardadoExitoso;

        cargarClientesEnCombo();

        if (ordenEnEdicion != null) {
            txtCodigoOrden.setText(ordenEnEdicion.getCodigo());
            txtCodigoOrden.setDisable(true);
            txtDescripcion.setText(ordenEnEdicion.getDescripcion());
            spnCopias.getValueFactory().setValue(ordenEnEdicion.getCantidadCopias());

            if (ordenEnEdicion.getCliente() != null) {
                cmbCliente.getSelectionModel().select(ordenEnEdicion.getCliente());
            }

            if (ordenEnEdicion instanceof Documento doc) {
                rbDocumento.setSelected(true);
                spnPaginas.getValueFactory().setValue(doc.getNumeroPaginas());
                cmbModalidadColor.setValue(doc.isColor() ? "Color" : "Blanco y negro");
            } else if (ordenEnEdicion instanceof Afiche afiche) {
                rbAfiche.setSelected(true);
                cmbTamano.setValue(afiche.getTamano());
                cmbAcabado.setValue(afiche.isBrillante() ? "Brillante" : "Mate");
            }
        }
    }

    private void cargarClientesEnCombo() {
        try {
            List<Cliente> clientes = repository.listarClientes();
            Cliente opcionNuevo = new Cliente("", "-- Registrar Nuevo Cliente --", "");
            cmbCliente.getItems().clear();
            cmbCliente.getItems().add(opcionNuevo);
            cmbCliente.getItems().addAll(clientes);
            cmbCliente.getSelectionModel().selectFirst();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar clientes", e.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            Cliente clienteSeleccionado = cmbCliente.getValue();
            Cliente clienteFinal;
            boolean esClienteNuevo = (clienteSeleccionado == null || clienteSeleccionado.getCodigo().isEmpty());

            if (esClienteNuevo) {
                String codCli = txtClienteCodigo.getText().trim().toUpperCase();
                String nomCli = txtClienteNombre.getText().trim();
                String corCli = txtClienteCorreo.getText().trim();

                if (!codCli.matches("^CLI-\\d{4}$")) {
                    throw new IllegalArgumentException("El código del cliente debe tener el formato CLI-0001.");
                }
                if (nomCli.isEmpty()) {
                    throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
                }
                if (!corCli.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
                    throw new IllegalArgumentException("El correo del cliente no tiene un formato válido.");
                }

                clienteFinal = new Cliente(codCli, nomCli, corCli);
                repository.registrarCliente(clienteFinal);
            } else {
                clienteFinal = clienteSeleccionado;
            }

            String codOrden = txtCodigoOrden.getText().trim().toUpperCase();
            if (!codOrden.matches("^IMP-\\d{4}$")) {
                throw new IllegalArgumentException("El código de la orden debe tener el formato IMP-0001.");
            }

            String descripcion = txtDescripcion.getText().trim();
            if (descripcion.isEmpty()) {
                throw new IllegalArgumentException("La descripción del trabajo no puede estar vacía.");
            }

            int copias = validarEnteroSpinner(spnCopias, 1, 100, "La cantidad de copias debe estar entre 1 y 100.");
            String estadoActual = (ordenEnEdicion != null) ? ordenEnEdicion.getEstado() : "Pendiente";

            OrdenImpresion orden;
            if (rbDocumento.isSelected()) {
                int paginas = validarEnteroSpinner(spnPaginas, 1, 500, "El número de páginas debe estar entre 1 y 500.");
                String modalidad = cmbModalidadColor.getValue();
                if (modalidad == null) {
                    throw new IllegalArgumentException("Debe seleccionar una modalidad de impresión.");
                }
                boolean esColor = "Color".equalsIgnoreCase(modalidad);
                orden = new Documento(codOrden, descripcion, copias, estadoActual, clienteFinal, paginas, esColor);
            } else {
                String tamano = cmbTamano.getValue();
                String acabado = cmbAcabado.getValue();
                if (tamano == null || acabado == null) {
                    throw new IllegalArgumentException("Debe seleccionar tamaño y acabado para el afiche.");
                }
                boolean esBrillante = "Brillante".equalsIgnoreCase(acabado);
                orden = new Afiche(codOrden, descripcion, copias, estadoActual, clienteFinal, tamano, esBrillante);
            }

            if (ordenEnEdicion == null) {
                repository.registrarOrden(orden);
            } else {
                repository.editarOrden(orden);
            }

            if (onGuardadoExitoso != null) {
                onGuardadoExitoso.run();
            }
            cerrarVentana();

        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de datos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private int validarEnteroSpinner(Spinner<Integer> spinner, int min, int max, String mensajeError) {
        try {
            int valor = Integer.parseInt(spinner.getEditor().getText().trim());
            if (valor < min || valor > max) {
                throw new IllegalArgumentException(mensajeError);
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}