package com.example.aplikasieventkonser;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class EventDetailActivity extends AppCompatActivity {

    private boolean isFavorite = false;
    private SharedPreferences wishlistPref;
    private EventModel event;

    private TextView txtStock;
    private MaterialButton btnBuyTicket;

    private static final String URL_UPLOADS = Config.URL_UPLOADS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_event_detail);

        wishlistPref = getSharedPreferences("WishlistPrefs", MODE_PRIVATE);

        event = (EventModel) getIntent().getSerializableExtra("event_data");

        btnBuyTicket = findViewById(R.id.btnBuyTicket);
        txtStock = findViewById(R.id.txtStock);

        if (event != null) {
            setupUI();
            setupStockUI();

            btnBuyTicket.setOnClickListener(v -> {
                if (parseStock(event.stock) <= 0) {
                    return;
                }

                Intent intent = new Intent(EventDetailActivity.this, CheckoutActivity.class);
                intent.putExtra("event_data", event);
                startActivity(intent);
            });

            setupWishlist();
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void setupUI() {
        ((TextView) findViewById(R.id.txtDetailTitle)).setText(event.title);
        ((TextView) findViewById(R.id.txtDetailArtist)).setText(event.artist);

        TextView txtDetailPrice = findViewById(R.id.txtDetailPrice);
        txtDetailPrice.setText(formatPrice(event.price));

        ((TextView) findViewById(R.id.txtDetailDate)).setText(event.date);
        ((TextView) findViewById(R.id.txtDetailTime)).setText(event.time);
        ((TextView) findViewById(R.id.txtDetailLocation)).setText(event.location);
        ((TextView) findViewById(R.id.txtDetailDesc)).setText(event.description);

        ImageView imgBanner = findViewById(R.id.imgDetailBanner);
        loadEventImage(imgBanner, event.image_name);
    }

    private String formatPrice(String rawPrice) {
        if (rawPrice == null || rawPrice.trim().isEmpty()) {
            return "Rp 0";
        }

        try {
            String clean = rawPrice.replace("Rp", "")
                    .replace(".", "")
                    .replace(",", "")
                    .trim();

            int harga = Integer.parseInt(clean);

            NumberFormat formatRupiah = NumberFormat.getInstance(new Locale("id", "ID"));
            return "Rp " + formatRupiah.format(harga);

        } catch (Exception e) {
            return rawPrice.startsWith("Rp") ? rawPrice : "Rp " + rawPrice;
        }
    }

    private void setupStockUI() {
        int stock = parseStock(event.stock);

        if (txtStock != null) {
            txtStock.setText("Sisa tiket: " + stock);
        }

        if (btnBuyTicket != null) {
            if (stock <= 0) {
                btnBuyTicket.setEnabled(false);
                btnBuyTicket.setText("Tiket Habis");
            } else {
                btnBuyTicket.setEnabled(true);
                btnBuyTicket.setText("BELI TIKET");
            }
        }
    }

    private int parseStock(String stockValue) {
        if (stockValue == null) return 0;

        try {
            return Integer.parseInt(stockValue.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private void loadEventImage(ImageView imageView, String imageName) {
        if (imageName == null || imageName.trim().isEmpty()) {
            imageView.setImageResource(R.drawable.bg_siksakubur);
            return;
        }

        String name = imageName.trim();

        if (name.startsWith("http")) {
            Glide.with(this)
                    .load(name)
                    .placeholder(R.drawable.bg_siksakubur)
                    .error(R.drawable.bg_siksakubur)
                    .into(imageView);
            return;
        }

        String drawableName = name
                .replace(".png", "")
                .replace(".jpg", "")
                .replace(".jpeg", "");

        int resId = getResources().getIdentifier(drawableName, "drawable", getPackageName());

        if (resId != 0) {
            imageView.setImageResource(resId);
        } else {
            Glide.with(this)
                    .load(URL_UPLOADS + name)
                    .placeholder(R.drawable.bg_siksakubur)
                    .error(R.drawable.bg_siksakubur)
                    .into(imageView);
        }
    }

    private void setupWishlist() {
        ImageView btnLove = findViewById(R.id.btnWishlistHeart);

        isFavorite = wishlistPref.getBoolean("fav_" + event.id, false);
        updateHeartUI(btnLove);

        btnLove.setOnClickListener(v -> {
            isFavorite = !isFavorite;
            wishlistPref.edit().putBoolean("fav_" + event.id, isFavorite).apply();
            updateHeartUI(btnLove);
            syncWishlistToDB(isFavorite, event.id);
        });
    }

    private void syncWishlistToDB(boolean add, String idEvent) {
        int userId = getSharedPreferences("LoginPrefs", MODE_PRIVATE).getInt("user_id", 0);
        String URL_WISHLIST = Config.URL_MANAGE_WISHLIST;

        StringRequest request = new StringRequest(Request.Method.POST, URL_WISHLIST, r -> {}, e -> {}) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("operation", add ? "add" : "remove");
                p.put("user_id", String.valueOf(userId));
                p.put("event_id", idEvent);
                return p;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private void updateHeartUI(ImageView btnLove) {
        if (isFavorite) {
            btnLove.setImageResource(R.drawable.ic_heartfilled);
            btnLove.setColorFilter(Color.parseColor("#FF4B4B"));
        } else {
            btnLove.setImageResource(R.drawable.ic_heartoutline);
            btnLove.setColorFilter(Color.WHITE);
        }
    }
}
