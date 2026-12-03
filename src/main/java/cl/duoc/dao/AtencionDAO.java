package cl.duoc.dao;

import cl.duoc.model.AtencionVeterinaria;
import cl.duoc.model.Propietario;
import java.sql.SQLException;
import java.util.List;

public interface AtencionDAO {
    List<AtencionVeterinaria> listarTodas() throws SQLException;
    List<Propietario> listarPropietarios() throws SQLException;
    Propietario buscarPropietarioPorRut(String rut) throws SQLException;
    boolean existeCodigo(String codigo) throws SQLException;
    boolean insertar(AtencionVeterinaria atencion) throws SQLException;
    boolean actualizar(AtencionVeterinaria atencion) throws SQLException;
    boolean eliminar(String codigo) throws SQLException;
}
