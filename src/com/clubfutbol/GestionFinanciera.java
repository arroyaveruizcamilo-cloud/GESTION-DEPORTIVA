package com.clubfutbol;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GestionFinanciera {

    private final ArrayList<TransaccionFinanciera> transacciones;

    public GestionFinanciera() {
        this.transacciones = new ArrayList<>();
    }

    public List<TransaccionFinanciera> getTransacciones() {
        return Collections.unmodifiableList(transacciones);
    }

    public void agregarTransaccion(TransaccionFinanciera transaccion) {
        if (transaccion == null) {
            throw new IllegalArgumentException("La transacción no puede ser nula.");
        }
        if (existeId(transaccion.getId())) {
            throw new IllegalArgumentException(
                    "Ya existe una transacción registrada con el ID " + transaccion.getId() + ".");
        }
        transacciones.add(transaccion);
    }

    public boolean existeId(String id) {
        return buscarPorId(id) != null;
    }

    public TransaccionFinanciera buscarPorId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        String idBuscado = id.trim();
        for (TransaccionFinanciera transaccion : transacciones) {
            if (transaccion.getId().equalsIgnoreCase(idBuscado)) {
                return transaccion;
            }
        }
        return null;
    }

    public double calcularTotalIngresos() {
        double total = 0.0;
        for (TransaccionFinanciera transaccion : transacciones) {
            if (transaccion instanceof Ingreso) {
                total += transaccion.getMonto();
            }
        }
        return total;
    }

    public double calcularTotalGastos() {
        double total = 0.0;
        for (TransaccionFinanciera transaccion : transacciones) {
            if (transaccion instanceof Gasto) {
                total += transaccion.getMonto();
            }
        }
        return total;
    }

    public double calcularBalance() {
        double balance = 0.0;
        for (TransaccionFinanciera transaccion : transacciones) {
            if (transaccion instanceof Contabilizable) {
                balance += ((Contabilizable) transaccion).calcularImpacto();
            }
        }
        return balance;
    }
}
