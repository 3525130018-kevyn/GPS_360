package mx.edu.uth.gps_360.dto;

import com.google.gson.annotations.SerializedName;

public class EliminarTrayectoResponse {

    @SerializedName("eliminado")
    private boolean eliminado;

    @SerializedName("mensaje")
    private String mensaje;

    public boolean isEliminado() {
        return eliminado;
    }

    public void setEliminado(boolean eliminado) {
        this.eliminado = eliminado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}