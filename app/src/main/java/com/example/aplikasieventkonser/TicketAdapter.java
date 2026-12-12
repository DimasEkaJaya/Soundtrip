package com.example.aplikasieventkonser;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONObject;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.ViewHolder> {

    private final Context context;
    private final List<Ticket> list;

    private static final String URL_CANCEL = Config.URL_CANCEL_TICKET;
    private static final String URL_UPLOADS = Config.URL_UPLOADS;

    public TicketAdapter(
            Context context,
            List<Ticket> list
    ) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_ticket, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder h,
            int position
    ) {
        Ticket t = list.get(position);

        h.tvNama.setText(t.getNamaEvent());
        h.tvTanggal.setText(t.getTanggal());
        h.tvJam.setText(t.getJam());
        h.tvLokasi.setText(t.getLokasi());

        boolean expired = isEventExpired(t.getTanggal(), t.getJam());

        if (expired) {
            h.tvStatus.setText("INACTIVE");
            h.tvStatus.setTextColor(Color.RED);
        } else {
            h.tvStatus.setText("ACTIVE");
            h.tvStatus.setTextColor(Color.parseColor("#00E676"));
        }

        Glide.with(context)
                .load(URL_UPLOADS + t.getImageName())
                .placeholder(R.drawable.bg_siksakubur)
                .error(R.drawable.bg_siksakubur)
                .into(h.imgEvent);

        boolean canCancel = isCancelAllowed(t.getTanggal(), t.getJam());

        if (!canCancel) {
            h.btnCancel.setEnabled(false);
            h.btnCancel.setText("Cancel Ditutup");
        } else {
            h.btnCancel.setEnabled(true);
            h.btnCancel.setText("Cancel Ticket");
        }

        h.btnShow.setOnClickListener(v -> {
            Intent intent = new Intent(context, QrActivity.class);
            intent.putExtra("nama", t.getNamaEvent());
            intent.putExtra("tanggal", t.getTanggal());
            intent.putExtra("lokasi", t.getLokasi());
            intent.putExtra("TICKET_CODE", "STD-" + t.getId());
            intent.putExtra("QUANTITY", t.getQuantity());
            context.startActivity(intent);
        });

        h.btnCancel.setOnClickListener(v -> {
            if (!isCancelAllowed(t.getTanggal(), t.getJam())) {
                Toast.makeText(context, "Cancel tiket ditutup karena event kurang dari 3 jam", Toast.LENGTH_LONG).show();
                return;
            }

            // HITUNG REFUND / CASHBACK (Misal 100% dari harga beli)
            NumberFormat formatter = NumberFormat.getInstance(new Locale("id", "ID"));
            String formatRefund = formatter.format(t.getTotalPrice());

            new AlertDialog.Builder(context)
                    .setTitle("Konfirmasi Pembatalan")
                    .setMessage("Yakin ingin cancel tiket ini?\n\nDana akan dikembalikan (Cashback) sebesar: \nRp " + formatRefund)
                    .setPositiveButton("Ya, Cancel", (dialog, which) -> {
                        cancelTicket(t, position);
                    })
                    .setNegativeButton("Tidak", null)
                    .show();
        });
    }

    private boolean isCancelAllowed(String date, String time) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            Date eventDate = sdf.parse(date + " " + time);
            if (eventDate == null) return false;
            long currentTime = System.currentTimeMillis();
            long diff = eventDate.getTime() - currentTime;
            return diff > (3 * 60 * 60 * 1000); // H-3 Jam
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isEventExpired(String date, String time) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            Date eventDate = sdf.parse(date + " " + time);
            if (eventDate == null) return false;
            return System.currentTimeMillis() > eventDate.getTime();
        } catch (Exception e) {
            return false;
        }
    }

    private void cancelTicket(Ticket ticket, int position) {
        StringRequest request = new StringRequest(Request.Method.POST, URL_CANCEL,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        String status = json.getString("status");
                        String message = json.getString("message");
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
                        if (status.equals("success")) {
                            list.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, list.size());
                        }
                    } catch (Exception e) {
                        Toast.makeText(context, "Gagal memproses pembatalan", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(context, "Koneksi gagal", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_tiket", String.valueOf(ticket.getId()));
                params.put("id_event", String.valueOf(ticket.getEventId()));
                int userId = context.getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE).getInt("user_id", 0);
                params.put("user_id", String.valueOf(userId));
                return params;
            }
        };
        Volley.newRequestQueue(context).add(request);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgEvent;
        TextView tvNama, tvTanggal, tvJam, tvLokasi, tvStatus;
        Button btnShow, btnCancel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgEvent = itemView.findViewById(R.id.imgEvent);
            tvNama = itemView.findViewById(R.id.tvNama);
            tvTanggal = itemView.findViewById(R.id.tvTanggal);
            tvJam = itemView.findViewById(R.id.tvJam);
            tvLokasi = itemView.findViewById(R.id.tvLokasi);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnShow = itemView.findViewById(R.id.btnShow);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}
