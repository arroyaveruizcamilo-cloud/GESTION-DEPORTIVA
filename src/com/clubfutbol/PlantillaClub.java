package com.clubfutbol;

import java.util.ArrayList;
import java.util.Locale;

public class PlantillaClub {

    private String nombreClub;
    private final ArrayList<IntegranteClub> integrantes;

    public PlantillaClub(String nombreClub) {
        if (nombreClub == null || nombreClub.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del club no puede estar vacío.");
        }
        this.nombreClub = nombreClub.trim();
        this.integrantes = new ArrayList<>();
    }

    public String getNombreClub() {
        return nombreClub;
    }

    public int getCantidadIntegrantes() {
        return integrantes.size();
    }

    public void agregarIntegrante(IntegranteClub integrante) {
        if (integrante == null) {
            throw new IllegalArgumentException("El integrante no puede ser nulo.");
        }
        if (existeId(integrante.getId())) {
            throw new IllegalArgumentException(
                    "Ya existe un integrante registrado con el ID " + integrante.getId() + "."
            );
        }
        integrantes.add(integrante);
    }

    public boolean existeId(String id) {
        return id != null && buscarInternoPorId(id) != null;
    }

    public void mostrarPlantilla() {
        String separador = "------------------------------------------------------------------";

        System.out.println("==================================================================");
        System.out.println("PLANTILLA DEL " + nombreClub.toUpperCase(Locale.ROOT));
        System.out.println("==================================================================");

        if (integrantes.isEmpty()) {
            System.out.println("No hay integrantes registrados en el club.");
            return;
        }

        int numero = 1;
        for (IntegranteClub integrante : integrantes) {
            System.out.println("Integrante #" + numero + " (" + integrante.getClass().getSimpleName() + ")");
            System.out.println(separador);
            System.out.println(integrante.mostrarInformacion());
            System.out.println(separador);
            numero++;
        }

        System.out.println("Total de integrantes registrados: " + integrantes.size());
    }

    public double calcularNominaTotal() {
        double total = 0.0;
        for (IntegranteClub integrante : integrantes) {
            total += integrante.calcularSalarioTotal();
        }
        return total;
    }

    public void buscarPorId(String id) {
        if (id == null || id.trim().isEmpty()) {
            System.out.println("Debe indicar un ID válido para realizar la búsqueda.");
            return;
        }

        IntegranteClub encontrado = buscarInternoPorId(id);
        if (encontrado == null) {
            System.out.println("No existe un integrante con el ID " + id.trim() + ".");
            return;
        }

        System.out.println("Integrante encontrado:");
        System.out.println("------------------------------------------------------------------");
        System.out.println(encontrado.mostrarInformacion());
        System.out.println("------------------------------------------------------------------");
    }

    private IntegranteClub buscarInternoPorId(String id) {
        String idBuscado = id.trim();
        for (IntegranteClub integrante : integrantes) {
            if (integrante.getId().equalsIgnoreCase(idBuscado)) {
                return integrante;
            }
        }
        return null;
    }
}
