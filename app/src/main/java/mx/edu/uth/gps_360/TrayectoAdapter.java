package mx.edu.uth.gps_360;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import java.util.Collections;
import java.util.Comparator;

import mx.edu.uth.gps_360.dto.Trayecto;

public class TrayectoAdapter extends RecyclerView.Adapter<TrayectoAdapter.ViewHolder> {

    private List<Trayecto> listaOriginal;
    private List<Trayecto> listaMostrada;
    private OnItemClickListener listener;

    // Interfaz para avisarle a la Activity cuando el usuario toca una tarjeta
    public interface OnItemClickListener {
        void onItemClick(Trayecto trayecto);
    }

    public TrayectoAdapter(List<Trayecto> lista, OnItemClickListener listener) {
        this.listaOriginal = new ArrayList<>(lista);
        this.listaMostrada = new ArrayList<>(lista);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Infla (carga) el diseño de item_trayecto.xml para cada tarjeta
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trayecto, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Toma el trayecto de esa posición y llena los TextView de la tarjeta
        final Trayecto trayecto = listaMostrada.get(position);
        holder.tvNombre.setText(trayecto.getNombre());
        holder.tvFecha.setText(formatearFecha(trayecto.getFecha()));

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onItemClick(trayecto);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaMostrada.size();
    }

    // Este método es el que falta para recibir los datos de Retrofit
    public void actualizarLista(List<Trayecto> nuevaLista) {
        this.listaOriginal.clear();
        this.listaOriginal.addAll(nuevaLista);
        this.listaMostrada.clear();
        this.listaMostrada.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    // Convierte "2026-11-29 14:30:00" en "29 nov 2026, 02:30 p. m."
    private String formatearFecha(String fechaOriginal) {
        try {
            SimpleDateFormat formatoEntrada = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            SimpleDateFormat formatoSalida = new SimpleDateFormat("dd MMM yyyy, hh:mm a", new Locale("es", "MX"));
            Date fecha = formatoEntrada.parse(fechaOriginal);
            if (fecha != null) {
                return formatoSalida.format(fecha);
            }
        } catch (Exception e) {
            // Si la fecha viene en otro formato, la deja igual sin cerrar la app
        }
        return fechaOriginal;
    }

    // Filtra las tarjetas mientras el usuario escribe
    public void filtrar(String texto) {
        listaMostrada.clear();
        String busqueda = texto.toLowerCase().trim();

        if (busqueda.isEmpty()) {
            listaMostrada.addAll(listaOriginal);
        } else {
            for (Trayecto t : listaOriginal) {
                if (t.getNombre().toLowerCase().contains(busqueda)) {
                    listaMostrada.add(t);
                }
            }
        }
        notifyDataSetChanged();
    }

    // Ordena los trayectos por fecha (más recientes o más antiguos primero)
    public void ordenarPorFecha(final boolean masRecientePrimero) {
        Comparator<Trayecto> comparador = new Comparator<Trayecto>() {
            @Override
            public int compare(Trayecto t1, Trayecto t2) {
                String f1 = t1.getFecha() != null ? t1.getFecha() : "";
                String f2 = t2.getFecha() != null ? t2.getFecha() : "";
                if (masRecientePrimero) {
                    return f2.compareTo(f1); // Descendente (más reciente arriba)
                } else {
                    return f1.compareTo(f2); // Ascendente (más antiguo arriba)
                }
            }
        };

        Collections.sort(listaOriginal, comparador);
        Collections.sort(listaMostrada, comparador);
        notifyDataSetChanged();
    }

    // Guarda las referencias de los TextView de item_trayecto.xml
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre;
        TextView tvFecha;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreTrayecto);
            tvFecha = itemView.findViewById(R.id.tvFechaTrayecto);
        }
    }
}