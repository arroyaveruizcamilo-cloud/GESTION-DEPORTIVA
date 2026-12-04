package com.clubfutbol.persistencia;

import com.clubfutbol.Gasto;
import com.clubfutbol.Ingreso;
import com.clubfutbol.TransaccionFinanciera;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class FinanzasRepository {

    private static final String URL = "jdbc:h2:./data/club;DB_CLOSE_DELAY=-1";
    private static final String USUARIO = "sa";
    private static final String CONTRASENA = "";

    public FinanzasRepository() {
        inicializarBaseDeDatos();
    }

    private void inicializarBaseDeDatos() {
        String sql = "CREATE TABLE IF NOT EXISTS transacciones_financieras ("
                + "id VARCHAR(30) PRIMARY KEY, "
                + "tipo_transaccion VARCHAR(20) NOT NULL, "
                + "fecha VARCHAR(10) NOT NULL, "
                + "descripcion VARCHAR(255) NOT NULL, "
                + "monto DECIMAL(15,2) NOT NULL, "
                + "categoria VARCHAR(120) NOT NULL, "
                + "fuente VARCHAR(120), "
                + "metodo_pago VARCHAR(80), "
                + "proveedor VARCHAR(120), "
                + "es_operativo BOOLEAN, "
                + "fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";

        try (Connection conexion = obtenerConexion(); Statement sentencia = conexion.createStatement()) {
            sentencia.executeUpdate(sql);
            if (contarTransacciones() == 0) {
                precargarDatos();
            }
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo inicializar finanzas: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    private void precargarDatos() {
        guardar(new Ingreso("F001", "2026-04-01", "Patrocinio temporada", 15000000.0,
                "Patrocinio", "Sponsor principal", "Transferencia"));
        guardar(new Ingreso("F002", "2026-04-05", "Taquilla partido local", 3500000.0,
                "Taquilla", "Venta de boletos", "Efectivo"));
        guardar(new Gasto("F003", "2026-04-02", "Mantenimiento del estadio", 2200000.0,
                "Infraestructura", "Servicios Deportivos SAS", true));
        guardar(new Gasto("F004", "2026-04-06", "Transporte del equipo", 900000.0,
                "Logística", "Transporte Elite", true));
    }

    public List<TransaccionFinanciera> listarTodas() {
        String sql = "SELECT * FROM transacciones_financieras ORDER BY fecha, id";
        List<TransaccionFinanciera> transacciones = new ArrayList<>();

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                transacciones.add(mapearTransaccion(resultado));
            }
            return transacciones;
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo listar las transacciones: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    public TransaccionFinanciera buscarPorId(String id) {
        String sql = "SELECT * FROM transacciones_financieras WHERE UPPER(id) = UPPER(?)";
        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return mapearTransaccion(resultado);
                }
                return null;
            }
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo buscar la transacción: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    public boolean existeId(String id) {
        return buscarPorId(id) != null;
    }

    public void guardar(TransaccionFinanciera transaccion) {
        String sql = "INSERT INTO transacciones_financieras (id, tipo_transaccion, fecha, descripcion, "
                + "monto, categoria, fuente, metodo_pago, proveedor, es_operativo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            cargarParametros(sentencia, transaccion);
            sentencia.executeUpdate();
        } catch (SQLException excepcion) {
            throw new IllegalArgumentException("No se pudo guardar la transacción. "
                    + "Verifique que el ID no esté repetido.", excepcion);
        }
    }

    public void actualizar(TransaccionFinanciera transaccion) {
        String sql = "UPDATE transacciones_financieras SET tipo_transaccion = ?, fecha = ?, "
                + "descripcion = ?, monto = ?, categoria = ?, fuente = ?, metodo_pago = ?, "
                + "proveedor = ?, es_operativo = ? WHERE id = ?";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            cargarParametrosActualizacion(sentencia, transaccion);
            sentencia.executeUpdate();
        } catch (SQLException excepcion) {
            throw new IllegalArgumentException("No se pudo actualizar la transacción.", excepcion);
        }
    }

    public void eliminar(String id) {
        String sql = "DELETE FROM transacciones_financieras WHERE UPPER(id) = UPPER(?)";
        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, id);
            sentencia.executeUpdate();
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo eliminar la transacción: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    public double calcularTotalIngresos() {
        double total = 0.0;
        for (TransaccionFinanciera t : listarTodas()) {
            if (t instanceof Ingreso) total += t.getMonto();
        }
        return total;
    }

    public double calcularTotalGastos() {
        double total = 0.0;
        for (TransaccionFinanciera t : listarTodas()) {
            if (t instanceof Gasto) total += t.getMonto();
        }
        return total;
    }

    public double calcularBalance() {
        return calcularTotalIngresos() - calcularTotalGastos();
    }

    private int contarTransacciones() {
        String sql = "SELECT COUNT(*) FROM transacciones_financieras";
        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            return resultado.next() ? resultado.getInt(1) : 0;
        } catch (SQLException excepcion) {
            throw new IllegalStateException("No se pudo contar transacciones: "
                    + excepcion.getMessage(), excepcion);
        }
    }

    private Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }

    private void cargarParametros(PreparedStatement sentencia, TransaccionFinanciera t)
            throws SQLException {
        sentencia.setString(1, t.getId());
        cargarCamposComunes(sentencia, t, 2);
    }

    private void cargarParametrosActualizacion(PreparedStatement sentencia, TransaccionFinanciera t)
            throws SQLException {
        cargarCamposComunes(sentencia, t, 1);
        sentencia.setString(10, t.getId());
    }

    private void cargarCamposComunes(PreparedStatement sentencia, TransaccionFinanciera t, int offset)
            throws SQLException {
        sentencia.setString(offset, t.getTipoTransaccion());
        sentencia.setString(offset + 1, t.getFecha());
        sentencia.setString(offset + 2, t.getDescripcion());
        sentencia.setDouble(offset + 3, t.getMonto());
        sentencia.setString(offset + 4, t.getCategoria());
        if (t instanceof Ingreso) {
            Ingreso ingreso = (Ingreso) t;
            sentencia.setString(offset + 5, ingreso.getFuente());
            sentencia.setString(offset + 6, ingreso.getMetodoPago());
            sentencia.setNull(offset + 7, Types.VARCHAR);
            sentencia.setNull(offset + 8, Types.BOOLEAN);
        } else {
            Gasto gasto = (Gasto) t;
            sentencia.setNull(offset + 5, Types.VARCHAR);
            sentencia.setNull(offset + 6, Types.VARCHAR);
            sentencia.setString(offset + 7, gasto.getProveedor());
            sentencia.setBoolean(offset + 8, gasto.isEsOperativo());
        }
    }

    private TransaccionFinanciera mapearTransaccion(ResultSet resultado) throws SQLException {
        String tipo = resultado.getString("tipo_transaccion");
        String id = resultado.getString("id");
        String fecha = resultado.getString("fecha");
        String descripcion = resultado.getString("descripcion");
        double monto = resultado.getDouble("monto");
        String categoria = resultado.getString("categoria");

        if ("INGRESO".equals(tipo)) {
            return new Ingreso(id, fecha, descripcion, monto, categoria,
                    resultado.getString("fuente"), resultado.getString("metodo_pago"));
        }
        return new Gasto(id, fecha, descripcion, monto, categoria,
                resultado.getString("proveedor"), resultado.getBoolean("es_operativo"));
    }
}
