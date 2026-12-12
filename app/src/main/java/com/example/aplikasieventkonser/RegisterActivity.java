package com.example.aplikasieventkonser;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etFullName, etEmail, etPassword;
    private MaterialButton btnCreateAccount;
    private TextView txtGoToLogin;

    private static final String URL_REGISTER = Config.URL_REGISTER;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPref = getSharedPreferences("UserSession", MODE_PRIVATE);
        if (sharedPref.getBoolean("isLoggedIn", false)) {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
            return;
        }

        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_register);

        etFullName       = findViewById(R.id.etFullName);
        etEmail          = findViewById(R.id.etEmail);
        etPassword       = findViewById(R.id.etPassword);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        txtGoToLogin     = findViewById(R.id.txtGoToLogin);

        txtGoToLogin.setOnClickListener(v ->
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class))
        );

        btnCreateAccount.setOnClickListener(v -> {
            String nameInput     = etFullName.getText().toString().trim();
            String emailInput    = etEmail.getText().toString().trim();
            String passwordInput = etPassword.getText().toString().trim();

            if (nameInput.isEmpty() || emailInput.isEmpty() || passwordInput.isEmpty()) {
                Toast.makeText(this, "Harap isi semua kolom!", Toast.LENGTH_SHORT).show();
            } else {
                registerUser(nameInput, emailInput, passwordInput);
            }
        });
    }

    private void registerUser(String name, String email, String password) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_REGISTER,
                response -> {
                    String res = response.trim();

                    // ✅ Tangani response: "success|user_id"
                    if (res.startsWith("success")) {
                        try {
                            String[] parts = res.split("\\|");
                            int userId = (parts.length > 1) ? Integer.parseInt(parts[1].trim()) : 0;

                            // ✅ Simpan UserSession
                            getSharedPreferences("UserSession", MODE_PRIVATE).edit()
                                    .clear()
                                    .putBoolean("isLoggedIn", true)
                                    .putString("userName",    name)
                                    .putString("userEmail",   email)
                                    .apply();

                            // ✅ Simpan user_id ke LoginPrefs (WAJIB untuk wishlist!)
                            getSharedPreferences("LoginPrefs", MODE_PRIVATE).edit()
                                    .clear()
                                    .putInt("user_id", userId)
                                    .apply();

                            Toast.makeText(this, "Pendaftaran Berhasil!", Toast.LENGTH_SHORT).show();

                            Intent intent = new Intent(this, HomeActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();

                        } catch (Exception e) {
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Gagal: " + res, Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(this, "Koneksi Gagal! Cek IP Laptop", Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("fullname", name);
                params.put("email",    email);
                params.put("password", password);
                return params;
            }
        };

        stringRequest.setRetryPolicy(new com.android.volley.DefaultRetryPolicy(
                10000,
                com.android.volley.DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                com.android.volley.DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        Volley.newRequestQueue(this).add(stringRequest);
    }
}
