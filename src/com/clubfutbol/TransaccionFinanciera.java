package com.clubfutbol;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public abstract class TransaccionFinanciera {

    private String id;
    private String fecha;
    private String descripcion;
    private double monto;
    private String categoria;

    public TransaccionFinanciera(String id, String fecha, String descripcion,
                                 double monto, String categoria) {
        setId(id);
        setFecha(fecha);
        setDescripcion(descripcion);
        setMonto(monto);
        setCategoria(categoria);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = validarTexto(id, "id").toUpperCase(Locale.ROOT);
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        String valor = validarTexto(fecha, "fecha");
        try {
            LocalDate.parse(valor);
        } catch (DateTimeParseException excepcion) {
            throw new IllegalArgumentException("La fecha debe tener el formato AAAA-MM-DD.");
        }
        this.fecha = valor;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = validarTexto(descripcion, "descripción");
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        if (!Double.isFinite(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser un número mayor a cero.");
        }
        this.monto = monto;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = validarTexto(categoria, "categoría");
    }

    public abstract String getTipoTransaccion();

    public abstract String getDetalleFinanciero();

    public String mostrarResumen() {
        return String.format(
                "ID: %s%nTipo: %s%nFecha: %s%nCategoría: %s%nMonto: %s%nDescripción: %s%nDetalle: %s",
                id,
                getTipoTransaccion(),
                fecha,
                categoria,
                IntegranteClub.formatearMoneda(monto),
                descripcion,
                getDetalleFinanciero()
        );
    }

    protected static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " no puede estar vacío.");
        }
        return valor.trim();
    }
}
