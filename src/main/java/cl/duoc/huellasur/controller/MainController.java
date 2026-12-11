package cl.duoc.huellasur.controller;

import cl.duoc.huellasur.exception.PersistenciaException;
import cl.duoc.huellasur.exception.ValidacionException;
import cl.duoc.huellasur.model.*;
import cl.duoc.huellasur.repository.AtencionRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtCodigoFicha;
    @FXML private TextField txtMotivo;
    @FXML private TextField txtPeso;
    @FXML private TextField txtEdad;
    @FXML private ComboBox<EstadoAtencion> cmbEstado;
    @FXML private ComboBox<String> cmbTipoAtencion;

    @FXML private TextField txtRutTutor;
    @FXML private TextField txtNombreTutor;
    @FXML private TextField txtTelefonoTutor;

    @FXML private VBox boxCanina;
    @FXML private ComboBox<String> cmbTamanoRaza;
    @FXML private CheckBox chkSedacion;

    @FXML private VBox boxFelina;
    @FXML private ComboBox<String> cmbEstiloVida;
    @FXML private ComboBox<String> cmbTemperamento;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Label lblTotalRegistros;
    @FXML private Label lblTotalIngresos;

    @FXML private TableView<AtencionVeterinaria> tblAtenciones;
    @FXML private TableColumn<AtencionVeterinaria, String> colCodigo;
    @FXML private TableColumn<AtencionVeterinaria, String> colTipo;
    @FXML private TableColumn<AtencionVeterinaria, String> colTutor;
    @FXML private TableColumn<AtencionVeterinaria, String> colMotivo;
    @FXML private TableColumn<AtencionVeterinaria, String> colDetalle;
    @FXML private TableColumn<AtencionVeterinaria, String> colEstado;
    @FXML private TableColumn<AtencionVeterinaria, String> colCosto;

    private final AtencionRepository repository = new AtencionRepository();
    private final ObservableList<AtencionVeterinaria> observableAtenciones = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTabla();
        configurarSeleccionTabla();
        cargarDatosDesdeBD();
    }

    private void configurarCombos() {
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoAtencion.values()));
        cmbEstado.setValue(EstadoAtencion.INGRESADA);

        cmbTipoAtencion.setItems(FXCollections.observableArrayList("CANINA", "FELINA"));
        cmbTipoAtencion.setValue("CANINA");
        cmbTipoAtencion.setOnAction(e -> actualizarPanelEspecie());

        cmbTamanoRaza.setItems(FXCollections.observableArrayList("Pequeño", "Mediano", "Grande"));
        cmbTamanoRaza.setValue("Mediano");

        cmbEstiloVida.setItems(FXCollections.observableArrayList("Indoor", "Outdoor"));
        cmbEstiloVida.setValue("Indoor");

        cmbTemperamento.setItems(FXCollections.observableArrayList("Dócil", "Nervioso", "Agresivo"));
        cmbTemperamento.setValue("Dócil");

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("TODOS", "CANINA", "FELINA"));
        cmbFiltroTipo.setValue("TODOS");
        cmbFiltroTipo.setOnAction(e -> aplicarFiltros());
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        actualizarPanelEspecie();
    }

    private void actualizarPanelEspecie() {
        boolean esCanina = "CANINA".equals(cmbTipoAtencion.getValue());
        boxCanina.setVisible(esCanina);
        boxCanina.setManaged(esCanina);
        boxFelina.setVisible(!esCanina);
        boxFelina.setManaged(!esCanina);
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigoFicha()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoEspecie()));
        colTutor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTutor().toString()));
        colMotivo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMotivoConsulta()));
        colDetalle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getResumenClinico()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getEtiqueta()));
        colCosto.setCellValueFactory(d -> new SimpleStringProperty(String.format("$%,.0f", d.getValue().calcularCostoTotal())));

        tblAtenciones.setItems(observableAtenciones);
    }

    private void configurarSeleccionTabla() {
        tblAtenciones.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, sel) -> {
            if (sel != null) {
                txtCodigoFicha.setText(sel.getCodigoFicha());
                txtCodigoFicha.setDisable(true);
                txtMotivo.setText(sel.getMotivoConsulta());
                txtPeso.setText(String.valueOf(sel.getPesoKg()));
                txtEdad.setText(String.valueOf(sel.getEdadAnios()));
                cmbEstado.setValue(sel.getEstado());

                txtRutTutor.setText(sel.getTutor().getRut());
                txtRutTutor.setDisable(true);
                txtNombreTutor.setText(sel.getTutor().getNombreCompleto());
                txtTelefonoTutor.setText(sel.getTutor().getTelefono());

                cmbTipoAtencion.setValue(sel.getTipoEspecie());
                cmbTipoAtencion.setDisable(true);
                actualizarPanelEspecie();

                if (sel instanceof AtencionCanina canina) {
                    cmbTamanoRaza.setValue(canina.getTamanoRaza());
                    chkSedacion.setSelected(canina.isRequiereSedacion());
                } else if (sel instanceof AtencionFelina felina) {
                    cmbEstiloVida.setValue(felina.getEstiloVida());
                    cmbTemperamento.setValue(felina.getTemperamento());
                }
            }
        });
    }

    private AtencionVeterinaria construirDesdeFormulario() throws ValidacionException {
        double peso;
        int edad;
        try {
            peso = Double.parseDouble(txtPeso.getText().trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new ValidacionException("El peso debe ser un número válido (ej: 12.5).");
        }
        try {
            edad = Integer.parseInt(txtEdad.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("La edad debe ser un número entero válido.");
        }

        Tutor tutor = new Tutor(
                txtRutTutor.getText().trim(),
                txtNombreTutor.getText().trim(),
                txtTelefonoTutor.getText().trim()
        );

        String codigo = txtCodigoFicha.getText().trim();
        String motivo = txtMotivo.getText().trim();
        EstadoAtencion estado = cmbEstado.getValue();

        if ("CANINA".equals(cmbTipoAtencion.getValue())) {
            return new AtencionCanina(
                    codigo, motivo, peso, edad, estado, tutor,
                    cmbTamanoRaza.getValue(),
                    chkSedacion.isSelected()
            );
        } else {
            return new AtencionFelina(
                    codigo, motivo, peso, edad, estado, tutor,
                    cmbEstiloVida.getValue(),
                    cmbTemperamento.getValue()
            );
        }
    }

    @FXML
    public void onRegistrar() {
        try {
            AtencionVeterinaria nueva = construirDesdeFormulario();
            repository.registrar(nueva);
            refrescarVista();
            onLimpiar();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Registro Exitoso",
                    "Atención " + nueva.getCodigoFicha() + " guardada.\n" + nueva.obtenerDetalleCobro());
        } catch (ValidacionException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Registrar", e.getMessage());
        }
    }

    @FXML
    public void onActualizar() {
        if (tblAtenciones.getSelectionModel().getSelectedItem() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección Requerida", "Seleccione una atención de la tabla para actualizar.");
            return;
        }
        try {
            AtencionVeterinaria actualizada = construirDesdeFormulario();
            repository.modificar(actualizada);
            refrescarVista();
            onLimpiar();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización Exitosa",
                    "Ficha " + actualizada.getCodigoFicha() + " actualizada correctamente.");
        } catch (ValidacionException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Actualizar", e.getMessage());
        }
    }

    @FXML
    public void onEliminar() {
        AtencionVeterinaria seleccionada = tblAtenciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección Requerida", "Seleccione una atención de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar ficha " + seleccionada.getCodigoFicha() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro permanentemente de la base de datos.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminar(seleccionada.getCodigoFicha());
                refrescarVista();
                onLimpiar();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminada", "Registro eliminado correctamente.");
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar", e.getMessage());
            }
        }
    }

    @FXML
    public void onLimpiar() {
        txtCodigoFicha.clear();
        txtCodigoFicha.setDisable(false);
        txtMotivo.clear();
        txtPeso.clear();
        txtEdad.clear();
        cmbEstado.setValue(EstadoAtencion.INGRESADA);

        txtRutTutor.clear();
        txtRutTutor.setDisable(false);
        txtNombreTutor.clear();
        txtTelefonoTutor.clear();

        cmbTipoAtencion.setValue("CANINA");
        cmbTipoAtencion.setDisable(false);
        cmbTamanoRaza.setValue("Mediano");
        chkSedacion.setSelected(false);
        cmbEstiloVida.setValue("Indoor");
        cmbTemperamento.setValue("Dócil");
        actualizarPanelEspecie();

        tblAtenciones.getSelectionModel().clearSelection();
    }

    @FXML
    public void onRecargarBD() {
        cargarDatosDesdeBD();
    }

    private void cargarDatosDesdeBD() {
        try {
            repository.sincronizarDesdeBD();
            refrescarVista();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión MySQL", e.getMessage());
        }
    }

    private void aplicarFiltros() {
        List<AtencionVeterinaria> filtradas = repository.filtrar(
                txtBuscar.getText(),
                cmbFiltroTipo.getValue(),
                null
        );
        observableAtenciones.setAll(filtradas);
    }

    private void refrescarVista() {
        aplicarFiltros();
        lblTotalRegistros.setText("Total fichas: " + repository.obtenerTodas().size());
        lblTotalIngresos.setText(String.format("Total estimado: $%,.0f", repository.calcularTotalRecaudado()));
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
