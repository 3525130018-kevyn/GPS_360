package mx.edu.uth.gps_360.dto;

import com.google.gson.annotations.SerializedName;

public class Trayecto {
    @SerializedName(value = "id", alternate = {"id_trayecto", "id_ruta"})
    private int id;

    // Mapeo ultra-flexible para capturar el nombre del trayecto
    @SerializedName(value = "trayecto", alternate = {"nombre", "nombre_trayecto", "trayecto_nombre", "titulo", "ruta", "nombre_ruta", "recorrido"})
    private String nombre;

    @SerializedName(value = "creado_en", alternate = {"fecha", "registrado_en", "fecha_registro"})
    private String fecha;

    public Trayecto() {
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        // Si el nombre llega nulo o vacío, devolvemos un mensaje de error visible
        if (nombre == null || nombre.trim().isEmpty() || nombre.equalsIgnoreCase("null")) {
            return "Trayecto #" + (id > 0 ? id : "S/N") + " (Nombre no recibido)";
        }
        return nombre.trim();
    }

    public String getFecha() {
        return fecha != null ? fecha : "";
    }
}