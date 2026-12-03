package cl.duoc.repository;

import cl.duoc.dao.AtencionDAO;
import cl.duoc.model.AtencionVeterinaria;
import cl.duoc.model.EstadoAtencion;
import cl.duoc.model.Propietario;
import cl.duoc.model.ValidacionNegocioException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.SQLException;
import java.util.List;

public class AtencionRepository {
    private final AtencionDAO dao;
    private final ObservableList<AtencionVeterinaria> atencionesObservables;

    public AtencionRepository(AtencionDAO dao) {
        this.dao = dao;
        this.atencionesObservables = FXCollections.observableArrayList();
    }

    public ObservableList<AtencionVeterinaria> getAtencionesObservables() {
        return atencionesObservables;
    }

    public void cargarDesdeBD() throws SQLException {
        List<AtencionVeterinaria> datos = dao.listarTodas();
        atencionesObservables.setAll(datos);
    }

    public List<Propietario> obtenerPropietarios() throws SQLException {
        return dao.listarPropietarios();
    }

    public Propietario buscarPropietario(String rut) throws SQLException {
        return dao.buscarPropietarioPorRut(rut);
    }

    public void registrar(AtencionVeterinaria nueva) throws ValidacionNegocioException, SQLException {
        if (dao.existeCodigo(nueva.getCodigo())) {
            throw new ValidacionNegocioException("El código '" + nueva.getCodigo() + "' ya existe en el sistema.");
        }
        if (nueva.getEstado() != EstadoAtencion.INGRESADA) {
            throw new ValidacionNegocioException("Toda atención debe registrarse inicialmente en estado 'Ingresada'.");
        }
        if (dao.insertar(nueva)) {
            cargarDesdeBD();
        }
    }

    public void actualizar(AtencionVeterinaria existente, AtencionVeterinaria editada)
            throws ValidacionNegocioException, SQLException {
        // Regla R1: No editar si ya fue entregada
        if (existente.getEstado() == EstadoAtencion.ENTREGADA) {
            throw new ValidacionNegocioException("No es posible editar una atención en estado 'Entregada' (Regla R1).");
        }
        // Regla R1: Validar avance secuencial de estado
        if (!existente.getEstado().puedeAvanzarA(editada.getEstado())) {
            EstadoAtencion siguiente = existente.getEstado().siguienteEstado();
            throw new ValidacionNegocioException(
                "Cambio de estado inválido (Regla R1). Desde '" + existente.getEstado().getEtiqueta() +
                "' solo se permite mantenerlo o avanzar a '" +
                (siguiente != null ? siguiente.getEtiqueta() : "Ninguno") + "'."
            );
        }
        if (dao.actualizar(editada)) {
            cargarDesdeBD();
        }
    }

    public void eliminar(AtencionVeterinaria atencion) throws ValidacionNegocioException, SQLException {
        if (atencion == null) {
            throw new ValidacionNegocioException("Debe seleccionar una atención para eliminar.");
        }
        // Regla R1: No eliminar si está en el último estado
        if (atencion.getEstado() == EstadoAtencion.ENTREGADA) {
            throw new ValidacionNegocioException("No es posible eliminar una atención en estado 'Entregada' (Regla R1).");
        }
        if (dao.eliminar(atencion.getCodigo())) {
            cargarDesdeBD();
        }
    }
}
