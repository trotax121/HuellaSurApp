package cl.duoc.huellasur.model;

public enum EstadoAtencion {
    INGRESADA("Ingresada"),
    EN_ATENCION("En atención"),
    FINALIZADA("Finalizada"),
    RETIRADA("Retirada");

    private final String etiqueta;

    EstadoAtencion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static EstadoAtencion desdeEtiqueta(String texto) {
        for (EstadoAtencion e : values()) {
            if (e.etiqueta.equalsIgnoreCase(texto) || e.name().equalsIgnoreCase(texto)) {
                return e;
            }
        }
        return INGRESADA;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
