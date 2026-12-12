package com.example.aplikasieventkonser;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private MaterialButton btnAction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.viewPagerOnboarding);
        btnAction = findViewById(R.id.btnOnboardingAction);

        List<OnboardingItem> items = new ArrayList<>();
        items.add(new OnboardingItem(R.drawable.banner_pestapora, "Cari Konser", "Temukan konser musik impianmu dengan mudah."));
        items.add(new OnboardingItem(R.drawable.banner_soundsproject, "Bayar Cepat", "Sistem pembayaran aman dengan QRIS dan VA."));
        items.add(new OnboardingItem(R.drawable.banner_tulus, "E-Tiket Instant", "Dapatkan tiketmu langsung setelah pembayaran sukses."));

        viewPager.setAdapter(new OnboardingAdapter(items));

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (position == items.size() - 1) {
                    btnAction.setText("Mulai Sekarang");
                } else {
                    btnAction.setText("Lanjut");
                }
            }
        });

        btnAction.setOnClickListener(v -> {
            if (viewPager.getCurrentItem() + 1 < items.size()) {
                viewPager.setCurrentItem(viewPager.getCurrentItem() + 1);
            } else {
                // TANDAI BAHWA USER SUDAH PERNAH LIHAT ONBOARDING
                getSharedPreferences("AppPrefs", MODE_PRIVATE).edit()
                        .putBoolean("isFirstRun", false).apply();

                startActivity(new Intent(this, HomeActivity.class));
                finish();
            }
        });
    }

    // Model & Adapter Sederhana
    class OnboardingItem {
        int img; String title, desc;
        OnboardingItem(int img, String title, String desc) { this.img = img; this.title = title; this.desc = desc; }
    }

    class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.ViewHolder> {
        List<OnboardingItem> items;
        OnboardingAdapter(List<OnboardingItem> items) { this.items = items; }
        @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            return new ViewHolder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_onboarding, p, false));
        }
        @Override public void onBindViewHolder(@NonNull ViewHolder h, int p) {
            h.img.setImageResource(items.get(p).img);
            h.title.setText(items.get(p).title);
            h.desc.setText(items.get(p).desc);
        }
        @Override public int getItemCount() { return items.size(); }
        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView img; TextView title, desc;
            ViewHolder(View v) { super(v); img = v.findViewById(R.id.imgOnboarding); title = v.findViewById(R.id.txtOnboardingTitle); desc = v.findViewById(R.id.txtOnboardingDesc); }
        }
    }
}