package mx.edu.uth.gps_360;

public class Trayecto {
    private int id;
    private String nombre;
    private String fecha; // "yyyy-MM-dd HH:mm:ss"

    public Trayecto(int id, String nombre, String fecha) {
        this.id = id;
        this.nombre = nombre;
        this.fecha = fecha;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getFecha() {
        return fecha;
    }
}