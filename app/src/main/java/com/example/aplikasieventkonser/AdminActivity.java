package com.example.aplikasieventkonser;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminActivity extends AppCompatActivity {

    RecyclerView rv;
    AdminEventAdapter adapter;
    List<EventModel> eventList = new ArrayList<>();

    String URL_MANAGE = Config.URL_MANAGE_EVENTS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_admin);

        rv = findViewById(R.id.rvAdminEvents);
        rv.setLayoutManager(new LinearLayoutManager(this));

        ImageView btnLogout = findViewById(R.id.btnLogoutAdmin);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
                pref.edit().clear().apply();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            });
        }

        findViewById(R.id.btnAddEvent).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEventActivity.class);
            intent.putExtra("isEdit", false);
            startActivity(intent);
        });

        findViewById(R.id.cardReport).setOnClickListener(v -> {
            Intent intent = new Intent(this, AdminReportActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        StringRequest req = new StringRequest(Request.Method.POST, URL_MANAGE,
                response -> {
                    try {
                        eventList.clear();
                        JSONArray array = new JSONArray(response);
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            eventList.add(
                                    new EventModel(
                                            obj.optString("id", ""),
                                            obj.optString("title", ""),
                                            obj.optString("artist", ""),
                                            obj.optString("price", ""),
                                            obj.optString("date", ""),
                                            obj.optString("time", ""),
                                            obj.optString("location", ""),
                                            obj.optString("category", ""),
                                            obj.optString("description", ""),
                                            obj.optString("image_name", ""),
                                            obj.optString("stock", "0"),
                                            obj.optString("status", "active") // Parse status
                                    )
                            );
                        }

                        adapter = new AdminEventAdapter(this, eventList, new AdminEventAdapter.OnActionClickListener() {
                            @Override
                            public void onEdit(EventModel model) {
                                Intent intent = new Intent(AdminActivity.this, AddEventActivity.class);
                                intent.putExtra("isEdit", true);
                                intent.putExtra("event_data", model);
                                startActivity(intent);
                            }

                            @Override
                            public void onDelete(String id) {
                                deleteData(id);
                            }
                        });
                        rv.setAdapter(adapter);
                    } catch (Exception e) {
                        eventList.clear();
                        if (adapter != null) adapter.notifyDataSetChanged();
                    }
                },
                error -> Toast.makeText(this, "Server Offline / IP Salah", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("operation", "read");
                p.put("role", "admin"); // Beritahu server ini admin
                return p;
            }
        };

        Volley.newRequestQueue(this).add(req);
    }

    private void deleteData(String id) {
        StringRequest req = new StringRequest(Request.Method.POST, URL_MANAGE,
                response -> {
                    if (response.contains("success")) {
                        Toast.makeText(this, "Event Berhasil Dihapus", Toast.LENGTH_SHORT).show();
                        loadData();
                    }
                },
                error -> Toast.makeText(this, "Gagal Hapus Jaringan", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("operation", "delete");
                p.put("id", id);
                return p;
            }
        };

        Volley.newRequestQueue(this).add(req);
    }
}