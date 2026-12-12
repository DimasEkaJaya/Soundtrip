package com.example.aplikasieventkonser;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends AppCompatActivity {

    private LinearLayout layoutLogged, layoutGuest;
    private SharedPreferences pref;
    private ImageView imgProfileDetail;

    private static final String URL_PHOTO = Config.URL_UPLOADS_PROFILES;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_profile);

        pref = getSharedPreferences("UserSession", MODE_PRIVATE);

        layoutLogged = findViewById(R.id.layoutProfileLogged);
        layoutGuest = findViewById(R.id.layoutProfileGuest);
        imgProfileDetail = findViewById(R.id.imgProfileDetail);

        refreshProfileUI();

        MaterialButton btnLoginRegister = findViewById(R.id.btnLoginRegister);
        if (btnLoginRegister != null) {
            btnLoginRegister.setOnClickListener(v ->
                    startActivity(new Intent(this, LoginActivity.class))
            );
        }

        View btnEdit = findViewById(R.id.btnMenuEditProfile);
        if (btnEdit != null) {
            btnEdit.setOnClickListener(v ->
                    startActivity(new Intent(this, EditProfileActivity.class))
            );
        }

        View btnTickets = findViewById(R.id.btnMenuTickets);
        if (btnTickets != null) {
            btnTickets.setOnClickListener(v -> {
                Intent intent = new Intent(this, TicketActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
            });
        }

        View btnLogout = findViewById(R.id.btnMenuLogout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> prosesLogout());
        }

        setupBottomNav();
    }

    private void prosesLogout() {
        int userId = getSharedPreferences("LoginPrefs", MODE_PRIVATE).getInt("user_id", 0);

        getSharedPreferences("UserSession", MODE_PRIVATE).edit().clear().apply();
        getSharedPreferences("LoginPrefs", MODE_PRIVATE).edit().clear().apply();

        if (userId != 0) {
            getSharedPreferences("TicketPrefs_" + userId, MODE_PRIVATE).edit().clear().apply();
        }

        getSharedPreferences("TicketPrefs", MODE_PRIVATE).edit().clear().apply();

        Toast.makeText(this, "Berhasil Logout", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void refreshProfileUI() {
        boolean isLoggedIn = pref.getBoolean("isLoggedIn", false);

        if (isLoggedIn) {
            if (layoutLogged != null) layoutLogged.setVisibility(View.VISIBLE);
            if (layoutGuest != null) layoutGuest.setVisibility(View.GONE);

            String name = pref.getString("userName", "Nama Pengguna");
            String email = pref.getString("userEmail", "email@anda.com");
            String photo = pref.getString("userPhoto", "");

            TextView txtName = findViewById(R.id.txtProfileName);
            TextView txtEmail = findViewById(R.id.txtProfileEmail);

            if (txtName != null) txtName.setText(name);
            if (txtEmail != null) txtEmail.setText(email);

            loadProfilePhoto(photo);
        } else {
            if (layoutLogged != null) layoutLogged.setVisibility(View.GONE);
            if (layoutGuest != null) layoutGuest.setVisibility(View.VISIBLE);

            if (imgProfileDetail != null) {
                imgProfileDetail.setImageDrawable(null);
            }
        }
    }

    private void loadProfilePhoto(String photoName) {
        if (imgProfileDetail == null) return;

        if (photoName == null || photoName.trim().isEmpty()) {
            imgProfileDetail.setImageDrawable(null);
            return;
        }

        Glide.with(this)
                .load(URL_PHOTO + photoName)
                .placeholder(android.R.color.transparent)
                .error(android.R.color.transparent)
                .into(imgProfileDetail);
    }

    private void setupBottomNav() {
        BottomNavigationView nav = findViewById(R.id.bottomNavigation);
        if (nav == null) return;

        nav.setSelectedItemId(R.id.nav_profile);

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_profile) {
                return true;
            }

            Intent intent = null;

            if (id == R.id.nav_explore) {
                intent = new Intent(this, HomeActivity.class);
            } else if (id == R.id.nav_tickets) {
                intent = new Intent(this, TicketActivity.class);
            } else if (id == R.id.nav_wishlist) {
                intent = new Intent(this, WishlistActivity.class);
            }

            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                overridePendingTransition(0, 0);
                finish();
                return true;
            }

            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshProfileUI();
    }
}
