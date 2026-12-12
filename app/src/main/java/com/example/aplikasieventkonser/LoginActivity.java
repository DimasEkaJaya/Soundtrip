package com.example.aplikasieventkonser;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView tvForgotPassword;

    private static final String URL_LOGIN = Config.URL_LOGIN;
    private static final String URL_FORGOT_PASSWORD = Config.URL_FORGOT_PASSWORD;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sessionPref = getSharedPreferences("UserSession", MODE_PRIVATE);
        if (sessionPref.getBoolean("isLoggedIn", false)) {
            String role = sessionPref.getString("userRole", "user");
            redirectBasedOnRole(role);
            return;
        }

        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        btnLogin.setOnClickListener(v -> {
            String user = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Masukkan Email/Username dan Password!", Toast.LENGTH_SHORT).show();
            } else {
                prosesLogin(user, pass);
            }
        });

        tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());
    }

    private void showForgotPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Reset Password (Demo)");

        // Menggunakan layout dialog yang sudah diperbarui dengan input password baru
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_forgot_password, null);
        final EditText etForgotEmail = view.findViewById(R.id.etForgotEmail);
        final EditText etNewPassword = view.findViewById(R.id.etNewPassword);
        builder.setView(view);

        builder.setPositiveButton("Simpan Password Baru", (dialog, which) -> {
            String email = etForgotEmail.getText().toString().trim();
            String newPass = etNewPassword.getText().toString().trim();

            if (email.isEmpty() || newPass.isEmpty()) {
                Toast.makeText(this, "Email dan Password baru harus diisi", Toast.LENGTH_SHORT).show();
            } else {
                prosesForgotPassword(email, newPass);
            }
        });

        builder.setNegativeButton("Batal", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    private void prosesForgotPassword(String email, String newPassword) {
        StringRequest request = new StringRequest(Request.Method.POST, URL_FORGOT_PASSWORD,
                response -> {
                    Toast.makeText(this, response, Toast.LENGTH_LONG).show();
                },
                error -> Toast.makeText(this, "Koneksi gagal", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("email", email);
                params.put("new_password", newPassword);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private void prosesLogin(String user, String pass) {
        StringRequest request = new StringRequest(Request.Method.POST, URL_LOGIN,
                response -> {
                    String res = response.trim();
                    if (res.startsWith("success")) {
                        try {
                            String[] parts = res.split("\\|");
                            String name    = parts[1];
                            String role    = parts[2].toLowerCase().trim();
                            int userId     = Integer.parseInt(parts[3]);
                            String email   = parts[4];
                            String address = (parts.length > 5) ? parts[5] : "";

                            SharedPreferences.Editor editor = getSharedPreferences("UserSession", MODE_PRIVATE).edit();
                            editor.putBoolean("isLoggedIn", true);
                            editor.putString("userName",    name);
                            editor.putString("userRole",    role);
                            editor.putString("userEmail",   email);
                            editor.putString("userAddress", address);
                            editor.putInt("user_id",        userId);
                            editor.apply();

                            getSharedPreferences("LoginPrefs", MODE_PRIVATE).edit()
                                    .putInt("user_id", userId).apply();

                            Toast.makeText(this, "Login Berhasil! Halo " + name, Toast.LENGTH_SHORT).show();
                            redirectBasedOnRole(role);

                        } catch (Exception e) {
                            Toast.makeText(this, "Gagal memproses data server", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, res, Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Gagal konek ke laptop! Cek IP", Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_user", user);
                params.put("password", pass);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private void redirectBasedOnRole(String role) {
        if (role.equalsIgnoreCase("admin")) {
            startActivity(new Intent(this, AdminActivity.class));
        } else {
            startActivity(new Intent(this, HomeActivity.class));
        }
        finish();
    }
}
