package mx.edu.uth.gps_360.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import mx.edu.uth.gps_360.R;
import mx.edu.uth.gps_360.dto.AccesoResponse;
import mx.edu.uth.gps_360.ws.WebApiAdapter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    Button btnLogin;
    EditText etUsername, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        btnLogin = findViewById(R.id.btnLogin);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);

        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            validarAcceso(user, pass);
        });
    }

    private void validarAcceso(String user, String pass) {
        WebApiAdapter.getApiService().validaAcceso(user, pass).enqueue(new Callback<AccesoResponse>() {
            @Override
            public void onResponse(Call<AccesoResponse> call, Response<AccesoResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AccesoResponse acceso = response.body();
                    if (acceso.isAcceso()) {
                        Intent intent = new Intent(LoginActivity.this, MenuActivity.class);
                        intent.putExtra("username", user);
                        intent.putExtra("password", pass);
                        
                        // Construir el nombre completo de forma segura
                        String nombreCompleto = acceso.getNombre();
                        if (!acceso.getApellidoPaterno().isEmpty()) {
                            nombreCompleto += " " + acceso.getApellidoPaterno();
                        }
                        
                        intent.putExtra("nombre", nombreCompleto.trim());
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Acceso denegado: " + acceso.getMensaje(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Error en la respuesta del servidor", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AccesoResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
