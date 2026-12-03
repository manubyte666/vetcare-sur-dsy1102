package cl.duoc.model;

public enum EstadoAtencion {
    INGRESADA("Ingresada"),
    EN_ATENCION("En Atención"),
    FINALIZADA("Finalizada"),
    ENTREGADA("Entregada");

    private final String etiqueta;

    EstadoAtencion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoAtencion siguienteEstado() {
        switch (this) {
            case INGRESADA:
                return EN_ATENCION;
            case EN_ATENCION:
                return FINALIZADA;
            case FINALIZADA:
                return ENTREGADA;
            default:
                return null;
        }
    }

    public boolean puedeAvanzarA(EstadoAtencion destino) {
        if (destino == null) return false;
        if (this == destino) return true;
        return this.siguienteEstado() == destino;
    }

    public static EstadoAtencion desdeEtiqueta(String texto) {
        for (EstadoAtencion e : values()) {
            if (e.etiqueta.equalsIgnoreCase(texto)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
