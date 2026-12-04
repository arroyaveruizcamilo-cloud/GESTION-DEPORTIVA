package com.clubfutbol;

public class Gasto extends TransaccionFinanciera implements Contabilizable {

    private String proveedor;
    private boolean esOperativo;

    public Gasto(String id, String fecha, String descripcion, double monto,
                 String categoria, String proveedor, boolean esOperativo) {
        super(id, fecha, descripcion, monto, categoria);
        setProveedor(proveedor);
        this.esOperativo = esOperativo;
    }

    public String getProveedor() {
        return proveedor;
    }

    public void setProveedor(String proveedor) {
        this.proveedor = validarTexto(proveedor, "proveedor");
    }

    public boolean isEsOperativo() {
        return esOperativo;
    }

    public void setEsOperativo(boolean esOperativo) {
        this.esOperativo = esOperativo;
    }

    @Override
    public String getTipoTransaccion() {
        return "GASTO";
    }

    @Override
    public double calcularImpacto() {
        return -getMonto();
    }

    @Override
    public String getDetalleFinanciero() {
        return String.format("Proveedor: %s | Operativo: %s", proveedor, esOperativo ? "Sí" : "No");
    }
}
