package com.clubfutbol;

import java.util.Locale;

public abstract class IntegranteClub {

    private String id;
    private String nombre;
    private int edad;
    private double salarioBase;

    public IntegranteClub(String id, String nombre, int edad, double salarioBase) {
        setId(id);
        setNombre(nombre);
        setEdad(edad);
        setSalarioBase(salarioBase);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = validarTexto(id, "id").toUpperCase(Locale.ROOT);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = validarTexto(nombre, "nombre");
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad < 0 || edad > 120) {
            throw new IllegalArgumentException("La edad debe estar entre 0 y 120 años.");
        }
        this.edad = edad;
    }

    public double getSalarioBase() {
        return salarioBase;
    }

    public void setSalarioBase(double salarioBase) {
        if (!Double.isFinite(salarioBase) || salarioBase < 0) {
            throw new IllegalArgumentException("El salario base no puede ser negativo ni inválido.");
        }
        this.salarioBase = salarioBase;
    }

    public String mostrarInformacion() {
        return String.format(
                "ID: %s%nNombre: %s%nEdad: %d años%nSalario base: %s",
                id,
                nombre,
                edad,
                formatearMoneda(salarioBase)
        );
    }

    public abstract double calcularSalarioTotal();

    public static String formatearMoneda(double valor) {
        return String.format(Locale.US, "$%,.2f", valor);
    }

    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " no puede estar vacío.");
        }
        return valor.trim();
    }

    @Override
    public String toString() {
        return mostrarInformacion();
    }
}
