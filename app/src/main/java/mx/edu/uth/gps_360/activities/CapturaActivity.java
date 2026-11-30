package mx.edu.uth.gps_360.activities;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.Locale;

import mx.edu.uth.gps_360.R;
import mx.edu.uth.gps_360.dto.CoordenadaResponse;
import mx.edu.uth.gps_360.ws.WebApiAdapter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CapturaActivity extends AppCompatActivity {

    private static final int REQUEST_LOCATION_PERMISSION = 1001;

    private EditText etNombreTrayecto;
    private TextView tvEstadoGps, tvCronometro, tvDistancia, tvPuntos, tvCoordenadas;
    private Button btnIniciar, btnPausar, btnDetener;

    private LocationManager locationManager;
    private LocationListener locationListener;
    private Location ultimaUbicacion = null;

    // Variables de estado de captura
    private String usuarioActual = "";
    private String nombreTrayecto = "";
    private boolean capturando = false;
    private boolean pausado = false;

    // Métricas
    private float distanciaTotalMetros = 0f;
    private int contadorPuntos = 0;

    // Variables del cronómetro
    private Handler handlerCronometro = new Handler(Looper.getMainLooper());
    private long tiempoInicio = 0L;
    private long tiempoAcumulado = 0L;

    private final Runnable runnableCronometro = new Runnable() {
        @Override
        public void run() {
            if (capturando && !pausado) {
                long tiempoActual = SystemClock.elapsedRealtime() - tiempoInicio;
                long tiempoTotal = tiempoAcumulado + tiempoActual;

                int segundosTotales = (int) (tiempoTotal / 1000);
                int horas = segundosTotales / 3600;
                int minutos = (segundosTotales % 3600) / 60;
                int segundos = segundosTotales % 60;

                tvCronometro.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", horas, minutos, segundos));
                handlerCronometro.postDelayed(this, 500);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_captura);

        // Recuperar usuario enviado desde MenuActivity
        if (getIntent().getExtras() != null) {
            usuarioActual = getIntent().getStringExtra("username");
            if (usuarioActual == null || usuarioActual.isEmpty()) {
                usuarioActual = getIntent().getStringExtra("usuario");
            }
        }

        // Enlazar vistas
        etNombreTrayecto = findViewById(R.id.etNombreTrayecto);
        tvEstadoGps = findViewById(R.id.tvEstadoGps);
        tvCronometro = findViewById(R.id.tvCronometro);
        tvDistancia = findViewById(R.id.tvDistancia);
        tvPuntos = findViewById(R.id.tvPuntos);
        tvCoordenadas = findViewById(R.id.tvCoordenadas);

        btnIniciar = findViewById(R.id.btnIniciar);
        btnPausar = findViewById(R.id.btnPausar);
        btnDetener = findViewById(R.id.btnDetener);

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        configurarListenerGps();
        configurarBotones();
    }

    private void configurarBotones() {
        btnIniciar.setOnClickListener(v -> {
            nombreTrayecto = etNombreTrayecto.getText().toString().trim();
            if (nombreTrayecto.isEmpty()) {
                etNombreTrayecto.setError("Escribe un nombre para el trayecto");
                return;
            }
            verificarPermisosEIniciar();
        });

        btnPausar.setOnClickListener(v -> {
            if (!capturando) return;

            if (!pausado) {
                // Pausar captura
                pausado = true;
                tiempoAcumulado += SystemClock.elapsedRealtime() - tiempoInicio;
                handlerCronometro.removeCallbacks(runnableCronometro);
                ultimaUbicacion = null; // Reinicia referencia para no sumar saltos al reanudar

                btnPausar.setText("Reanudar");
                tvEstadoGps.setText("Estado: En pausa");
                Toast.makeText(this, "Captura pausada", Toast.LENGTH_SHORT).show();
            } else {
                // Reanudar captura
                pausado = false;
                tiempoInicio = SystemClock.elapsedRealtime();
                handlerCronometro.post(runnableCronometro);

                btnPausar.setText("Pausar");
                tvEstadoGps.setText("Estado: Capturando ubicación...");
                Toast.makeText(this, "Captura reanudada", Toast.LENGTH_SHORT).show();
            }
        });

        btnDetener.setOnClickListener(v -> detenerCaptura());
    }

    private void verificarPermisosEIniciar() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    REQUEST_LOCATION_PERMISSION);
        } else {
            iniciarCaptura();
        }
    }

    private void iniciarCaptura() {
        try {
            // Reiniciar valores
            capturando = true;
            pausado = false;
            distanciaTotalMetros = 0f;
            contadorPuntos = 0;
            ultimaUbicacion = null;
            tiempoAcumulado = 0L;

            tvDistancia.setText("0 m");
            tvPuntos.setText("0");
            tvCronometro.setText("00:00:00");
            tvEstadoGps.setText("Estado: Buscando señal GPS...");

            etNombreTrayecto.setEnabled(false);
            btnIniciar.setEnabled(false);
            btnPausar.setEnabled(true);
            btnPausar.setText("Pausar");
            btnDetener.setEnabled(true);

            // Arrancar cronómetro
            tiempoInicio = SystemClock.elapsedRealtime();
            handlerCronometro.post(runnableCronometro);

            // Solicitar actualizaciones cada 3 segundos o cada 3 metros
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    3000,
                    3,
                    locationListener
            );

            // También escuchar proveedor de red como respaldo en interiores
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        3000,
                        3,
                        locationListener
                );
            }

            Toast.makeText(this, "Grabando trayecto: " + nombreTrayecto, Toast.LENGTH_SHORT).show();

        } catch (SecurityException e) {
            Toast.makeText(this, "Error de permisos GPS: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void configurarListenerGps() {
        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                // Si no está capturando o está en pausa, ignorar el punto
                if (!capturando || pausado) {
                    return;
                }

                double latitud = location.getLatitude();
                double longitud = location.getLongitude();

                tvEstadoGps.setText("Estado: Capturando ubicación...");
                tvCoordenadas.setText(String.format(Locale.getDefault(),
                        "Latitud: %.6f | Longitud: %.6f", latitud, longitud));

                // Calcular distancia respecto al punto anterior
                if (ultimaUbicacion != null) {
                    float distanciaTramo = ultimaUbicacion.distanceTo(location);
                    // Filtro básico para evitar saltos irreales por ruido del GPS
                    if (distanciaTramo >= 1.0f && distanciaTramo < 500.0f) {
                        distanciaTotalMetros += distanciaTramo;
                    }
                }
                ultimaUbicacion = location;
                actualizarTextoDistancia();

                // Enviar coordenada al servidor
                enviarCoordenadaAlServidor(latitud, longitud);
            }

            @Override
            public void onProviderDisabled(@NonNull String provider) {
                if (capturando) {
                    tvEstadoGps.setText("Estado: GPS desactivado, enciéndelo");
                }
            }
        };
    }

    private void actualizarTextoDistancia() {
        if (distanciaTotalMetros < 1000) {
            tvDistancia.setText(String.format(Locale.getDefault(), "%.0f m", distanciaTotalMetros));
        } else {
            float km = distanciaTotalMetros / 1000f;
            tvDistancia.setText(String.format(Locale.getDefault(), "%.2f km", km));
        }
    }

    private void enviarCoordenadaAlServidor(double latitud, double longitud) {
        WebApiAdapter.getApiService()
                .guardarCoordenada(usuarioActual, nombreTrayecto, latitud, longitud)
                .enqueue(new Callback<CoordenadaResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<CoordenadaResponse> call, @NonNull Response<CoordenadaResponse> response) {
                        if (response.isSuccessful() && capturando && !pausado) {
                            contadorPuntos++;
                            tvPuntos.setText(String.valueOf(contadorPuntos));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<CoordenadaResponse> call, @NonNull Throwable t) {
                        tvEstadoGps.setText("Estado: Error de red al guardar punto");
                    }
                });
    }

    private void detenerCaptura() {
        capturando = false;
        pausado = false;
        handlerCronometro.removeCallbacks(runnableCronometro);

        if (locationManager != null && locationListener != null) {
            locationManager.removeUpdates(locationListener);
        }

        etNombreTrayecto.setEnabled(true);
        btnIniciar.setEnabled(true);
        btnPausar.setEnabled(false);
        btnPausar.setText("Pausar");
        btnDetener.setEnabled(false);
        tvEstadoGps.setText("Estado: Trayecto finalizado (" + contadorPuntos + " puntos guardados)");

        Toast.makeText(this, "Trayecto guardado con éxito", Toast.LENGTH_LONG).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                iniciarCaptura();
            } else {
                Toast.makeText(this, "Se necesita permiso de ubicación para capturar la ruta", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handlerCronometro.removeCallbacks(runnableCronometro);
        if (locationManager != null && locationListener != null) {
            locationManager.removeUpdates(locationListener);
        }
    }
}