package mx.edu.uth.gps_360.dto;

import com.google.gson.annotations.SerializedName;

public class AccesoResponse {

    private boolean acceso;
    private String mensaje;
    
    @SerializedName("nombre")
    private String nombre;
    
    @SerializedName("apellido_paterno")
    private String apellidoPaterno;
    
    @SerializedName("apellido_materno")
    private String apellidoMaterno;

    public AccesoResponse() {
    }

    public boolean isAcceso() {
        return acceso;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getNombre() {
        return nombre != null ? nombre.trim() : "";
    }

    public String getApellidoPaterno() {
        return apellidoPaterno != null ? apellidoPaterno.trim() : "";
    }

    public String getApellidoMaterno() {
        return apellidoMaterno != null ? apellidoMaterno.trim() : "";
    }
}
