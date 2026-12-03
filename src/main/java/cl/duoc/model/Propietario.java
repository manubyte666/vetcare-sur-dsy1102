package cl.duoc.model;

public class Propietario {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Propietario() {
    }

    public Propietario(String rut, String nombreCompleto, String telefono) throws ValidacionNegocioException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws ValidacionNegocioException {
        if (rut == null || !rut.trim().matches("^\\d{7,8}-[0-9kK]$")) {
            throw new ValidacionNegocioException("El RUT del propietario debe tener formato válido (ej. 18456123-9).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionNegocioException {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new ValidacionNegocioException("El nombre del propietario es obligatorio (mínimo 3 caracteres).");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionNegocioException {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new ValidacionNegocioException("El teléfono del propietario debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}
