package com.clubfutbol;

public class Jugador extends IntegranteClub implements Bonificable {

    private static final double BONO_POR_GOL = 150_000.0;
    private static final double BONO_TITULAR = 300_000.0;

    private String posicion;
    private int golesMarcados;
    private boolean esTitular;

    public Jugador(String id, String nombre, int edad, double salarioBase,
                   String posicion, int golesMarcados, boolean esTitular) {
        super(id, nombre, edad, salarioBase);
        setPosicion(posicion);
        setGolesMarcados(golesMarcados);
        this.esTitular = esTitular;
    }

    public String getPosicion() {
        return posicion;
    }

    public void setPosicion(String posicion) {
        if (posicion == null || posicion.trim().isEmpty()) {
            throw new IllegalArgumentException("La posición del jugador no puede estar vacía.");
        }
        this.posicion = posicion.trim();
    }

    public int getGolesMarcados() {
        return golesMarcados;
    }

    public void setGolesMarcados(int golesMarcados) {
        if (golesMarcados < 0) {
            throw new IllegalArgumentException("Los goles marcados no pueden ser negativos.");
        }
        this.golesMarcados = golesMarcados;
    }

    public boolean isTitular() {
        return esTitular;
    }

    public void setEsTitular(boolean esTitular) {
        this.esTitular = esTitular;
    }

    @Override
    public double calcularBonoRendimiento() {
        double bonoPorGoles = golesMarcados * BONO_POR_GOL;
        double bonoTitularidad = esTitular ? BONO_TITULAR : 0.0;
        return bonoPorGoles + bonoTitularidad;
    }

    @Override
    public double calcularSalarioTotal() {
        return getSalarioBase() + calcularBonoRendimiento();
    }

    @Override
    public String mostrarInformacion() {
        return String.format(
                "%s%nPosición: %s%nGoles marcados: %d%nTitular: %s%n"
                        + "Bono por rendimiento: %s%nSalario total: %s",
                super.mostrarInformacion(),
                posicion,
                golesMarcados,
                esTitular ? "Sí" : "No",
                formatearMoneda(calcularBonoRendimiento()),
                formatearMoneda(calcularSalarioTotal())
        );
    }
}
