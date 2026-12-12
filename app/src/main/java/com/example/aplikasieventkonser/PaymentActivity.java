package com.example.aplikasieventkonser;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log; // Tambahkan ini
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class PaymentActivity extends AppCompatActivity {

    private int eventId, userId;
    private String title, total, location, category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_payment);

        // 1. Ambil User ID
        SharedPreferences loginPref = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        userId = loginPref.getInt("user_id", 0);

        // 2. Ambil Event ID
        eventId = getIntent().getIntExtra("EVENT_ID", 0);
        title = getIntent().getStringExtra("EVENT_TITLE");
        total = getIntent().getStringExtra("TOTAL_PRICE");
        location = getIntent().getStringExtra("EVENT_LOCATION");
        category = getIntent().getStringExtra("EVENT_CATEGORY");

        // DEBUG: Cek di Logcat (Tab di bawah Android Studio)
        Log.d("PAYMENT_DEBUG", "UserID: " + userId);
        Log.d("PAYMENT_DEBUG", "EventID: " + eventId);

        TextView txtTotal = findViewById(R.id.txtTotalPayment);
        TextView txtEvent = findViewById(R.id.txtPaymentEventTitle);
        if (txtTotal != null) txtTotal.setText(total);
        if (txtEvent != null) txtEvent.setText(title);

        findViewById(R.id.btnDonePayment).setOnClickListener(v -> {
            if (userId == 0 || eventId == 0) {
                Toast.makeText(this, "Data Error! User:" + userId + " Event:" + eventId, Toast.LENGTH_LONG).show();
                return;
            }
            sendPaymentToDB();
        });
    }

    private void sendPaymentToDB() {
        String url = Config.URL_CREATE_TICKET;

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getString("status").equals("success")) {
                            Toast.makeText(this, "Pembayaran Berhasil!", Toast.LENGTH_SHORT).show();
                            Intent next = new Intent(this, QrActivity.class);
                            next.putExtra("TICKET_CODE", json.getString("ticket_code"));
                            startActivity(next);
                            finish();
                        } else {
                            Toast.makeText(this, "Gagal: " + json.getString("message"), Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Format Server Salah", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Gagal konek server", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                // WAJIB KIRIM SEBAGAI STRING
                params.put("user_id", String.valueOf(userId));
                params.put("event_id", String.valueOf(eventId));
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }
}
