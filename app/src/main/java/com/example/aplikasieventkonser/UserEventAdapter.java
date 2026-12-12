package com.example.aplikasieventkonser;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class UserEventAdapter extends RecyclerView.Adapter<UserEventAdapter.ViewHolder> {

    private final Context context;
    private List<EventModel> list;
    private static final String URL_UPLOADS = Config.URL_UPLOADS;

    public UserEventAdapter(Context context, List<EventModel> list) {
        this.context = context;
        this.list = list;
    }

    public void updateData(List<EventModel> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_event_card, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EventModel m = list.get(position);

        holder.txtTitle.setText(m.title);
        holder.txtLocation.setText(m.location);
        holder.txtCategory.setText(m.category);

        // LOGIKA STATUS SINKRON DENGAN ADMIN
        if (m.isExpired()) {
            holder.txtStatusUser.setText("INACTIVE");
            holder.txtStatusUser.setBackgroundColor(Color.parseColor("#FF4B4B")); // Merah
            holder.itemView.setAlpha(0.6f); // Redupkan jika sudah lewat
        } else if (m.status != null && m.status.equalsIgnoreCase("inactive")) {
            holder.txtStatusUser.setText("INACTIVE");
            holder.txtStatusUser.setBackgroundColor(Color.GRAY);
            holder.itemView.setAlpha(0.6f);
        } else {
            holder.txtStatusUser.setText("ACTIVE");
            holder.txtStatusUser.setBackgroundColor(Color.parseColor("#4CAF50")); // Hijau
            holder.itemView.setAlpha(1.0f);
        }

        // FORMAT HARGA
        try {
            int price = Integer.parseInt(m.price.replaceAll("[^\\d]", ""));
            NumberFormat formatRupiah = NumberFormat.getInstance(new Locale("id", "ID"));
            holder.txtPrice.setText("Rp " + formatRupiah.format(price));
        } catch (Exception e) {
            holder.txtPrice.setText("Rp " + m.price);
        }

        loadEventImage(holder.imgEvent, m.image_name);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, EventDetailActivity.class);
            intent.putExtra("event_data", m);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    private void loadEventImage(ImageView imageView, String imageName) {
        if (imageName == null || imageName.trim().isEmpty()) {
            imageView.setImageResource(R.drawable.bg_siksakubur);
            return;
        }
        String name = imageName.trim();
        if (name.startsWith("http")) {
            Glide.with(context).load(name).placeholder(R.drawable.bg_siksakubur).into(imageView);
            return;
        }
        String drawableName = name.replace(".png", "").replace(".jpg", "").replace(".jpeg", "");
        int resId = context.getResources().getIdentifier(drawableName, "drawable", context.getPackageName());
        if (resId != 0) {
            imageView.setImageResource(resId);
        } else {
            Glide.with(context).load(URL_UPLOADS + name).placeholder(R.drawable.bg_siksakubur).into(imageView);
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtLocation, txtPrice, txtCategory, txtStatusUser;
        ImageView imgEvent;

        public ViewHolder(@NonNull View v) {
            super(v);
            txtTitle = v.findViewById(R.id.txtEventTitle);
            txtLocation = v.findViewById(R.id.txtLineup);
            txtPrice = v.findViewById(R.id.txtPrice);
            txtCategory = v.findViewById(R.id.txtCategory);
            txtStatusUser = v.findViewById(R.id.txtStatusUser); // Pastikan ID ini ada di XML
            imgEvent = v.findViewById(R.id.imgEvent);
        }
    }
}
