package com.clubfutbol.persistencia;

import com.clubfutbol.Entrenamiento;
import com.clubfutbol.EventoDeportivo;
import com.clubfutbol.Partido;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class GestionDeportivaRepository {

    private static final String URL = "jdbc:h2:./data/club;DB_CLOSE_DELAY=-1";
    private static final String USUARIO = "sa";
    private static final String CONTRASENA = "";

    public GestionDeportivaRepository() {
        inicializarBaseDeDatos();
    }

    private void inicializarBaseDeDatos() {
        String sql = "CREATE TABLE IF NOT EXISTS eventos_deportivos ("
                + "id VARCHAR(30) PRIMARY KEY, "
                + "tipo_evento VARCHAR(20) NOT NULL, "
                + "fecha VARCHAR(10) NOT NULL, "
                + "hora VARCHAR(5) NOT NULL, "
                + "lugar VARCHAR(120) NOT NULL, "
                + "descripcion VARCHAR(255) NOT NULL, "
                + "estado VARCHAR(20) NOT NULL, "
                + "rival VARCHAR(120), "
                + "competicion VARCHAR(120), "
                + "es_local BOOLEAN, "
                + "goles_favor INTEGER, "
                + "goles_contra INTEGER, "
                + "tipo_entrenamiento VARCHAR(120), "
                + "duracion_minutos INTEGER, "
                + "intensidad VARCHAR(20), "
                + "fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";

        try (Connection conexion = obtenerConexion(); Statement sentencia = conexion.createStatement()) {
            sentencia.executeUpdate(sql);
            if (contarEventos() == 0) {
                precargarDatos();
            }
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo inicializar la gestión deportiva: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    private void precargarDatos() {
        guardar(new Partido("P001", "2026-04-05", "18:00", "Estadio Metropolitano",
                "Jornada de liga local", "FINALIZADO",
                "Deportivo Norte", "Liga Regional", true, 3, 1));
        guardar(new Partido("P002", "2026-04-12", "16:30", "Estadio Municipal",
                "Encuentro de visitante", "PROGRAMADO",
                "Atlético Sur", "Liga Regional", false, 0, 0));
        guardar(new Entrenamiento("E001", "2026-04-03", "09:00", "Campo de entrenamiento",
                "Preparación táctica previa al partido", "FINALIZADO",
                "Táctico", 90, "ALTA"));
        guardar(new Entrenamiento("E002", "2026-04-08", "10:00", "Gimnasio del club",
                "Trabajo de fuerza y resistencia", "PROGRAMADO",
                "Físico", 75, "MEDIA"));
    }

    public List<EventoDeportivo> listarTodos() {
        String sql = "SELECT * FROM eventos_deportivos ORDER BY fecha, hora, id";
        List<EventoDeportivo> eventos = new ArrayList<>();

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                eventos.add(mapearEvento(resultado));
            }
            return eventos;
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo listar la gestión deportiva: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    public EventoDeportivo buscarPorId(String id) {
        String sql = "SELECT * FROM eventos_deportivos WHERE UPPER(id) = UPPER(?)";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return mapearEvento(resultado);
                }
                return null;
            }
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo buscar el evento: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    public boolean existeId(String id) {
        return buscarPorId(id) != null;
    }

    public void guardar(EventoDeportivo evento) {
        String sql = "INSERT INTO eventos_deportivos (id, tipo_evento, fecha, hora, lugar, "
                + "descripcion, estado, rival, competicion, es_local, goles_favor, goles_contra, "
                + "tipo_entrenamiento, duracion_minutos, intensidad) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            cargarParametros(sentencia, evento);
            sentencia.executeUpdate();
        } catch (SQLException excepcion) {
            throw new IllegalArgumentException("No se pudo guardar el evento deportivo. "
                    + "Verifique que el ID no esté repetido.", excepcion);
        }
    }

    public void actualizar(EventoDeportivo evento) {
        String sql = "UPDATE eventos_deportivos SET tipo_evento = ?, fecha = ?, hora = ?, "
                + "lugar = ?, descripcion = ?, estado = ?, rival = ?, competicion = ?, "
                + "es_local = ?, goles_favor = ?, goles_contra = ?, tipo_entrenamiento = ?, "
                + "duracion_minutos = ?, intensidad = ? WHERE id = ?";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            cargarParametrosActualizacion(sentencia, evento);
            sentencia.executeUpdate();
        } catch (SQLException excepcion) {
            throw new IllegalArgumentException("No se pudo actualizar el evento deportivo.",
                    excepcion);
        }
    }

    public void eliminar(String id) {
        String sql = "DELETE FROM eventos_deportivos WHERE UPPER(id) = UPPER(?)";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, id);
            sentencia.executeUpdate();
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo eliminar el evento: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    public int contarPorTipo(String tipoEvento) {
        String sql = "SELECT COUNT(*) FROM eventos_deportivos WHERE tipo_evento = ?";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, tipoEvento);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? resultado.getInt(1) : 0;
            }
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo contar eventos: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    public int calcularPuntosCompetitivos() {
        int puntos = 0;
        for (EventoDeportivo evento : listarTodos()) {
            if (evento instanceof Partido) {
                puntos += ((Partido) evento).calcularPuntosObtenidos();
            }
        }
        return puntos;
    }

    private int contarEventos() {
        String sql = "SELECT COUNT(*) FROM eventos_deportivos";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            return resultado.next() ? resultado.getInt(1) : 0;
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo contar eventos: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    private Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }

    private void cargarParametros(PreparedStatement sentencia, EventoDeportivo evento)
            throws SQLException {
        sentencia.setString(1, evento.getId());
        cargarCamposComunes(sentencia, evento, 2);
    }

    private void cargarParametrosActualizacion(PreparedStatement sentencia, EventoDeportivo evento)
            throws SQLException {
        cargarCamposComunes(sentencia, evento, 1);
        sentencia.setString(15, evento.getId());
    }

    private void cargarCamposComunes(PreparedStatement sentencia, EventoDeportivo evento, int offset)
            throws SQLException {
        sentencia.setString(offset, evento.getTipo());
        sentencia.setString(offset + 1, evento.getFecha());
        sentencia.setString(offset + 2, evento.getHora());
        sentencia.setString(offset + 3, evento.getLugar());
        sentencia.setString(offset + 4, evento.getDescripcion());
        sentencia.setString(offset + 5, evento.getEstado());

        if (evento instanceof Partido) {
            Partido partido = (Partido) evento;
            sentencia.setString(offset + 6, partido.getRival());
            sentencia.setString(offset + 7, partido.getCompeticion());
            sentencia.setBoolean(offset + 8, partido.isEsLocal());
            sentencia.setInt(offset + 9, partido.getGolesFavor());
            sentencia.setInt(offset + 10, partido.getGolesContra());
            sentencia.setNull(offset + 11, Types.VARCHAR);
            sentencia.setNull(offset + 12, Types.INTEGER);
            sentencia.setNull(offset + 13, Types.VARCHAR);
        } else {
            Entrenamiento entrenamiento = (Entrenamiento) evento;
            sentencia.setNull(offset + 6, Types.VARCHAR);
            sentencia.setNull(offset + 7, Types.VARCHAR);
            sentencia.setNull(offset + 8, Types.BOOLEAN);
            sentencia.setNull(offset + 9, Types.INTEGER);
            sentencia.setNull(offset + 10, Types.INTEGER);
            sentencia.setString(offset + 11, entrenamiento.getTipoEntrenamiento());
            sentencia.setInt(offset + 12, entrenamiento.getDuracionMinutos());
            sentencia.setString(offset + 13, entrenamiento.getIntensidad());
        }
    }

    private EventoDeportivo mapearEvento(ResultSet resultado) throws SQLException {
        String tipo = resultado.getString("tipo_evento");
        String id = resultado.getString("id");
        String fecha = resultado.getString("fecha");
        String hora = resultado.getString("hora");
        String lugar = resultado.getString("lugar");
        String descripcion = resultado.getString("descripcion");
        String estado = resultado.getString("estado");

        if ("PARTIDO".equals(tipo)) {
            return new Partido(
                    id, fecha, hora, lugar, descripcion, estado,
                    resultado.getString("rival"),
                    resultado.getString("competicion"),
                    resultado.getBoolean("es_local"),
                    resultado.getInt("goles_favor"),
                    resultado.getInt("goles_contra")
            );
        }

        return new Entrenamiento(
                id, fecha, hora, lugar, descripcion, estado,
                resultado.getString("tipo_entrenamiento"),
                resultado.getInt("duracion_minutos"),
                resultado.getString("intensidad")
        );
    }
}
