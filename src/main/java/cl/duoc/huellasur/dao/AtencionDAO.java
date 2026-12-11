package cl.duoc.huellasur.dao;

import cl.duoc.huellasur.exception.PersistenciaException;
import cl.duoc.huellasur.exception.ValidacionException;
import cl.duoc.huellasur.model.*;
import cl.duoc.huellasur.util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AtencionDAO {

    public void guardar(AtencionVeterinaria atencion) throws PersistenciaException {
        String sqlTutor = "INSERT INTO tutor (rut, nombre_completo, telefono) VALUES (?, ?, ?) " +
                          "ON DUPLICATE KEY UPDATE nombre_completo = VALUES(nombre_completo), telefono = VALUES(telefono)";
        String sqlBase = "INSERT INTO atencion_veterinaria (codigo_ficha, motivo_consulta, peso_kg, edad_anios, estado, tipo_atencion, rut_tutor) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlCanina = "INSERT INTO atencion_canina (codigo_ficha, tamano_raza, requiere_sedacion) VALUES (?, ?, ?)";
        String sqlFelina = "INSERT INTO atencion_felina (codigo_ficha, estilo_vida, temperamento) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psTutor = conn.prepareStatement(sqlTutor)) {
                    psTutor.setString(1, atencion.getTutor().getRut());
                    psTutor.setString(2, atencion.getTutor().getNombreCompleto());
                    psTutor.setString(3, atencion.getTutor().getTelefono());
                    psTutor.executeUpdate();
                }

                try (PreparedStatement psBase = conn.prepareStatement(sqlBase)) {
                    psBase.setString(1, atencion.getCodigoFicha());
                    psBase.setString(2, atencion.getMotivoConsulta());
                    psBase.setDouble(3, atencion.getPesoKg());
                    psBase.setInt(4, atencion.getEdadAnios());
                    psBase.setString(5, atencion.getEstado().getEtiqueta());
                    psBase.setString(6, atencion.getTipoEspecie());
                    psBase.setString(7, atencion.getTutor().getRut());
                    psBase.executeUpdate();
                }

                if (atencion instanceof AtencionCanina canina) {
                    try (PreparedStatement psCanina = conn.prepareStatement(sqlCanina)) {
                        psCanina.setString(1, canina.getCodigoFicha());
                        psCanina.setString(2, canina.getTamanoRaza());
                        psCanina.setBoolean(3, canina.isRequiereSedacion());
                        psCanina.executeUpdate();
                    }
                } else if (atencion instanceof AtencionFelina felina) {
                    try (PreparedStatement psFelina = conn.prepareStatement(sqlFelina)) {
                        psFelina.setString(1, felina.getCodigoFicha());
                        psFelina.setString(2, felina.getEstiloVida());
                        psFelina.setString(3, felina.getTemperamento());
                        psFelina.executeUpdate();
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                if (e.getErrorCode() == 1062) {
                    throw new PersistenciaException("Ya existe una atención registrada con el código " + atencion.getCodigoFicha(), e);
                }
                throw new PersistenciaException("Error al guardar la atención en la base de datos: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo conectar con MySQL. Verifique el servidor y ConexionDB.", e);
        }
    }

    public List<AtencionVeterinaria> listarTodas() throws PersistenciaException {
        List<AtencionVeterinaria> lista = new ArrayList<>();
        String sql = "SELECT a.codigo_ficha, a.motivo_consulta, a.peso_kg, a.edad_anios, a.estado, a.tipo_atencion, " +
                     "t.rut, t.nombre_completo, t.telefono, " +
                     "c.tamano_raza, c.requiere_sedacion, " +
                     "f.estilo_vida, f.temperamento " +
                     "FROM atencion_veterinaria a " +
                     "INNER JOIN tutor t ON a.rut_tutor = t.rut " +
                     "LEFT JOIN atencion_canina c ON a.codigo_ficha = c.codigo_ficha " +
                     "LEFT JOIN atencion_felina f ON a.codigo_ficha = f.codigo_ficha " +
                     "ORDER BY a.codigo_ficha ASC";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Tutor tutor = new Tutor(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );

                String codigo = rs.getString("codigo_ficha");
                String motivo = rs.getString("motivo_consulta");
                double peso = rs.getDouble("peso_kg");
                int edad = rs.getInt("edad_anios");
                EstadoAtencion estado = EstadoAtencion.desdeEtiqueta(rs.getString("estado"));
                String tipo = rs.getString("tipo_atencion");

                if ("CANINA".equalsIgnoreCase(tipo)) {
                    lista.add(new AtencionCanina(
                            codigo, motivo, peso, edad, estado, tutor,
                            rs.getString("tamano_raza"),
                            rs.getBoolean("requiere_sedacion")
                    ));
                } else {
                    lista.add(new AtencionFelina(
                            codigo, motivo, peso, edad, estado, tutor,
                            rs.getString("estilo_vida"),
                            rs.getString("temperamento")
                    ));
                }
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al consultar atenciones: " + e.getMessage(), e);
        }
        return lista;
    }

    public void actualizar(AtencionVeterinaria atencion) throws PersistenciaException {
        String sqlTutor = "UPDATE tutor SET nombre_completo = ?, telefono = ? WHERE rut = ?";
        String sqlBase = "UPDATE atencion_veterinaria SET motivo_consulta = ?, peso_kg = ?, edad_anios = ?, estado = ? WHERE codigo_ficha = ?";
        String sqlCanina = "UPDATE atencion_canina SET tamano_raza = ?, requiere_sedacion = ? WHERE codigo_ficha = ?";
        String sqlFelina = "UPDATE atencion_felina SET estilo_vida = ?, temperamento = ? WHERE codigo_ficha = ?";

        try (Connection conn = ConexionDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psTutor = conn.prepareStatement(sqlTutor)) {
                    psTutor.setString(1, atencion.getTutor().getNombreCompleto());
                    psTutor.setString(2, atencion.getTutor().getTelefono());
                    psTutor.setString(3, atencion.getTutor().getRut());
                    psTutor.executeUpdate();
                }

                try (PreparedStatement psBase = conn.prepareStatement(sqlBase)) {
                    psBase.setString(1, atencion.getMotivoConsulta());
                    psBase.setDouble(2, atencion.getPesoKg());
                    psBase.setInt(3, atencion.getEdadAnios());
                    psBase.setString(4, atencion.getEstado().getEtiqueta());
                    psBase.setString(5, atencion.getCodigoFicha());
                    psBase.executeUpdate();
                }

                if (atencion instanceof AtencionCanina canina) {
                    try (PreparedStatement psCanina = conn.prepareStatement(sqlCanina)) {
                        psCanina.setString(1, canina.getTamanoRaza());
                        psCanina.setBoolean(2, canina.isRequiereSedacion());
                        psCanina.setString(3, canina.getCodigoFicha());
                        psCanina.executeUpdate();
                    }
                } else if (atencion instanceof AtencionFelina felina) {
                    try (PreparedStatement psFelina = conn.prepareStatement(sqlFelina)) {
                        psFelina.setString(1, felina.getEstiloVida());
                        psFelina.setString(2, felina.getTemperamento());
                        psFelina.setString(3, felina.getCodigoFicha());
                        psFelina.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new PersistenciaException("Error al actualizar atención: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de conexión al actualizar: " + e.getMessage(), e);
        }
    }

    public void eliminar(String codigoFicha) throws PersistenciaException {
        String sql = "DELETE FROM atencion_veterinaria WHERE codigo_ficha = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoFicha);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró ninguna ficha con código " + codigoFicha);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar atención: " + e.getMessage(), e);
        }
    }
}