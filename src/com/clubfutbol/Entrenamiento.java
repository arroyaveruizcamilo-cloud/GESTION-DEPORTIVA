package com.clubfutbol;

import java.util.Locale;

public class Entrenamiento extends EventoDeportivo {

    private String tipoEntrenamiento;
    private int duracionMinutos;
    private String intensidad;

    public Entrenamiento(String id, String fecha, String hora, String lugar, String descripcion,
                         String estado, String tipoEntrenamiento, int duracionMinutos,
                         String intensidad) {
        super(id, fecha, hora, lugar, descripcion, estado);
        setTipoEntrenamiento(tipoEntrenamiento);
        setDuracionMinutos(duracionMinutos);
        setIntensidad(intensidad);
    }

    public String getTipoEntrenamiento() {
        return tipoEntrenamiento;
    }

    public void setTipoEntrenamiento(String tipoEntrenamiento) {
        this.tipoEntrenamiento = validarTexto(tipoEntrenamiento, "tipo de entrenamiento");
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        if (duracionMinutos < 1 || duracionMinutos > 600) {
            throw new IllegalArgumentException(
                    "La duración debe estar entre 1 y 600 minutos.");
        }
        this.duracionMinutos = duracionMinutos;
    }

    public String getIntensidad() {
        return intensidad;
    }

    public void setIntensidad(String intensidad) {
        String valor = validarTexto(intensidad, "intensidad").toUpperCase(Locale.ROOT);
        if (!"BAJA".equals(valor) && !"MEDIA".equals(valor) && !"ALTA".equals(valor)) {
            throw new IllegalArgumentException("La intensidad debe ser BAJA, MEDIA o ALTA.");
        }
        this.intensidad = valor;
    }

    @Override
    public String getTipo() {
        return "ENTRENAMIENTO";
    }

    @Override
    public String getDetalle() {
        return String.format("%s | %d min | Intensidad %s",
                tipoEntrenamiento, duracionMinutos, intensidad);
    }
}
