package modelos;

public class Inmueble {

    // Variables
    private int id;
    private String codigoReferencia;
    private String ubicacion;
    private int metros;
    private int habitaciones;
    private int banos;
    private double precioMensual;

    //Getter y Setter
    public int getIdInmueble() {
        return id;
    }

    public void setIdInmueble(int id) {
        this.id = id;
    }

    public String getCodigoReferencia() {
        return codigoReferencia;
    }

    public void setCodigoReferencia(String codigoReferencia) {
        this.codigoReferencia = codigoReferencia;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public int getMetros() {
        return metros;
    }

    public int getMetrosCuadrados() {
        return metros;
    }

    public void setMetrosCuadrados(int metros) {
        this.metros = metros;
    }

    public int getHabitaciones() {
        return habitaciones;
    }

    public int getNumHabitaciones() {
        return habitaciones;
    }

    public void setNumHabitaciones(int habitaciones) {
        this.habitaciones = habitaciones;
    }

    public int getBanos() {
        return banos;
    }

    public int getNumBanos() {
        return banos;
    }

    public void setNumBanos(int banos) {
        this.banos = banos;
    }

    public double getPrecioMensual() {
        return precioMensual;
    }

    public void setPrecioMensual(double precioMensual) {
        this.precioMensual = precioMensual;
    }

    public int getId() {
        return id;
    }
}