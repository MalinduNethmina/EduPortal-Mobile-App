package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    TextInputEditText etName, etStudentId, etEmail, etPassword;
    MaterialButton btnRegister;
    TextView tvLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName      = findViewById(R.id.etName);
        etStudentId = findViewById(R.id.etStudentId);
        etEmail     = findViewById(R.id.etEmail);
        etPassword  = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin     = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> {
            String name      = etName.getText().toString().trim();
            String studentId = etStudentId.getText().toString().trim();
            String email     = etEmail.getText().toString().trim();
            String password  = etPassword.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            btnRegister.setEnabled(false);
            btnRegister.setText("Registering...");

            Map<String, String> body = new HashMap<>();
            body.put("name", name);
            body.put("email", email);
            body.put("password", password);
            body.put("student_id", studentId);

            ApiClient.getApi().register(body).enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                    btnRegister.setEnabled(true);
                    btnRegister.setText("REGISTER");

                    if (response.isSuccessful() && response.body() != null) {
                        Map<String, Object> data = response.body();
                        boolean success = Boolean.TRUE.equals(data.get("success"));

                        if (success) {
                            Toast.makeText(RegisterActivity.this,
                                    "✅ Registered! Wait for admin approval.", Toast.LENGTH_LONG).show();
                            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                            finish();
                        } else {
                            String msg = (String) data.get("message");
                            Toast.makeText(RegisterActivity.this, "❌ " + msg, Toast.LENGTH_SHORT).show();
                        }
                    }
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    btnRegister.setEnabled(true);
                    btnRegister.setText("REGISTER");
                    Toast.makeText(RegisterActivity.this, "❌ Cannot connect to server.", Toast.LENGTH_LONG).show();
                }
            });
        });

        tvLogin.setOnClickListener(v -> finish());
    }
}