package com.example.aplikasieventkonser;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;


public class ETicketDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_eticket_detail);

        // Inisialisasi langsung sebagai variabel lokal (menghilangkan warning)
        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvArtist = findViewById(R.id.tvDetailArtist);
        TextView tvDate = findViewById(R.id.tvDetailDate);
        TextView tvTime = findViewById(R.id.tvDetailTime);
        TextView tvLocation = findViewById(R.id.tvDetailLocation);
        TextView tvTicketCode = findViewById(R.id.tvDetailTicketCode);
        TextView tvSection = findViewById(R.id.tvDetailSection);

        if (getIntent().hasExtra("EVENT_TITLE")) {
            tvTitle.setText(getIntent().getStringExtra("EVENT_TITLE"));
            tvArtist.setText(getIntent().getStringExtra("EVENT_ARTIST"));
            tvDate.setText(getIntent().getStringExtra("EVENT_DATE"));
            tvTime.setText(getIntent().getStringExtra("EVENT_TIME"));
            tvLocation.setText(getIntent().getStringExtra("EVENT_LOCATION"));
            tvTicketCode.setText(getIntent().getStringExtra("TICKET_CODE"));
            tvSection.setText("Festival / Gate A");
        }

        findViewById(R.id.btnBackDetail).setOnClickListener(v -> finish());
    }
}