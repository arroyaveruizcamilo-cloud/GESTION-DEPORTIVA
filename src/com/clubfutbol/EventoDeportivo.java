package com.clubfutbol;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public abstract class EventoDeportivo {

    private String id;
    private String fecha;
    private String hora;
    private String lugar;
    private String descripcion;
    private String estado;

    public EventoDeportivo(String id, String fecha, String hora, String lugar,
                           String descripcion, String estado) {
        setId(id);
        setFecha(fecha);
        setHora(hora);
        setLugar(lugar);
        setDescripcion(descripcion);
        setEstado(estado);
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

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        String valor = validarTexto(hora, "hora");
        if (!valor.matches("^([01]\\d|2[0-3]):[0-5]\\d$")) {
            throw new IllegalArgumentException("La hora debe tener el formato HH:MM en 24 horas.");
        }
        this.hora = valor;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = validarTexto(lugar, "lugar");
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = validarTexto(descripcion, "descripción");
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        String valor = validarTexto(estado, "estado").toUpperCase(Locale.ROOT);
        if (!"PROGRAMADO".equals(valor) && !"FINALIZADO".equals(valor) && !"CANCELADO".equals(valor)) {
            throw new IllegalArgumentException(
                    "El estado debe ser PROGRAMADO, FINALIZADO o CANCELADO.");
        }
        this.estado = valor;
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    public String mostrarResumen() {
        return String.format(
                "ID: %s%nTipo: %s%nFecha: %s %s%nLugar: %s%nEstado: %s%nDescripción: %s%nDetalle: %s",
                id,
                getTipo(),
                fecha,
                hora,
                lugar,
                estado,
                descripcion,
                getDetalle()
        );
    }

    protected static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " no puede estar vacío.");
        }
        return valor.trim();
    }

    @Override
    public String toString() {
        return mostrarResumen();
    }
}
