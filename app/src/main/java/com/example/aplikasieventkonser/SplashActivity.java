package com.example.aplikasieventkonser;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Bisa pakai layout kosong atau layout logo splash screen kamu
        // setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> {
            SharedPreferences pref = getSharedPreferences("AppPrefs", MODE_PRIVATE);
            // Defaultnya 'true' karena baru pertama install
            boolean isFirstRun = pref.getBoolean("isFirstRun", true);

            if (isFirstRun) {
                // Tampilkan Onboarding ala Tokopedia
                startActivity(new Intent(SplashActivity.this, OnboardingActivity.class));
            } else {
                // Langsung masuk ke Home
                startActivity(new Intent(SplashActivity.this, HomeActivity.class));
            }
            finish(); // Tutup splash screen agar tidak bisa di-back
        }, 2000); // Munculkan logo selama 2 detik
    }
}