package mx.edu.uth.gps_360;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ListaTrayectosActivity extends AppCompatActivity {

    private RecyclerView rvTrayectos;
    private TrayectoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_trayectos);

        // 1. Enlazar el RecyclerView del XML
        rvTrayectos = findViewById(R.id.rvTrayectos);
        rvTrayectos.setLayoutManager(new LinearLayoutManager(this));

        // 2. Cargar los trayectos
        List<Trayecto> listaTrayectos = cargarTrayectosDePrueba();

        // 3. Conectar la lista con el adaptador
        adapter = new TrayectoAdapter(listaTrayectos, new TrayectoAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Trayecto trayecto) {
                Toast.makeText(
                        ListaTrayectosActivity.this,
                        "Abriste: " + trayecto.getNombre() + " (ID: " + trayecto.getId() + ")",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        rvTrayectos.setAdapter(adapter);
    }

    // Datos de ejemplo para probar la lista sin depender aún del servidor
    private List<Trayecto> cargarTrayectosDePrueba() {
        List<Trayecto> lista = new ArrayList<>();
        lista.add(new Trayecto(1, "Camino a la UTH", "2026-11-25 07:30:00"));
        lista.add(new Trayecto(2, "Vuelta al centro", "2026-11-29 14:15:00"));
        lista.add(new Trayecto(3, "Ruta al parque", "2026-11-20 18:45:00"));
        lista.add(new Trayecto(4, "Regreso a casa", "2026-11-28 16:00:00"));
        return lista;
    }
}