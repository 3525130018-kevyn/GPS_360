package mx.edu.uth.gps_360;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;

import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import mx.edu.uth.gps_360.dto.Trayecto;
import mx.edu.uth.gps_360.dto.TrayectoResponse;
import mx.edu.uth.gps_360.ws.WebApiAdapter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ListaTrayectosActivity extends AppCompatActivity {

    private RecyclerView rvTrayectos;
    private TrayectoAdapter adapter;
    private EditText etBuscar;
    private Button btnOrdenar;
    private boolean masRecientePrimero = true;
    private String usuario;
    private String nombreUsuario;

    private ProgressBar pbLista;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_trayectos);

        // Recuperar el usuario del Intent
        usuario = getIntent().getStringExtra("usuario");
        nombreUsuario = getIntent().getStringExtra("nombre");

        // 1. Enlazar elementos del XML
        rvTrayectos = findViewById(R.id.rvTrayectos);
        pbLista = findViewById(R.id.pbLista);
        TextView tvTitulo = findViewById(R.id.tvTituloLista);

        // Limpieza del nombre para evitar "null null"
        String nombreLimpio = "";
        if (nombreUsuario != null) {
            nombreLimpio = nombreUsuario.replace("null", "").trim();
        }

        if (!nombreLimpio.isEmpty()) {
            tvTitulo.setText("Trayectos de " + nombreLimpio);
        } else if (usuario != null) {
            tvTitulo.setText("Trayectos de " + usuario.replace("null", "").trim());
        } else {
            tvTitulo.setText("Trayectos");
        }

        rvTrayectos.setLayoutManager(new LinearLayoutManager(this));

        // 2. Inicializar el adaptador vacío inicialmente
        adapter = new TrayectoAdapter(new ArrayList<>(), new TrayectoAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Trayecto trayecto) {
                // Navegar a MapaTrayectoActivity pasando usuario y trayecto
                Intent intent = new Intent(ListaTrayectosActivity.this, MapaTrayectoActivity.class);
                intent.putExtra("usuario", usuario);
                intent.putExtra("trayecto", trayecto.getNombre());
                startActivity(intent);
            }
        });

        rvTrayectos.setAdapter(adapter);

        etBuscar = findViewById(R.id.etBuscarTrayecto);
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filtrar(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnOrdenar = findViewById(R.id.btnOrdenarFecha);

        btnOrdenar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                masRecientePrimero = !masRecientePrimero;
                adapter.ordenarPorFecha(masRecientePrimero);

                if (masRecientePrimero) {
                    btnOrdenar.setText("Ordenar: Más recientes");
                } else {
                    btnOrdenar.setText("Ordenar: Más antiguos");
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Cargar/Refrescar los trayectos cada vez que la pantalla vuelve a ser visible
        cargarTrayectosDesdeServidor();
    }

    private void cargarTrayectosDesdeServidor() {
        if (usuario == null) {
            Toast.makeText(this, "Error: Usuario no identificado", Toast.LENGTH_SHORT).show();
            return;
        }

        if (pbLista != null) pbLista.setVisibility(View.VISIBLE);

        WebApiAdapter.getApiService().ConsultaTrayectos(usuario)
                .enqueue(new Callback<TrayectoResponse>() {
                    @Override
                    public void onResponse(Call<TrayectoResponse> call, Response<TrayectoResponse> response) {
                        if (pbLista != null) pbLista.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null) {
                            TrayectoResponse body = response.body();
                            if (body.isEncontrado()) {
                                adapter.actualizarLista(body.getTrayectos());
                                // Ordenar por defecto
                                adapter.ordenarPorFecha(masRecientePrimero);
                            } else {
                                adapter.actualizarLista(new ArrayList<>());
                                Toast.makeText(ListaTrayectosActivity.this, "No se encontraron trayectos", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(ListaTrayectosActivity.this, "Error al obtener datos del servidor", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<TrayectoResponse> call, Throwable t) {
                        if (pbLista != null) pbLista.setVisibility(View.GONE);
                        Toast.makeText(ListaTrayectosActivity.this, "Fallo de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
