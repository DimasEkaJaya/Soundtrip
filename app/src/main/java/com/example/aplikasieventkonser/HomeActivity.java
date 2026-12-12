package com.example.aplikasieventkonser;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeActivity extends AppCompatActivity {

    private LinearLayout layoutUserActive;
    private MaterialButton btnSignInHome;
    private View btnLogout;
    private TextView txtUserName;
    private ViewPager2 viewPagerBanner;
    private EditText etEventSearch;
    private final Handler sliderHandler = new Handler();

    private RecyclerView rvUserEvents;
    private UserEventAdapter eventAdapter;
    private final List<EventModel> eventList = new ArrayList<>();

    private static final String TAG = "HomeActivity";
    private static final String URL_READ = Config.URL_MANAGE_EVENTS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_home);

        initViews();
        initArtistData();
        setupSearchLogic();
        checkLoginStatus();
        setupBottomNav();
        setupBannerSlider();
        fetchEventsFromDatabase();

        if (btnSignInHome != null) {
            btnSignInHome.setOnClickListener(v ->
                    startActivity(new Intent(this, RegisterActivity.class))
            );
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> showLogoutDialog());
        }
    }

    private void initViews() {
        layoutUserActive = findViewById(R.id.layoutUserActive);
        btnSignInHome = findViewById(R.id.btnSignInHome);
        btnLogout = findViewById(R.id.btnLogout);
        txtUserName = findViewById(R.id.txtUserName);
        viewPagerBanner = findViewById(R.id.viewPagerBanner);
        etEventSearch = findViewById(R.id.etEventSearch);

        rvUserEvents = findViewById(R.id.rvUserEvents);
        rvUserEvents.setLayoutManager(new LinearLayoutManager(this));

        eventAdapter = new UserEventAdapter(this, eventList);
        rvUserEvents.setAdapter(eventAdapter);
    }

    private void fetchEventsFromDatabase() {
        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_READ,
                response -> {
                    try {
                        eventList.clear();

                        JSONArray array = new JSONArray(response);

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);

                            EventModel event = new EventModel(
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
                            );

                            // Filter di sisi client sebagai pengaman tambahan
                            if (event.status.equalsIgnoreCase("active")) {
                                eventList.add(event);
                            }
                        }

                        eventAdapter.updateData(eventList);

                    } catch (Exception e) {
                        Log.e(TAG, "Gagal membaca data event", e);
                        Toast.makeText(this, "Gagal memuat data event", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Gagal koneksi server", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("operation", "read");
                p.put("role", "user"); // Request sebagai user
                return p;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private void setupSearchLogic() {
        if (etEventSearch == null) return;

        etEventSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    private void filterList(String query) {
        List<EventModel> filtered = new ArrayList<>();

        for (EventModel item : eventList) {
            if (item.title != null && item.artist != null) {
                if (item.title.toLowerCase().contains(query.toLowerCase())
                        || item.artist.toLowerCase().contains(query.toLowerCase())) {
                    filtered.add(item);
                }
            }
        }

        eventAdapter.updateData(filtered);
    }

    private void checkLoginStatus() {
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);

        boolean isLoggedIn = pref.getBoolean("isLoggedIn", false);
        String name = pref.getString("userName", "User");

        if (isLoggedIn) {
            if (layoutUserActive != null) layoutUserActive.setVisibility(View.VISIBLE);
            if (btnSignInHome != null) btnSignInHome.setVisibility(View.GONE);
            if (txtUserName != null) txtUserName.setText("Hi, " + name);
        } else {
            if (layoutUserActive != null) layoutUserActive.setVisibility(View.GONE);
            if (btnSignInHome != null) btnSignInHome.setVisibility(View.VISIBLE);
        }
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya", (dialog, witty) -> {
                    getSharedPreferences("UserSession", MODE_PRIVATE).edit().clear().apply();
                    getSharedPreferences("LoginPrefs", MODE_PRIVATE).edit().clear().apply();

                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void setupBottomNav() {
        BottomNavigationView nav = findViewById(R.id.bottomNavigation);
        if (nav == null) return;

        nav.setSelectedItemId(R.id.nav_explore);

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_explore) {
                return true;
            }

            Intent intent = null;

            if (id == R.id.nav_wishlist) {
                intent = new Intent(this, WishlistActivity.class);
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
        fetchEventsFromDatabase();
        sliderHandler.postDelayed(sliderRunnable, 3000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sliderHandler.removeCallbacks(sliderRunnable);
    }

    private void setupBannerSlider() {
        if (viewPagerBanner == null) return;

        List<SliderItem> sliderItems = new ArrayList<>();
        sliderItems.add(new SliderItem(R.drawable.banner_pestapora));
        sliderItems.add(new SliderItem(R.drawable.banner_soundsproject));
        sliderItems.add(new SliderItem(R.drawable.banner_tulus));

        viewPagerBanner.setAdapter(new SliderAdapter(sliderItems));
    }

    private final Runnable sliderRunnable = new Runnable() {
        @Override
        public void run() {
            if (viewPagerBanner != null && viewPagerBanner.getAdapter() != null) {
                int next = (viewPagerBanner.getCurrentItem() + 1)
                        % viewPagerBanner.getAdapter().getItemCount();

                viewPagerBanner.setCurrentItem(next);
                sliderHandler.postDelayed(this, 3000);
            }
        }
    };

    private void initArtistData() {
        setupArtist(R.id.art_siksakubur, "Siksa Kubur", R.drawable.art_siksakubur);
        setupArtist(R.id.art_burgerkill, "Burgerkill", R.drawable.art_burgerkill);
        setupArtist(R.id.art_thesigit, "The Sigit", R.drawable.art_thesigit);
        setupArtist(R.id.art_feast, ".Feast", R.drawable.art_feast);
        setupArtist(R.id.art_barasuara, "Barasuara", R.drawable.art_barasuara);
    }

    private void setupArtist(int id, String name, int img) {
        View v = findViewById(id);
        if (v == null) return;

        TextView txt = v.findViewById(R.id.txtArtistName);
        ImageView iv = v.findViewById(R.id.imgArtist);

        if (txt != null) txt.setText(name);
        if (iv != null) iv.setImageResource(img);
    }

    static class SliderItem {
        int image;

        SliderItem(int image) {
            this.image = image;
        }
    }

    static class SliderAdapter extends RecyclerView.Adapter<SliderAdapter.SliderViewHolder> {

        private final List<SliderItem> list;

        SliderAdapter(List<SliderItem> l) {
            this.list = l;
        }

        @NonNull
        @Override
        public SliderViewHolder onCreateViewHolder(@NonNull ViewGroup p, int v) {
            return new SliderViewHolder(
                    LayoutInflater.from(p.getContext())
                            .inflate(R.layout.item_slider, p, false)
            );
        }

        @Override
        public void onBindViewHolder(@NonNull SliderViewHolder h, int p) {
            h.img.setImageResource(list.get(p).image);
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        static class SliderViewHolder extends RecyclerView.ViewHolder {
            ImageView img;

            SliderViewHolder(View v) {
                super(v);
                img = v.findViewById(R.id.imageSlider);
            }
        }
    }
}