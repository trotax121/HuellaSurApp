package cl.duoc.huellasur.model;

public interface ICalculableCosto {
    double TARIFA_BASE = 15000.0;
    double calcularCostoTotal();
    String obtenerDetalleCobro();
}
