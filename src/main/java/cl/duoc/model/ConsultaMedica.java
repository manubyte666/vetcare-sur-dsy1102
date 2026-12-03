package cl.duoc.model;

import java.util.Arrays;
import java.util.List;

public class ConsultaMedica extends AtencionVeterinaria {
    public static final List<String> ESPECIALIDADES_VALIDAS = Arrays.asList("General", "Dermatología", "Cardiología");

    private boolean esUrgencia;
    private String especialidad;

    public ConsultaMedica(String codigo, String nombreMascota, String especie, double pesoKg,
                          EstadoAtencion estado, Propietario propietario,
                          boolean esUrgencia, String especialidad) throws ValidacionNegocioException {
        super(codigo, nombreMascota, especie, pesoKg, estado, propietario);
        setEsUrgencia(esUrgencia);
        setEspecialidad(especialidad);
    }

    public ConsultaMedica(String codigo, String nombreMascota, String especie, double pesoKg,
                          Propietario propietario, boolean esUrgencia, String especialidad)
            throws ValidacionNegocioException {
        super(codigo, nombreMascota, especie, pesoKg, propietario);
        setEsUrgencia(esUrgencia);
        setEspecialidad(especialidad);
    }

    @Override
    public int calcularCostoTotal() {
        int costo = 20000;
        if (esUrgencia) {
            costo += 10000;
        }
        if ("Cardiología".equals(especialidad) || "Dermatología".equals(especialidad)) {
            costo += 8000;
        }
        return costo;
    }

    @Override
    public String getTipoNombre() {
        return "Consulta Médica";
    }

    public boolean isEsUrgencia() {
        return esUrgencia;
    }

    public void setEsUrgencia(boolean esUrgencia) {
        this.esUrgencia = esUrgencia;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) throws ValidacionNegocioException {
        if (especialidad == null || !ESPECIALIDADES_VALIDAS.contains(especialidad)) {
            throw new ValidacionNegocioException("La especialidad debe ser General, Dermatología o Cardiología.");
        }
        this.especialidad = especialidad;
    }

    @Override
    public String generarDetalleBoleta() {
        return super.generarDetalleBoleta() +
               String.format(" | [Consulta %s - Urgencia: %s]", especialidad, esUrgencia ? "Sí" : "No");
    }
}
