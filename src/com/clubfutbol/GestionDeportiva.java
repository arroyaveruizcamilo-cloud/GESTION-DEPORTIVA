package com.clubfutbol;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class GestionDeportiva {

    private String nombreClub;
    private final ArrayList<EventoDeportivo> eventos;

    public GestionDeportiva(String nombreClub) {
        if (nombreClub == null || nombreClub.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del club no puede estar vacío.");
        }
        this.nombreClub = nombreClub.trim();
        this.eventos = new ArrayList<>();
    }

    public String getNombreClub() {
        return nombreClub;
    }

    public List<EventoDeportivo> getEventos() {
        return Collections.unmodifiableList(eventos);
    }

    public int getCantidadEventos() {
        return eventos.size();
    }

    public void agregarEvento(EventoDeportivo evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento deportivo no puede ser nulo.");
        }
        if (existeId(evento.getId())) {
            throw new IllegalArgumentException(
                    "Ya existe un evento registrado con el ID " + evento.getId() + ".");
        }
        eventos.add(evento);
    }

    public boolean existeId(String id) {
        return id != null && buscarPorId(id) != null;
    }

    public EventoDeportivo buscarPorId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        String idBuscado = id.trim();
        for (EventoDeportivo evento : eventos) {
            if (evento.getId().equalsIgnoreCase(idBuscado)) {
                return evento;
            }
        }
        return null;
    }

    public boolean eliminarEvento(String id) {
        EventoDeportivo evento = buscarPorId(id);
        if (evento == null) {
            return false;
        }
        return eventos.remove(evento);
    }

    public int contarPartidos() {
        int total = 0;
        for (EventoDeportivo evento : eventos) {
            if (evento instanceof Partido) {
                total++;
            }
        }
        return total;
    }

    public int contarEntrenamientos() {
        int total = 0;
        for (EventoDeportivo evento : eventos) {
            if (evento instanceof Entrenamiento) {
                total++;
            }
        }
        return total;
    }

    public int calcularPuntosCompetitivos() {
        int puntos = 0;
        for (EventoDeportivo evento : eventos) {
            if (evento instanceof Competitivo) {
                puntos += ((Competitivo) evento).calcularPuntosObtenidos();
            }
        }
        return puntos;
    }

    public void mostrarCalendario() {
        String separador = "------------------------------------------------------------------";
        System.out.println("==================================================================");
        System.out.println("GESTIÓN DEPORTIVA - " + nombreClub.toUpperCase(Locale.ROOT));
        System.out.println("==================================================================");

        if (eventos.isEmpty()) {
            System.out.println("No hay eventos deportivos registrados.");
            return;
        }

        int numero = 1;
        for (EventoDeportivo evento : eventos) {
            System.out.println("Evento #" + numero + " (" + evento.getTipo() + ")");
            System.out.println(separador);
            System.out.println(evento.mostrarResumen());
            System.out.println(separador);
            numero++;
        }
        System.out.println("Total de eventos: " + eventos.size());
        System.out.println("Puntos competitivos acumulados: " + calcularPuntosCompetitivos());
    }
}
