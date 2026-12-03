package com.clubfutbol;

public class CuerpoTecnico extends IntegranteClub {

    private static final double PORCENTAJE_POR_ANIO = 0.03;
    private static final double BONO_LICENCIA_PRO = 500_000.0;

    private String cargo;
    private int aniosExperiencia;
    private boolean tieneLicenciaPro;

    public CuerpoTecnico(String id, String nombre, int edad, double salarioBase,
                         String cargo, int aniosExperiencia, boolean tieneLicenciaPro) {
        super(id, nombre, edad, salarioBase);
        setCargo(cargo);
        setAniosExperiencia(aniosExperiencia);
        this.tieneLicenciaPro = tieneLicenciaPro;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        if (cargo == null || cargo.trim().isEmpty()) {
            throw new IllegalArgumentException("El cargo no puede estar vacío.");
        }
        this.cargo = cargo.trim();
    }

    public int getAniosExperiencia() {
        return aniosExperiencia;
    }

    public void setAniosExperiencia(int aniosExperiencia) {
        if (aniosExperiencia < 0) {
            throw new IllegalArgumentException("Los años de experiencia no pueden ser negativos.");
        }
        this.aniosExperiencia = aniosExperiencia;
    }

    public boolean isTieneLicenciaPro() {
        return tieneLicenciaPro;
    }

    public void setTieneLicenciaPro(boolean tieneLicenciaPro) {
        this.tieneLicenciaPro = tieneLicenciaPro;
    }

    @Override
    public double calcularSalarioTotal() {
        double incrementoPorExperiencia = getSalarioBase() * PORCENTAJE_POR_ANIO * aniosExperiencia;
        double bonoLicencia = tieneLicenciaPro ? BONO_LICENCIA_PRO : 0.0;
        return getSalarioBase() + incrementoPorExperiencia + bonoLicencia;
    }

    @Override
    public String mostrarInformacion() {
        return String.format(
                "%s%nCargo: %s%nAños de experiencia: %d%nLicencia profesional: %s%n"
                        + "Salario total: %s",
                super.mostrarInformacion(),
                cargo,
                aniosExperiencia,
                tieneLicenciaPro ? "Sí" : "No",
                formatearMoneda(calcularSalarioTotal())
        );
    }
}
