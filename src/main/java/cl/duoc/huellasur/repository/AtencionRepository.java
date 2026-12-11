package cl.duoc.huellasur.repository;

import cl.duoc.huellasur.dao.AtencionDAO;
import cl.duoc.huellasur.exception.PersistenciaException;
import cl.duoc.huellasur.model.AtencionVeterinaria;
import cl.duoc.huellasur.model.EstadoAtencion;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AtencionRepository {
    private final List<AtencionVeterinaria> atenciones;
    private final AtencionDAO dao;

    public AtencionRepository() {
        this.atenciones = new ArrayList<>();
        this.dao = new AtencionDAO();
    }

    public void sincronizarDesdeBD() throws PersistenciaException {
        List<AtencionVeterinaria> desdeBD = dao.listarTodas();
        atenciones.clear();
        atenciones.addAll(desdeBD);
    }

    public void registrar(AtencionVeterinaria nueva) throws PersistenciaException {
        dao.guardar(nueva);
        atenciones.add(nueva);
    }

    public void modificar(AtencionVeterinaria actualizada) throws PersistenciaException {
        dao.actualizar(actualizada);
        sincronizarDesdeBD();
    }

    public void eliminar(String codigoFicha) throws PersistenciaException {
        dao.eliminar(codigoFicha);
        atenciones.removeIf(a -> a.getCodigoFicha().equalsIgnoreCase(codigoFicha));
    }

    public List<AtencionVeterinaria> obtenerTodas() {
        return new ArrayList<>(atenciones);
    }

    public List<AtencionVeterinaria> filtrar(String textoBusqueda, String tipoFiltro, EstadoAtencion estadoFiltro) {
        String query = (textoBusqueda == null) ? "" : textoBusqueda.trim().toLowerCase();
        return atenciones.stream()
                .filter(a -> query.isEmpty()
                        || a.getCodigoFicha().toLowerCase().contains(query)
                        || a.getTutor().getNombreCompleto().toLowerCase().contains(query)
                        || a.getTutor().getRut().toLowerCase().contains(query)
                        || a.getMotivoConsulta().toLowerCase().contains(query))
                .filter(a -> tipoFiltro == null || "TODOS".equalsIgnoreCase(tipoFiltro)
                        || a.getTipoEspecie().equalsIgnoreCase(tipoFiltro))
                .filter(a -> estadoFiltro == null || a.getEstado() == estadoFiltro)
                .collect(Collectors.toList());
    }

    public double calcularTotalRecaudado() {
        return atenciones.stream()
                .mapToDouble(AtencionVeterinaria::calcularCostoTotal)
                .sum();
    }
}
