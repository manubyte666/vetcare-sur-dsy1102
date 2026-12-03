package cl.duoc.controller;

import cl.duoc.model.AtencionVeterinaria;
import cl.duoc.model.ValidacionNegocioException;
import cl.duoc.repository.AtencionRepository;
import javafx.beans.property.SimpleStringProperty;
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
import java.sql.SQLException;
import java.util.Optional;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<AtencionVeterinaria> tablaAtenciones;
    @FXML private TableColumn<AtencionVeterinaria, String> colCodigo;
    @FXML private TableColumn<AtencionVeterinaria, String> colTipo;
    @FXML private TableColumn<AtencionVeterinaria, String> colMascota;
    @FXML private TableColumn<AtencionVeterinaria, String> colPropietario;
    @FXML private TableColumn<AtencionVeterinaria, String> colEstado;
    @FXML private TableColumn<AtencionVeterinaria, String> colCosto;
    @FXML private Label lblResumen;

    private AtencionRepository repository;
    private FilteredList<AtencionVeterinaria> listaFiltrada;

    @FXML
    public void initialize() {
        cmbFiltroTipo.getItems().addAll("Todos", "Consulta Médica", "Peluquería Canina");
        cmbFiltroTipo.setValue("Todos");

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoNombre()));
        colMascota.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getNombreMascota() + " (" + c.getValue().getEspecie() + ")"
        ));
        colPropietario.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getPropietario().getRut() + " - " + c.getValue().getPropietario().getNombreCompleto()
        ));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(
            String.format("$%,d", c.getValue().calcularCostoTotal())
        ));
    }

    public void inicializarConRepositorio(AtencionRepository repository) {
        this.repository = repository;
        try {
            repository.cargarDesdeBD();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión",
                "No se pudo conectar con MySQL (vetcare_db). Verifica que el servidor esté activo.\nDetalle: " + e.getMessage());
        }

        listaFiltrada = new FilteredList<>(repository.getAtencionesObservables(), p -> true);

        // RF3 + Variante I3: Búsqueda en tiempo real combinada con filtro por tipo
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        SortedList<AtencionVeterinaria> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tablaAtenciones.comparatorProperty());
        tablaAtenciones.setItems(listaOrdenada);

        actualizarResumen();
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(atencion -> {
            boolean coincideTipo = "Todos".equals(tipoSeleccionado) ||
                                   atencion.getTipoNombre().equals(tipoSeleccionado);

            boolean coincideTexto = texto.isEmpty() ||
                atencion.getCodigo().toLowerCase().contains(texto) ||
                atencion.getPropietario().getRut().toLowerCase().contains(texto) ||
                atencion.getPropietario().getNombreCompleto().toLowerCase().contains(texto) ||
                atencion.getNombreMascota().toLowerCase().contains(texto);

            return coincideTipo && coincideTexto;
        });
        actualizarResumen();
    }

    private void actualizarResumen() {
        if (listaFiltrada != null) {
            lblResumen.setText("Mostrando " + listaFiltrada.size() + " de " +
                               repository.getAtencionesObservables().size() + " atenciones registradas.");
        }
    }

    @FXML
    private void handleNuevaAtencion() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditarAtencion() {
        AtencionVeterinaria seleccionada = tablaAtenciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una atención de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void handleEliminarAtencion() {
        AtencionVeterinaria seleccionada = tablaAtenciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una atención de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar atención " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Mascota: " + seleccionada.getNombreMascota() + " | Propietario: " + seleccionada.getPropietario().getNombreCompleto());

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminar(seleccionada);
                aplicarFiltros();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", "La atención fue eliminada correctamente.");
            } catch (ValidacionNegocioException | SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void handleVerBoleta() {
        AtencionVeterinaria seleccionada = tablaAtenciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una atención para ver su detalle.");
            return;
        }
        mostrarAlerta(Alert.AlertType.INFORMATION, "Detalle Facturable", seleccionada.generarDetalleBoleta());
    }

    private void abrirFormulario(AtencionVeterinaria atencionEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/view/FormularioAtencion.fxml"));
            Parent root = loader.load();

            FormularioController formController = loader.getController();
            formController.inicializarDatos(repository, atencionEditar);

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setTitle(atencionEditar == null ? "Registrar Nueva Atención" : "Editar Atención " + atencionEditar.getCodigo());
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/css/estilos.css").toExternalForm());
            modal.setScene(scene);
            modal.showAndWait();

            aplicarFiltros();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
