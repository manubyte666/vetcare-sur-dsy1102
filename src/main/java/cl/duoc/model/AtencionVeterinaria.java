package cl.duoc.model;

import java.util.Arrays;
import java.util.List;

public abstract class AtencionVeterinaria implements Facturable {
    public static final List<String> ESPECIES_VALIDAS = Arrays.asList("Perro", "Gato", "Exótico");

    private String codigo;
    private String nombreMascota;
    private String especie;
    private double pesoKg;
    private EstadoAtencion estado;
    private Propietario propietario;

    public AtencionVeterinaria(String codigo, String nombreMascota, String especie,
                               double pesoKg, EstadoAtencion estado, Propietario propietario)
            throws ValidacionNegocioException {
        setCodigo(codigo);
        setNombreMascota(nombreMascota);
        setEspecie(especie);
        setPesoKg(pesoKg);
        setEstado(estado);
        setPropietario(propietario);
    }

    // Sobrecarga de constructor: inicia automáticamente en estado INGRESADA (C6)
    public AtencionVeterinaria(String codigo, String nombreMascota, String especie,
                               double pesoKg, Propietario propietario)
            throws ValidacionNegocioException {
        this(codigo, nombreMascota, especie, pesoKg, EstadoAtencion.INGRESADA, propietario);
    }

    public abstract int calcularCostoTotal();

    public abstract String getTipoNombre();

    public String getCodigo() {
        return codigo;
    }

    private void setCodigo(String codigo) throws ValidacionNegocioException {
        if (codigo == null || !codigo.trim().matches("^VET-\\d{4}$")) {
            throw new ValidacionNegocioException("El código debe respetar el formato VET-XXXX (ej. VET-1001).");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getNombreMascota() {
        return nombreMascota;
    }

    public void setNombreMascota(String nombreMascota) throws ValidacionNegocioException {
        if (nombreMascota == null || nombreMascota.trim().isEmpty()) {
            throw new ValidacionNegocioException("El nombre de la mascota es obligatorio.");
        }
        this.nombreMascota = nombreMascota.trim();
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) throws ValidacionNegocioException {
        if (especie == null || !ESPECIES_VALIDAS.contains(especie)) {
            throw new ValidacionNegocioException("La especie debe ser Perro, Gato o Exótico.");
        }
        this.especie = especie;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) throws ValidacionNegocioException {
        if (pesoKg < 0.1 || pesoKg > 120.0) {
            throw new ValidacionNegocioException("El peso debe estar entre 0.1 kg y 120.0 kg.");
        }
        this.pesoKg = pesoKg;
    }

    public EstadoAtencion getEstado() {
        return estado;
    }

    public void setEstado(EstadoAtencion estado) throws ValidacionNegocioException {
        if (estado == null) {
            throw new ValidacionNegocioException("El estado de la atención es obligatorio.");
        }
        this.estado = estado;
    }

    // Regla R1: validación de avance secuencial de estado
    public void avanzarEstadoA(EstadoAtencion nuevoEstado) throws ValidacionNegocioException {
        if (this.estado == EstadoAtencion.ENTREGADA) {
            throw new ValidacionNegocioException("Una atención Entregada no puede modificar su estado (Regla R1).");
        }
        if (!this.estado.puedeAvanzarA(nuevoEstado)) {
            EstadoAtencion siguiente = this.estado.siguienteEstado();
            throw new ValidacionNegocioException(
                "Transición inválida (Regla R1). Desde '" + this.estado.getEtiqueta() +
                "' solo puede avanzar a '" + (siguiente != null ? siguiente.getEtiqueta() : "Ninguno") + "'."
            );
        }
        this.estado = nuevoEstado;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    public void setPropietario(Propietario propietario) throws ValidacionNegocioException {
        if (propietario == null) {
            throw new ValidacionNegocioException("Debe asociar un propietario válido a la atención.");
        }
        this.propietario = propietario;
    }

    @Override
    public String generarDetalleBoleta() {
        return String.format("Código: %s | Mascota: %s (%s) | Propietario: %s | Estado: %s | Total: $%,d",
                codigo, nombreMascota, especie, propietario.getNombreCompleto(),
                estado.getEtiqueta(), calcularCostoTotal());
    }
}
