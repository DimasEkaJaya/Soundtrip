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

public class WishlistActivity extends AppCompatActivity {

    private RecyclerView rvWishlist;
    private UserEventAdapter adapter;
    private List<EventModel> favoriteList = new ArrayList<>();
    private TextView txtCount;

    private String URL_WISHLIST = Config.URL_MANAGE_WISHLIST;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_wishlist);

        txtCount = findViewById(R.id.txtCountWishlist);
        rvWishlist = findViewById(R.id.rvWishlist);
        if (rvWishlist != null) {
            rvWishlist.setLayoutManager(new LinearLayoutManager(this));
        }

        setupBottomNav();
    }

    private void loadWishlistData() {
        int userId = getSharedPreferences("LoginPrefs", MODE_PRIVATE).getInt("user_id", 0);

        StringRequest request = new StringRequest(Request.Method.POST, URL_WISHLIST,
                response -> {
                    try {
                        favoriteList.clear();
                        JSONArray array = new JSONArray(response);
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            
                            // FIX: 12 Parameter (id, title, artist, price, date, time, location, category, description, image, stock, status)
                            favoriteList.add(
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
                                            obj.optString("status", "active")
                                    )
                            );
                        }

                        adapter = new UserEventAdapter(this, favoriteList);
                        rvWishlist.setAdapter(adapter);
                        txtCount.setText(favoriteList.size() + " Items");

                    } catch (Exception e) {
                        e.printStackTrace();
                        txtCount.setText("0 Items");
                    }
                },
                error -> Toast.makeText(this, "Gagal konek database", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("operation", "read");
                p.put("user_id", String.valueOf(userId));
                return p;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private void setupBottomNav() {
        BottomNavigationView nav = findViewById(R.id.bottomNavigation);
        if (nav == null) return;
        nav.setSelectedItemId(R.id.nav_wishlist);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_wishlist) return true;
            Intent intent = null;
            if (id == R.id.nav_explore) {
                intent = new Intent(this, HomeActivity.class);
            } else if (id == R.id.nav_tickets) {
                intent = new Intent(this, TicketActivity.class);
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

    @Override
    protected void onResume() {
        super.onResume();
        loadWishlistData();
    }
}
