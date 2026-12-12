package com.example.aplikasieventkonser;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.NumberFormat;
import java.util.Locale;

public class AdminReportDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_report_detail);

        ImageView btnBack = findViewById(R.id.btnBackDetail);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Ambil data dari intent
        String invoice = getIntent().getStringExtra("INVOICE");
        String status = getIntent().getStringExtra("STATUS");
        String customer = getIntent().getStringExtra("CUSTOMER");
        String email = getIntent().getStringExtra("EMAIL");
        String userId = getIntent().getStringExtra("USER_ID");
        String event = getIntent().getStringExtra("EVENT");
        String ticketCode = getIntent().getStringExtra("TICKET_CODE");
        String date = getIntent().getStringExtra("DATE");
        int qty = getIntent().getIntExtra("QTY", 0);
        long total = getIntent().getLongExtra("TOTAL", 0);
        long refund = getIntent().getLongExtra("REFUND", 0);
        String cancelledAt = getIntent().getStringExtra("CANCEL_DATE");

        // Inisialisasi View
        TextView tvInvoice = findViewById(R.id.tvDetInvoice);
        TextView tvStatus = findViewById(R.id.tvDetStatus);
        TextView tvCustomer = findViewById(R.id.tvDetCustomer);
        TextView tvEmail = findViewById(R.id.tvDetEmail);
        TextView tvUserId = findViewById(R.id.tvDetUserId);
        TextView tvEvent = findViewById(R.id.tvDetEvent);
        TextView tvTicketCode = findViewById(R.id.tvDetTicketCode);
        TextView tvDate = findViewById(R.id.tvDetDate);
        TextView tvQty = findViewById(R.id.tvDetQty);
        TextView tvTotal = findViewById(R.id.tvDetTotal);

        // Set Data Utama
        if (tvInvoice != null) tvInvoice.setText(invoice);
        if (tvCustomer != null) tvCustomer.setText("Nama: " + customer);
        if (tvEmail != null) tvEmail.setText("Email: " + email);
        if (tvUserId != null) tvUserId.setText("ID User: " + userId);
        if (tvEvent != null) tvEvent.setText(event);
        if (tvTicketCode != null) tvTicketCode.setText("Kode Tiket: " + ticketCode);
        if (tvDate != null) tvDate.setText("Waktu: " + date);
        if (tvQty != null) tvQty.setText(qty + " Tiket");

        NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        if (tvTotal != null) {
            tvTotal.setText(rupiah.format(total).replace(",00", ""));
        }

        // Logika Status & Info Pembatalan
        if (status != null && tvStatus != null) {
            String s = status.trim().toUpperCase();
            if (s.equals("SUCCESS") || s.equals("ACTIVE") || s.equals("SUKSES")) {
                tvStatus.setText("TIKET AKTIF");
                tvStatus.setTextColor(Color.parseColor("#00E676"));
            } else if (s.contains("CANCEL") || s.contains("BATAL") || s.equals("0") || s.equals("INACTIVE")) {
                tvStatus.setText("DIBATALKAN");
                tvStatus.setTextColor(Color.parseColor("#FF5252"));
                
                // Jika ada info tanggal batal, tampilkan di kolom waktu
                if (cancelledAt != null && !cancelledAt.equals("-")) {
                    tvDate.setText("Dibatalkan: " + cancelledAt);
                }
                
                // Jika ada refund, tampilkan di total
                if (refund > 0) {
                    tvTotal.setText("Refund: " + rupiah.format(refund).replace(",00", ""));
                }
            } else {
                tvStatus.setText(s);
                tvStatus.setTextColor(Color.parseColor("#FFC107"));
            }
        }
    }
}
