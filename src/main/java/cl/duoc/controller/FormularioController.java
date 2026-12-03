package cl.duoc.controller;

import cl.duoc.model.*;
import cl.duoc.repository.AtencionRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class FormularioController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtNombreMascota;
    @FXML private ComboBox<String> cmbEspecie;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<EstadoAtencion> cmbEstado;

    // Propietario
    @FXML private ComboBox<Propietario> cmbPropietarioExistente;
    @FXML private TextField txtRutPropietario;
    @FXML private TextField txtNombrePropietario;
    @FXML private TextField txtTelefonoPropietario;

    // Paneles dinámicos por tipo (RF6)
    @FXML private VBox paneConsulta;
    @FXML private CheckBox chkUrgencia;
    @FXML private ComboBox<String> cmbEspecialidad;

    @FXML private VBox panePeluqueria;
    @FXML private ComboBox<String> cmbTipoCorte;
    @FXML private ComboBox<String> cmbLargoPelaje;

    private AtencionRepository repository;
    private AtencionVeterinaria atencionOriginal;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Consulta Médica", "Peluquería Canina");
        cmbEspecie.getItems().addAll(AtencionVeterinaria.ESPECIES_VALIDAS);
        cmbEstado.getItems().addAll(EstadoAtencion.values());
        cmbEspecialidad.getItems().addAll(ConsultaMedica.ESPECIALIDADES_VALIDAS);
        cmbTipoCorte.getItems().addAll(PeluqueriaCanina.CORTES_VALIDOS);
        cmbLargoPelaje.getItems().addAll(PeluqueriaCanina.PELAJES_VALIDOS);

        // RF6: Habilitar solo los campos propios del tipo seleccionado
        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCamposPorTipo(newVal));

        // Autocompletar datos si selecciona un propietario ya registrado
        cmbPropietarioExistente.valueProperty().addListener((obs, oldVal, prop) -> {
            if (prop != null) {
                txtRutPropietario.setText(prop.getRut());
                txtNombrePropietario.setText(prop.getNombreCompleto());
                txtTelefonoPropietario.setText(prop.getTelefono());
            }
        });
    }

    public void inicializarDatos(AtencionRepository repository, AtencionVeterinaria atencionEditar) {
        this.repository = repository;
        this.atencionOriginal = atencionEditar;

        try {
            cmbPropietarioExistente.getItems().setAll(repository.obtenerPropietarios());
        } catch (SQLException e) {
            System.err.println("No se pudieron cargar propietarios: " + e.getMessage());
        }

        if (atencionEditar == null) {
            lblTituloFormulario.setText("Nueva Atención Veterinaria");
            cmbTipo.setValue("Consulta Médica");
            cmbEspecie.setValue("Perro");
            cmbEstado.setValue(EstadoAtencion.INGRESADA);
            cmbEstado.setDisable(true); // Se registra obligatoriamente en el primer estado (C6)
            cmbEspecialidad.setValue("General");
            cmbTipoCorte.setValue("Baño Sanitario");
            cmbLargoPelaje.setValue("Corto");
        } else {
            lblTituloFormulario.setText("Editar Atención: " + atencionEditar.getCodigo());
            txtCodigo.setText(atencionEditar.getCodigo());
            txtCodigo.setDisable(true); // Identificador no editable (RF4 / C5)

            txtNombreMascota.setText(atencionEditar.getNombreMascota());
            cmbEspecie.setValue(atencionEditar.getEspecie());
            txtPeso.setText(String.valueOf(atencionEditar.getPesoKg()));
            cmbEstado.setValue(atencionEditar.getEstado());
            cmbEstado.setDisable(false);

            Propietario p = atencionEditar.getPropietario();
            txtRutPropietario.setText(p.getRut());
            txtNombrePropietario.setText(p.getNombreCompleto());
            txtTelefonoPropietario.setText(p.getTelefono());

            if (atencionEditar instanceof ConsultaMedica) {
                ConsultaMedica cm = (ConsultaMedica) atencionEditar;
                cmbTipo.setValue("Consulta Médica");
                chkUrgencia.setSelected(cm.isEsUrgencia());
                cmbEspecialidad.setValue(cm.getEspecialidad());
            } else if (atencionEditar instanceof PeluqueriaCanina) {
                PeluqueriaCanina pc = (PeluqueriaCanina) atencionEditar;
                cmbTipo.setValue("Peluquería Canina");
                cmbTipoCorte.setValue(pc.getTipoCorte());
                cmbLargoPelaje.setValue(pc.getLargoPelaje());
            }
        }
        actualizarCamposPorTipo(cmbTipo.getValue());
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esConsulta = "Consulta Médica".equals(tipo);
        paneConsulta.setDisable(!esConsulta);
        paneConsulta.setVisible(esConsulta);
        paneConsulta.setManaged(esConsulta);

        panePeluqueria.setDisable(esConsulta);
        panePeluqueria.setVisible(!esConsulta);
        panePeluqueria.setManaged(!esConsulta);
    }

    @FXML
    private void handleGuardar() {
        try {
            double peso;
            try {
                peso = Double.parseDouble(txtPeso.getText().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                throw new ValidacionNegocioException("El peso debe ser un valor numérico válido (ej. 12.5).");
            }

            Propietario propietario = new Propietario(
                txtRutPropietario.getText(),
                txtNombrePropietario.getText(),
                txtTelefonoPropietario.getText()
            );

            String codigo = txtCodigo.getText();
            String mascota = txtNombreMascota.getText();
            String especie = cmbEspecie.getValue();
            EstadoAtencion estado = cmbEstado.getValue();

            AtencionVeterinaria atencionConstruida;
            if ("Consulta Médica".equals(cmbTipo.getValue())) {
                atencionConstruida = new ConsultaMedica(
                    codigo, mascota, especie, peso, estado, propietario,
                    chkUrgencia.isSelected(), cmbEspecialidad.getValue()
                );
            } else {
                atencionConstruida = new PeluqueriaCanina(
                    codigo, mascota, especie, peso, estado, propietario,
                    cmbTipoCorte.getValue(), cmbLargoPelaje.getValue()
                );
            }

            if (atencionOriginal == null) {
                repository.registrar(atencionConstruida);
            } else {
                repository.actualizar(atencionOriginal, atencionConstruida);
            }

            cerrarVentana();
        } catch (ValidacionNegocioException | SQLException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de Validación");
            alerta.setHeaderText("Corrige los siguientes datos:");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }
}
