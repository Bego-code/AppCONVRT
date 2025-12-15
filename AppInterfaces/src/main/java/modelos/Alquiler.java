package modelos;

import java.util.Date;

public class Alquiler {
    // Datos del Contrato
    private String numeroExpediente;

    // Datos del Cliente
    private String nombreCliente;
    private String dniCliente;

    //Datos cuotas
    private Date fechaMes;      // La fecha concreta de la cuota (ej: 01/02/2024)
    private double precioMes;   // El precio de ese mes
    private String estadoMes;   // "Pagado" o "Pendiente"

    // Relación con Inmueble
    private Inmueble inmuebleObj; // Objeto para visualización

    public Alquiler() {
    }

    // Getters y Setters
    public String getNumeroExpediente() {
        return numeroExpediente;
    }

    public void setNumeroExpediente(String numeroExpediente) {
        this.numeroExpediente = numeroExpediente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getDniCliente() {
        return dniCliente;
    }

    public void setDniCliente(String dniCliente) {
        this.dniCliente = dniCliente;
    }

    public Inmueble getInmuebleObj() {
        return inmuebleObj;
    }

    public void setInmuebleObj(Inmueble inmuebleObj) {
        this.inmuebleObj = inmuebleObj;
    }

    public Date getFechaMes() {
        return fechaMes;
    }

    public void setFechaMes(Date fechaMes) {
        this.fechaMes = fechaMes;
    }

    public double getPrecioMes() {
        return precioMes;
    }

    public void setPrecioMes(double precioMes) {
        this.precioMes = precioMes;
    }

    public String getEstadoMes() {
        return estadoMes;
    }

    public void setEstadoMes(String estadoMes) {
        this.estadoMes = estadoMes;
    }
}