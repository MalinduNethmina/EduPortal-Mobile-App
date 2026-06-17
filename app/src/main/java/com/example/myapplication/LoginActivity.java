package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    TextInputEditText etEmail, etPassword;
    MaterialButton btnLogin;
    TextView tvRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail    = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin   = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        btnLogin.setOnClickListener(v -> {
            String email    = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            btnLogin.setEnabled(false);
            btnLogin.setText("Logging in...");

            Map<String, String> body = new HashMap<>();
            body.put("email", email);
            body.put("password", password);

            ApiClient.getApi().login(body).enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                    btnLogin.setEnabled(true);
                    btnLogin.setText("LOGIN");

                    if (response.isSuccessful() && response.body() != null) {
                        Map<String, Object> data = response.body();
                        boolean success = Boolean.TRUE.equals(data.get("success"));

                        if (success) {
                            String role = (String) data.get("role");
                            String name = (String) data.get("name");

                            SharedPreferences prefs = getSharedPreferences("StudentApp", MODE_PRIVATE);
                            prefs.edit()
                                    .putString("loggedEmail", email)
                                    .putString("role", role)
                                    .putString("userRole", role)
                                    .putString("loggedName", name)
                                    .apply();

                            Intent intent = new Intent(LoginActivity.this,
                                    "admin".equals(role) ? AdminDashboardActivity.class : StudentDashboardActivity.class);
                            startActivity(intent);
                            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                            finish();

                        } else {
                            String msg = (String) data.get("message");
                            if ("pending".equals(msg)) {
                                Toast.makeText(LoginActivity.this, "⏳ Account pending admin approval", Toast.LENGTH_LONG).show();
                            } else if ("rejected".equals(msg)) {
                                Toast.makeText(LoginActivity.this, "❌ Registration rejected. Contact admin.", Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(LoginActivity.this, "❌ Invalid email or password", Toast.LENGTH_SHORT).show();
                                shake(btnLogin);
                            }
                        }
                    } else {
                        Toast.makeText(LoginActivity.this, "❌ Server error", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    btnLogin.setEnabled(true);
                    btnLogin.setText("LOGIN");
                    Toast.makeText(LoginActivity.this, "❌ Cannot connect to server. Check WiFi.", Toast.LENGTH_LONG).show();
                }
            });
        });

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
        });
    }

    void shake(View v) {
        v.animate().translationX(10f).setDuration(50).withEndAction(() ->
                v.animate().translationX(-10f).setDuration(50).withEndAction(() ->
                        v.animate().translationX(0f).setDuration(50).start()
                ).start()
        ).start();
    }
}