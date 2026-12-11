package cl.duoc.huellasur.model;

import cl.duoc.huellasur.exception.ValidacionException;
import cl.duoc.huellasur.util.ValidadorUtil;

public class AtencionCanina extends AtencionVeterinaria {
    private String tamanoRaza;
    private boolean requiereSedacion;

    public AtencionCanina(String codigoFicha, String motivoConsulta, double pesoKg, int edadAnios,
                          EstadoAtencion estado, Tutor tutor, String tamanoRaza, boolean requiereSedacion)
            throws ValidacionException {
        super(codigoFicha, motivoConsulta, pesoKg, edadAnios, estado, tutor);
        setTamanoRaza(tamanoRaza);
        this.requiereSedacion = requiereSedacion;
    }

    public String getTamanoRaza() {
        return tamanoRaza;
    }

    public void setTamanoRaza(String tamanoRaza) throws ValidacionException {
        ValidadorUtil.validarTextoNoVacio(tamanoRaza, "Tamaño de raza");
        this.tamanoRaza = tamanoRaza;
    }

    public boolean isRequiereSedacion() {
        return requiereSedacion;
    }

    public void setRequiereSedacion(boolean requiereSedacion) {
        this.requiereSedacion = requiereSedacion;
    }

    @Override
    public String getTipoEspecie() {
        return "CANINA";
    }

    @Override
    public double calcularCostoTotal() {
        double recargoRaza = switch (tamanoRaza) {
            case "Mediano" -> 5000.0;
            case "Grande" -> 10000.0;
            default -> 0.0;
        };
        double recargoSedacion = requiereSedacion ? 18000.0 : 0.0;
        return TARIFA_BASE + recargoRaza + recargoSedacion;
    }

    @Override
    public String obtenerDetalleCobro() {
        return String.format("Base $%.0f + Raza %s + Sedación(%s) = $%.0f",
                TARIFA_BASE, tamanoRaza, requiereSedacion ? "Sí" : "No", calcularCostoTotal());
    }

    @Override
    public String getResumenClinico() {
        return "Raza: " + tamanoRaza + " | Sedación: " + (requiereSedacion ? "Sí" : "No");
    }
}
