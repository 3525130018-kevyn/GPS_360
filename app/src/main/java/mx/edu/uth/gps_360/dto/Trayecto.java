package mx.edu.uth.gps_360.dto;

import com.google.gson.annotations.SerializedName;

public class Trayecto {
    private int id;
    private String nombre;

    @SerializedName("creado_en")
    private String fecha; // Mapeado desde "creado_en" del JSON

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