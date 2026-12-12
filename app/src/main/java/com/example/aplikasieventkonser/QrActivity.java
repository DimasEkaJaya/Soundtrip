package com.example.aplikasieventkonser;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class QrActivity extends AppCompatActivity {

    private LinearLayout containerTickets;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_qr);

        containerTickets = findViewById(R.id.containerTickets);

        Intent intent = getIntent();
        String nama = intent.getStringExtra("nama");
        String tanggal = intent.getStringExtra("tanggal");
        String lokasi = intent.getStringExtra("lokasi");
        String baseTicketCode = intent.getStringExtra("TICKET_CODE");
        int quantity = intent.getIntExtra("QUANTITY", 1);

        generateTicketList(nama, tanggal, lokasi, baseTicketCode, quantity);

        findViewById(R.id.btnBackQr).setOnClickListener(v -> finish());
    }

    private void generateTicketList(String nama, String tanggal, String lokasi, String baseTicketCode, int quantity) {
        LayoutInflater inflater = LayoutInflater.from(this);
        BarcodeEncoder barcodeEncoder = new BarcodeEncoder();

        for (int i = 1; i <= quantity; i++) {
            View ticketView = inflater.inflate(R.layout.item_ticket_qr, containerTickets, false);

            TextView tvTicketNumber = ticketView.findViewById(R.id.tvTicketNumber);
            TextView tvNamaEvent = ticketView.findViewById(R.id.tvNamaEventQr);
            TextView tvTanggal = ticketView.findViewById(R.id.tvTanggal);
            TextView tvLokasi = ticketView.findViewById(R.id.tvLokasi);
            TextView tvTicketCode = ticketView.findViewById(R.id.tvTicketCode);
            ImageView imgQr = ticketView.findViewById(R.id.imgQr);

            // Jika lebih dari 1, tambahkan index ke kode tiket agar unik
            String uniqueCode = (quantity > 1) ? baseTicketCode + "-" + i : baseTicketCode;

            tvTicketNumber.setText("Tiket #" + i);
            tvNamaEvent.setText(nama);
            tvTanggal.setText(tanggal);
            tvLokasi.setText(lokasi);
            tvTicketCode.setText(uniqueCode);

            try {
                // Membuat QR Code asli dari uniqueCode
                Bitmap bitmap = barcodeEncoder.encodeBitmap(uniqueCode, BarcodeFormat.QR_CODE, 400, 400);
                imgQr.setImageBitmap(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
                // Fallback ke sample jika gagal generate
                imgQr.setImageResource(R.drawable.img_qris_sample);
            }

            containerTickets.addView(ticketView);
        }
    }
}