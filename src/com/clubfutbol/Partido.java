package com.clubfutbol;

public class Partido extends EventoDeportivo implements Competitivo {

    private String rival;
    private String competicion;
    private boolean esLocal;
    private int golesFavor;
    private int golesContra;

    public Partido(String id, String fecha, String hora, String lugar, String descripcion,
                   String estado, String rival, String competicion, boolean esLocal,
                   int golesFavor, int golesContra) {
        super(id, fecha, hora, lugar, descripcion, estado);
        setRival(rival);
        setCompeticion(competicion);
        this.esLocal = esLocal;
        setGolesFavor(golesFavor);
        setGolesContra(golesContra);
    }

    public String getRival() {
        return rival;
    }

    public void setRival(String rival) {
        this.rival = validarTexto(rival, "rival");
    }

    public String getCompeticion() {
        return competicion;
    }

    public void setCompeticion(String competicion) {
        this.competicion = validarTexto(competicion, "competición");
    }

    public boolean isEsLocal() {
        return esLocal;
    }

    public void setEsLocal(boolean esLocal) {
        this.esLocal = esLocal;
    }

    public int getGolesFavor() {
        return golesFavor;
    }

    public void setGolesFavor(int golesFavor) {
        if (golesFavor < 0) {
            throw new IllegalArgumentException("Los goles a favor no pueden ser negativos.");
        }
        this.golesFavor = golesFavor;
    }

    public int getGolesContra() {
        return golesContra;
    }

    public void setGolesContra(int golesContra) {
        if (golesContra < 0) {
            throw new IllegalArgumentException("Los goles en contra no pueden ser negativos.");
        }
        this.golesContra = golesContra;
    }

    @Override
    public String getTipo() {
        return "PARTIDO";
    }

    @Override
    public String getDetalle() {
        String condicion = esLocal ? "Local" : "Visitante";
        String marcador = "FINALIZADO".equals(getEstado())
                ? golesFavor + " - " + golesContra
                : "Pendiente";
        return String.format("%s vs %s (%s) | %s | Marcador: %s",
                competicion, rival, condicion, obtenerResultado(), marcador);
    }

    @Override
    public int calcularPuntosObtenidos() {
        if (!"FINALIZADO".equals(getEstado())) {
            return 0;
        }
        if (golesFavor > golesContra) {
            return 3;
        }
        if (golesFavor == golesContra) {
            return 1;
        }
        return 0;
    }

    @Override
    public String obtenerResultado() {
        if (!"FINALIZADO".equals(getEstado())) {
            return getEstado();
        }
        if (golesFavor > golesContra) {
            return "VICTORIA";
        }
        if (golesFavor == golesContra) {
            return "EMPATE";
        }
        return "DERROTA";
    }
}
