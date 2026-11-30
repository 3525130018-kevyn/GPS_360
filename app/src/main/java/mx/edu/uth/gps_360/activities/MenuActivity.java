package mx.edu.uth.gps_360.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import mx.edu.uth.gps_360.ListaTrayectosActivity;
import mx.edu.uth.gps_360.R;

public class MenuActivity extends AppCompatActivity {

    private String username;
    private String password;
    private String nombre;

    private Button btnRoutes, btnMaps, btnProfile;
    private android.widget.TextView tvNombreUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);

        // Configuración de Insets para el diseño EdgeToEdge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Recuperar datos del Intent (Username, Password, Nombre)
        Intent intentDestino = getIntent();
        if (intentDestino.getExtras() != null) {
            username = intentDestino.getStringExtra("username");
            password = intentDestino.getStringExtra("password");
            nombre = intentDestino.getStringExtra("nombre");
        }

        // Mostrar Toast de bienvenida si la sesión existe
        if (username != null) {
            Toast.makeText(this, "Sesión iniciada: " + username, Toast.LENGTH_LONG).show();
        }

        tvNombreUsuario = findViewById(R.id.tvNombreUsuario);
        
        // Limpieza profunda para evitar "null null"
        String nombreLimpio = "";
        if (nombre != null) {
            nombreLimpio = nombre.replace("null", "").trim();
        }
        
        if (!nombreLimpio.isEmpty()) {
            tvNombreUsuario.setText("Bienvenido, " + nombreLimpio);
        } else if (username != null) {
            tvNombreUsuario.setText("Bienvenido, " + username.replace("null", "").trim());
        } else {
            tvNombreUsuario.setText("Bienvenido");
        }

        // Inicializar los botones del layout existente
        btnRoutes = findViewById(R.id.btnRoutes);
        btnMaps = findViewById(R.id.btnMaps);
        btnProfile = findViewById(R.id.btnProfile);

        // Adaptar la lógica de navegación a los botones
        btnRoutes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navega a Lista de Trayectos pasando el usuario
                Intent intent = new Intent(MenuActivity.this, ListaTrayectosActivity.class);
                intent.putExtra("usuario", username);
                intent.putExtra("nombre", nombre);
                startActivity(intent);
            }
        });

        btnMaps.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Aquí podrías agregar la navegación a trayectoActivity si existiera
                Toast.makeText(MenuActivity.this, "Módulo de Mapas seleccionado", Toast.LENGTH_SHORT).show();
            }
        });

        btnProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MenuActivity.this, "Perfil de: " + (nombre != null ? nombre : username), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
