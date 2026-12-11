package cl.duoc.huellasur.model;

import cl.duoc.huellasur.exception.ValidacionException;
import cl.duoc.huellasur.util.ValidadorUtil;

public class AtencionFelina extends AtencionVeterinaria {
    private String estiloVida;
    private String temperamento;

    public AtencionFelina(String codigoFicha, String motivoConsulta, double pesoKg, int edadAnios,
                          EstadoAtencion estado, Tutor tutor, String estiloVida, String temperamento)
            throws ValidacionException {
        super(codigoFicha, motivoConsulta, pesoKg, edadAnios, estado, tutor);
        setEstiloVida(estiloVida);
        setTemperamento(temperamento);
    }

    public String getEstiloVida() {
        return estiloVida;
    }

    public void setEstiloVida(String estiloVida) throws ValidacionException {
        ValidadorUtil.validarTextoNoVacio(estiloVida, "Estilo de vida");
        this.estiloVida = estiloVida;
    }

    public String getTemperamento() {
        return temperamento;
    }

    public void setTemperamento(String temperamento) throws ValidacionException {
        ValidadorUtil.validarTextoNoVacio(temperamento, "Temperamento");
        this.temperamento = temperamento;
    }

    @Override
    public String getTipoEspecie() {
        return "FELINA";
    }

    @Override
    public double calcularCostoTotal() {
        double recargoOutdoor = "Outdoor".equalsIgnoreCase(estiloVida) ? 4000.0 : 0.0;
        double recargoManejo = switch (temperamento) {
            case "Nervioso" -> 5000.0;
            case "Agresivo" -> 12000.0;
            default -> 0.0;
        };
        return TARIFA_BASE + recargoOutdoor + recargoManejo;
    }

    @Override
    public String obtenerDetalleCobro() {
        return String.format("Base $%.0f + %s + Manejo %s = $%.0f",
                TARIFA_BASE, estiloVida, temperamento, calcularCostoTotal());
    }

    @Override
    public String getResumenClinico() {
        return "Estilo: " + estiloVida + " | Temp.: " + temperamento;
    }
}
