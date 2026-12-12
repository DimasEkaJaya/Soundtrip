package com.example.aplikasieventkonser;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TicketActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView txtEmptyMessage;
    private BottomNavigationView nav;
    private int userId;

    private static final String URL_GET_TICKETS = Config.URL_GET_TICKET;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_ticket);

        recyclerView = findViewById(R.id.recyclerView);
        txtEmptyMessage = findViewById(R.id.txtEmptyMessage);
        nav = findViewById(R.id.bottomNavigation);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();

        SharedPreferences userSession = getSharedPreferences("UserSession", MODE_PRIVATE);
        boolean isLoggedIn = userSession.getBoolean("isLoggedIn", false);
        userId = userSession.getInt("user_id", 0);

        if (userId == 0) {
            userId = getSharedPreferences("LoginPrefs", MODE_PRIVATE).getInt("user_id", 0);
        }

        if (!isLoggedIn || userId == 0) {
            if (nav != null) nav.setVisibility(View.GONE);
            showEmptyState();
            return;
        }

        if (nav != null) {
            nav.setVisibility(View.VISIBLE);
            nav.setSelectedItemId(R.id.nav_tickets);
        }

        loadTicketsFromServer();
    }

    private void loadTicketsFromServer() {
        StringRequest request = new StringRequest(Request.Method.POST, URL_GET_TICKETS,
                response -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        List<Ticket> daftarTiket = new ArrayList<>();

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);

                            // 1. Ambil ID dari database (Pastikan PHP Anda mengirimkan id_tiket dan id_event)
                            int idTiket = obj.optInt("id_tiket");
                            int idEvent = obj.optInt("id_event");

                            // 2. Ambil detail event
                            String evTitle = obj.optString("title");
                            String evDate = obj.optString("date");
                            String evTime = obj.optString("time") + " WIB";
                            String evLocation = obj.optString("location");
                            String imageName = obj.optString("image_name");
                            String status = obj.optString("status", "active");

                            // 3. Masukkan ke constructor baru (8 parameter)
                            int quantity = obj.optInt("quantity");
                            int totalPrice = obj.optInt("total_price");

                            daftarTiket.add(new Ticket(
                                    idTiket,
                                    idEvent,
                                    quantity,
                                    totalPrice,
                                    evTitle,
                                    evDate,
                                    evTime,
                                    evLocation,
                                    status,
                                    imageName
                            ));
                        }

                        if (daftarTiket.isEmpty()) {
                            showEmptyState();
                        } else {
                            recyclerView.setVisibility(View.VISIBLE);
                            txtEmptyMessage.setVisibility(View.GONE);
                            recyclerView.setAdapter(new TicketAdapter(this, daftarTiket));
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        showEmptyState();
                    }
                },
                error -> {
                    Toast.makeText(this, "Gagal memuat data tiket", Toast.LENGTH_SHORT).show();
                    showEmptyState();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("user_id", String.valueOf(userId));
                return p;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private void showEmptyState() {
        if (recyclerView != null) recyclerView.setVisibility(View.GONE);
        if (txtEmptyMessage != null) {
            txtEmptyMessage.setVisibility(View.VISIBLE);
            txtEmptyMessage.setText("Kamu belum memiliki tiket.\nSilakan beli tiket di menu Explore.");
        }
    }

    private void setupBottomNav() {
        if (nav == null) return;
        nav.setSelectedItemId(R.id.nav_tickets);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_tickets) return true;

            Intent intent = null;
            if (id == R.id.nav_explore) {
                intent = new Intent(this, HomeActivity.class);
            } else if (id == R.id.nav_wishlist) {
                intent = new Intent(this, WishlistActivity.class);
            } else if (id == R.id.nav_profile) {
                intent = new Intent(this, ProfileActivity.class);
            }

            if (intent != null) {
                startActivity(intent);
                overridePendingTransition(0, 0);
                finish();
            }
            return true;
        });
    }
}
