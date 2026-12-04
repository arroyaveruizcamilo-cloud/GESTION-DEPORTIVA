package com.clubfutbol;

public class Ingreso extends TransaccionFinanciera implements Contabilizable {

    private String fuente;
    private String metodoPago;

    public Ingreso(String id, String fecha, String descripcion, double monto,
                   String categoria, String fuente, String metodoPago) {
        super(id, fecha, descripcion, monto, categoria);
        setFuente(fuente);
        setMetodoPago(metodoPago);
    }

    public String getFuente() {
        return fuente;
    }

    public void setFuente(String fuente) {
        this.fuente = validarTexto(fuente, "fuente");
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = validarTexto(metodoPago, "método de pago");
    }

    @Override
    public String getTipoTransaccion() {
        return "INGRESO";
    }

    @Override
    public double calcularImpacto() {
        return getMonto();
    }

    @Override
    public String getDetalleFinanciero() {
        return String.format("Fuente: %s | Método: %s", fuente, metodoPago);
    }
}
