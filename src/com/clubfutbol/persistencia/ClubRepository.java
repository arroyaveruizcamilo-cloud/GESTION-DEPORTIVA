package com.clubfutbol.persistencia;

import com.clubfutbol.CuerpoTecnico;
import com.clubfutbol.IntegranteClub;
import com.clubfutbol.Jugador;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ClubRepository {

    private static final String URL = "jdbc:h2:./data/club;DB_CLOSE_DELAY=-1";
    private static final String USUARIO = "sa";
    private static final String CONTRASENA = "";

    public ClubRepository() {
        inicializarBaseDeDatos();
    }

    private void inicializarBaseDeDatos() {
        String sql = "CREATE TABLE IF NOT EXISTS integrantes ("
                + "id VARCHAR(30) PRIMARY KEY, "
                + "tipo VARCHAR(20) NOT NULL, "
                + "nombre VARCHAR(120) NOT NULL, "
                + "edad INTEGER NOT NULL, "
                + "salario_base DECIMAL(15,2) NOT NULL, "
                + "posicion VARCHAR(80), "
                + "goles_marcados INTEGER, "
                + "es_titular BOOLEAN, "
                + "cargo VARCHAR(120), "
                + "anios_experiencia INTEGER, "
                + "tiene_licencia_pro BOOLEAN, "
                + "fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";

        try (Connection conexion = obtenerConexion(); Statement sentencia = conexion.createStatement()) {
            sentencia.executeUpdate(sql);
            if (contarIntegrantes() == 0) {
                precargarDatos();
            }
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo inicializar la base de datos: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    private void precargarDatos() {
        guardar(new Jugador("J001", "Carlos Andrés Rojas", 25, 2_500_000.0,
                "Delantero", 14, true));
        guardar(new Jugador("J002", "Luis Fernando Díaz", 22, 1_800_000.0,
                "Extremo", 8, true));
        guardar(new Jugador("J003", "Mateo Gómez", 19, 1_200_000.0,
                "Mediocampista", 2, false));
        guardar(new CuerpoTecnico("C001", "Ricardo Peláez", 50, 4_500_000.0,
                "Director Técnico", 15, true));
        guardar(new CuerpoTecnico("C002", "Andrés Felipe Mora", 38, 2_300_000.0,
                "Preparador Físico", 7, false));
    }

    public List<IntegranteClub> listarTodos() {
        String sql = "SELECT * FROM integrantes ORDER BY id";
        List<IntegranteClub> integrantes = new ArrayList<>();

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                integrantes.add(mapearIntegrante(resultado));
            }
            return integrantes;
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo listar la plantilla: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    public IntegranteClub buscarPorId(String id) {
        String sql = "SELECT * FROM integrantes WHERE UPPER(id) = UPPER(?)";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return mapearIntegrante(resultado);
                }
                return null;
            }
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo buscar el integrante: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    public boolean existeId(String id) {
        return buscarPorId(id) != null;
    }

    public void guardar(IntegranteClub integrante) {
        String sql = "INSERT INTO integrantes (id, tipo, nombre, edad, salario_base, "
                + "posicion, goles_marcados, es_titular, cargo, anios_experiencia, "
                + "tiene_licencia_pro) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            cargarParametros(sentencia, integrante);
            sentencia.executeUpdate();
        } catch (SQLException excepcion) {
            throw new IllegalArgumentException("No se pudo guardar el integrante. "
                    + "Verifique que el ID no esté repetido.", excepcion);
        }
    }

    public void actualizar(IntegranteClub integrante) {
        String sql = "UPDATE integrantes SET tipo = ?, nombre = ?, edad = ?, salario_base = ?, "
                + "posicion = ?, goles_marcados = ?, es_titular = ?, cargo = ?, "
                + "anios_experiencia = ?, tiene_licencia_pro = ? WHERE id = ?";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            cargarParametrosActualizacion(sentencia, integrante);
            sentencia.executeUpdate();
        } catch (SQLException excepcion) {
            throw new IllegalArgumentException("No se pudo actualizar el integrante.", excepcion);
        }
    }

    public void eliminar(String id) {
        String sql = "DELETE FROM integrantes WHERE UPPER(id) = UPPER(?)";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, id);
            sentencia.executeUpdate();
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo eliminar el integrante: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    public int contarPorTipo(String tipo) {
        String sql = "SELECT COUNT(*) FROM integrantes WHERE tipo = ?";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, tipo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? resultado.getInt(1) : 0;
            }
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo contar los integrantes: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    public double calcularNominaTotal() {
        double total = 0.0;
        for (IntegranteClub integrante : listarTodos()) {
            total += integrante.calcularSalarioTotal();
        }
        return total;
    }

    private int contarIntegrantes() {
        String sql = "SELECT COUNT(*) FROM integrantes";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            return resultado.next() ? resultado.getInt(1) : 0;
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo contar los integrantes: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    private Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }

    private void cargarParametros(PreparedStatement sentencia, IntegranteClub integrante)
            throws SQLException {

        sentencia.setString(1, integrante.getId());
        sentencia.setString(2, integrante instanceof Jugador ? "JUGADOR" : "CUERPO_TECNICO");
        sentencia.setString(3, integrante.getNombre());
        sentencia.setInt(4, integrante.getEdad());
        sentencia.setDouble(5, integrante.getSalarioBase());

        if (integrante instanceof Jugador) {
            Jugador jugador = (Jugador) integrante;
            sentencia.setString(6, jugador.getPosicion());
            sentencia.setInt(7, jugador.getGolesMarcados());
            sentencia.setBoolean(8, jugador.isTitular());
            sentencia.setNull(9, Types.VARCHAR);
            sentencia.setNull(10, Types.INTEGER);
            sentencia.setNull(11, Types.BOOLEAN);
        } else {
            CuerpoTecnico tecnico = (CuerpoTecnico) integrante;
            sentencia.setNull(6, Types.VARCHAR);
            sentencia.setNull(7, Types.INTEGER);
            sentencia.setNull(8, Types.BOOLEAN);
            sentencia.setString(9, tecnico.getCargo());
            sentencia.setInt(10, tecnico.getAniosExperiencia());
            sentencia.setBoolean(11, tecnico.isTieneLicenciaPro());
        }
    }

    private void cargarParametrosActualizacion(PreparedStatement sentencia,
                                               IntegranteClub integrante) throws SQLException {

        sentencia.setString(1, integrante instanceof Jugador ? "JUGADOR" : "CUERPO_TECNICO");
        sentencia.setString(2, integrante.getNombre());
        sentencia.setInt(3, integrante.getEdad());
        sentencia.setDouble(4, integrante.getSalarioBase());

        if (integrante instanceof Jugador) {
            Jugador jugador = (Jugador) integrante;
            sentencia.setString(5, jugador.getPosicion());
            sentencia.setInt(6, jugador.getGolesMarcados());
            sentencia.setBoolean(7, jugador.isTitular());
            sentencia.setNull(8, Types.VARCHAR);
            sentencia.setNull(9, Types.INTEGER);
            sentencia.setNull(10, Types.BOOLEAN);
        } else {
            CuerpoTecnico tecnico = (CuerpoTecnico) integrante;
            sentencia.setNull(5, Types.VARCHAR);
            sentencia.setNull(6, Types.INTEGER);
            sentencia.setNull(7, Types.BOOLEAN);
            sentencia.setString(8, tecnico.getCargo());
            sentencia.setInt(9, tecnico.getAniosExperiencia());
            sentencia.setBoolean(10, tecnico.isTieneLicenciaPro());
        }

        sentencia.setString(11, integrante.getId());
    }

    private IntegranteClub mapearIntegrante(ResultSet resultado) throws SQLException {
        String id = resultado.getString("id");
        String nombre = resultado.getString("nombre");
        int edad = resultado.getInt("edad");
        double salarioBase = resultado.getDouble("salario_base");
        String tipo = resultado.getString("tipo");

        if ("JUGADOR".equals(tipo)) {
            return new Jugador(
                    id,
                    nombre,
                    edad,
                    salarioBase,
                    resultado.getString("posicion"),
                    resultado.getInt("goles_marcados"),
                    resultado.getBoolean("es_titular")
            );
        }

        return new CuerpoTecnico(
                id,
                nombre,
                edad,
                salarioBase,
                resultado.getString("cargo"),
                resultado.getInt("anios_experiencia"),
                resultado.getBoolean("tiene_licencia_pro")
        );
    }
}
