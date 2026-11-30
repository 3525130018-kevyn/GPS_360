package mx.edu.uth.gps_360;



import android.graphics.Color;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import mx.edu.uth.gps_360.dto.Coordenada;
import mx.edu.uth.gps_360.dto.DetalleTrayectoResponse;
import mx.edu.uth.gps_360.dto.EliminarTrayectoResponse;
import mx.edu.uth.gps_360.ws.WebApiAdapter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapaTrayectoActivity extends AppCompatActivity {

    private MapView mapa;
    private TextView tvResumen;
    private ProgressBar pbMapa;
    private String usuario;
    private String trayecto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this));
        Configuration.getInstance().setUserAgentValue(getPackageName());

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_mapa_trayecto);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        usuario = getIntent().getStringExtra("usuario");
        trayecto = getIntent().getStringExtra("trayecto");


        TextView tvTitulo = findViewById(R.id.tvTitulo);
        tvTitulo.setText(trayecto);
        tvResumen = findViewById(R.id.tvResumen);
        pbMapa = findViewById(R.id.pbMapa);

        Button btnEliminar = findViewById(R.id.btnEliminar);
        btnEliminar.setOnClickListener(v -> confirmarEliminacion());

        mapa = findViewById(R.id.mapa);
        mapa.setTileSource(TileSourceFactory.MAPNIK);
        mapa.setMultiTouchControls(true);
        mapa.getController().setZoom(16.0);

        // Centro inicial (se ajustará dinámicamente al cargar los datos)
        GeoPoint puntoInicial = new GeoPoint(20.6677, -103.3490);
        mapa.getController().setCenter(puntoInicial);

        mapa.invalidate();
        cargarCoordenadas();
    }

    private void dibujarTrayecto(List<Coordenada> coordenadas) {
        if (coordenadas == null || coordenadas.isEmpty()) return;

        List<GeoPoint> puntos = new ArrayList<>();
        double distanciaTotal = 0;

        for (int i = 0; i < coordenadas.size(); i++) {
            Coordenada c = coordenadas.get(i);
            GeoPoint p = new GeoPoint(c.getLatitud(), c.getLongitud());
            puntos.add(p);
            if (i > 0) {
                // Sumar distancia entre el punto actual y el anterior (en metros)
                distanciaTotal += puntos.get(i - 1).distanceToAsDouble(p);
            }
        }

        // --- CÁLCULO DE RESUMEN (Distancia y Duración) ---
        String duracionStr = "N/A";
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date d1 = sdf.parse(coordenadas.get(0).getRegistrado_en());
            Date d2 = sdf.parse(coordenadas.get(coordenadas.size() - 1).getRegistrado_en());
            long diffMillis = d2.getTime() - d1.getTime();
            long minutos = diffMillis / (1000 * 60);
            
            if (minutos < 60) {
                duracionStr = minutos + " min";
            } else {
                duracionStr = (minutos / 60) + "h " + (minutos % 60) + "m";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        String distanciaMostrada;
        if (distanciaTotal < 1000) {
            distanciaMostrada = (int) distanciaTotal + " m";
        } else {
            distanciaMostrada = String.format(Locale.getDefault(), "%.2f km", distanciaTotal / 1000);
        }

        tvResumen.setText("Distancia: " + distanciaMostrada + "  •  Duración: " + duracionStr);
        // --------------------------------------------------

        Polyline linea = new Polyline(mapa);
        linea.setPoints(puntos);
        linea.getOutlinePaint().setColor(Color.parseColor("#1565C0"));
        linea.getOutlinePaint().setStrokeWidth(10f);
        mapa.getOverlays().add(linea);

        // Centrar el mapa para que todo el trayecto sea visible
        mapa.post(() -> {
            if (!puntos.isEmpty()) {
                BoundingBox box = BoundingBox.fromGeoPoints(puntos);
                mapa.zoomToBoundingBox(box, true, 100);
            }
        });

        // Marcador Inicio
        GeoPoint primerPunto = puntos.get(0);
        Marker startMarker = new Marker(mapa);
        startMarker.setPosition(primerPunto);
        startMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        startMarker.setTitle("Inicio");
        startMarker.setSnippet("Fecha: " + coordenadas.get(0).getRegistrado_en());
        mapa.getOverlays().add(startMarker);

        // Marcador Fin
        if (puntos.size() > 1) {
            Marker endMarker = new Marker(mapa);
            endMarker.setPosition(puntos.get(puntos.size() - 1));
            endMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            endMarker.setTitle("Fin");
            endMarker.setSnippet("Fecha: " + coordenadas.get(coordenadas.size() - 1).getRegistrado_en());
            mapa.getOverlays().add(endMarker);
        }

        mapa.invalidate();
    }

    private void cargarCoordenadas() {
        tvResumen.setText("Cargando coordenadas...");
        if (pbMapa != null) pbMapa.setVisibility(View.VISIBLE);

        WebApiAdapter.getApiService().getCoordenadas(usuario, trayecto)
                .enqueue(new Callback<DetalleTrayectoResponse>() {
                    @Override
                    public void onResponse(Call<DetalleTrayectoResponse> call,
                                           Response<DetalleTrayectoResponse> response) {
                        if (pbMapa != null) pbMapa.setVisibility(View.GONE);
                        DetalleTrayectoResponse body = response.body();
                        if(response.isSuccessful() && body != null && body.isEncontrado() && body.getCoordenadas() != null) {
                            tvResumen.setText("Trayecto cargado: " + body.getCoordenadas().size() + " puntos");
                            dibujarTrayecto(body.getCoordenadas());
                        } else {
                            tvResumen.setText("No se encontraron coordenadas para este trayecto");
                        }
                    }

                    @Override
                    public void onFailure(Call<DetalleTrayectoResponse> call, Throwable t){
                        if (pbMapa != null) pbMapa.setVisibility(View.GONE);
                        tvResumen.setText("Error al cargar: " + t.getMessage());
                    }
                });
    }

    private void confirmarEliminacion() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Trayecto")
                .setMessage("¿Estás seguro de que deseas eliminar este trayecto? Esta acción no se puede deshacer.")
                .setPositiveButton("Eliminar", (dialog, which) -> ejecutarEliminacion())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void ejecutarEliminacion() {
        if (pbMapa != null) pbMapa.setVisibility(View.VISIBLE);
        WebApiAdapter.getApiService().eliminarTrayecto(usuario, trayecto)
                .enqueue(new Callback<EliminarTrayectoResponse>() {
                    @Override
                    public void onResponse(Call<EliminarTrayectoResponse> call, Response<EliminarTrayectoResponse> response) {
                        if (pbMapa != null) pbMapa.setVisibility(View.GONE);
                        EliminarTrayectoResponse body = response.body();
                        if (response.isSuccessful() && body != null && body.isEliminado()) {
                            Toast.makeText(MapaTrayectoActivity.this, "Trayecto eliminado correctamente", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            String error = body != null ? body.getMensaje() : "Error desconocido";
                            Toast.makeText(MapaTrayectoActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<EliminarTrayectoResponse> call, Throwable t) {
                        if (pbMapa != null) pbMapa.setVisibility(View.GONE);
                        Toast.makeText(MapaTrayectoActivity.this, "Fallo de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapa.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapa.onPause();
    }
}