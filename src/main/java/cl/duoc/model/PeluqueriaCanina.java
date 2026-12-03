package cl.duoc.model;

import java.util.Arrays;
import java.util.List;

public class PeluqueriaCanina extends AtencionVeterinaria {
    public static final List<String> CORTES_VALIDOS = Arrays.asList("Baño Sanitario", "Corte Completo", "Deslanado");
    public static final List<String> PELAJES_VALIDOS = Arrays.asList("Corto", "Mediano", "Largo");

    private String tipoCorte;
    private String largoPelaje;

    public PeluqueriaCanina(String codigo, String nombreMascota, String especie, double pesoKg,
                            EstadoAtencion estado, Propietario propietario,
                            String tipoCorte, String largoPelaje) throws ValidacionNegocioException {
        super(codigo, nombreMascota, especie, pesoKg, estado, propietario);
        setTipoCorte(tipoCorte);
        setLargoPelaje(largoPelaje);
    }

    public PeluqueriaCanina(String codigo, String nombreMascota, String especie, double pesoKg,
                            Propietario propietario, String tipoCorte, String largoPelaje)
            throws ValidacionNegocioException {
        super(codigo, nombreMascota, especie, pesoKg, propietario);
        setTipoCorte(tipoCorte);
        setLargoPelaje(largoPelaje);
    }

    @Override
    public int calcularCostoTotal() {
        int costo = 15000;
        if ("Largo".equals(largoPelaje)) {
            costo += 5000;
        }
        if (getPesoKg() > 20.0) {
            costo += 4000;
        }
        return costo;
    }

    @Override
    public String getTipoNombre() {
        return "Peluquería Canina";
    }

    public String getTipoCorte() {
        return tipoCorte;
    }

    public void setTipoCorte(String tipoCorte) throws ValidacionNegocioException {
        if (tipoCorte == null || !CORTES_VALIDOS.contains(tipoCorte)) {
            throw new ValidacionNegocioException("El tipo de corte debe ser Baño Sanitario, Corte Completo o Deslanado.");
        }
        this.tipoCorte = tipoCorte;
    }

    public String getLargoPelaje() {
        return largoPelaje;
    }

    public void setLargoPelaje(String largoPelaje) throws ValidacionNegocioException {
        if (largoPelaje == null || !PELAJES_VALIDOS.contains(largoPelaje)) {
            throw new ValidacionNegocioException("El largo de pelaje debe ser Corto, Mediano o Largo.");
        }
        this.largoPelaje = largoPelaje;
    }

    @Override
    public String generarDetalleBoleta() {
        return super.generarDetalleBoleta() +
               String.format(" | [Peluquería: %s - Pelaje %s]", tipoCorte, largoPelaje);
    }
}
