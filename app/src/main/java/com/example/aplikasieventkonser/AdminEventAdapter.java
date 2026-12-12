package com.example.aplikasieventkonser;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class AdminEventAdapter extends RecyclerView.Adapter<AdminEventAdapter.ViewHolder> {

    private final List<EventModel> list;
    private final Context context;
    private final OnActionClickListener listener;

    private static final String URL_UPLOADS = Config.URL_UPLOADS;

    public interface OnActionClickListener {
        void onEdit(EventModel model);
        void onDelete(String id);
    }

    public AdminEventAdapter(Context context,
                             List<EventModel> list,
                             OnActionClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_admin_event, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EventModel m = list.get(position);

        holder.title.setText(m.title);
        holder.artist.setText(m.artist);

        // LOGIKA STATUS OTOMATIS
        if (m.isExpired()) {
            holder.txtStatusBadge.setText("INACTIVE");
            holder.txtStatusBadge.setBackgroundColor(Color.parseColor("#FF4B4B")); // Merah
        } else if (m.status != null && m.status.equalsIgnoreCase("inactive")) {
            holder.txtStatusBadge.setText("INACTIVE");
            holder.txtStatusBadge.setBackgroundColor(Color.GRAY);
        } else {
            holder.txtStatusBadge.setText("ACTIVE");
            holder.txtStatusBadge.setBackgroundColor(Color.parseColor("#4CAF50")); // Hijau
        }

        loadEventImage(holder.imgEventAdmin, m.image_name);

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(m));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(m.id));
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    private void loadEventImage(ImageView imageView, String imageName) {
        if (imageName == null || imageName.trim().isEmpty()) {
            imageView.setImageResource(android.R.color.transparent);
            return;
        }
        String name = imageName.trim();
        if (name.startsWith("http")) {
            Glide.with(context).load(name).error(R.drawable.bg_siksakubur).into(imageView);
            return;
        }
        String drawableName = name.replace(".png", "").replace(".jpg", "").replace(".jpeg", "");
        int resId = context.getResources().getIdentifier(drawableName, "drawable", context.getPackageName());
        if (resId != 0) {
            imageView.setImageResource(resId);
        } else {
            Glide.with(context).load(URL_UPLOADS + name).error(R.drawable.bg_siksakubur).into(imageView);
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, artist, txtStatusBadge;
        ImageView btnEdit, btnDelete, imgEventAdmin;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtTitle);
            artist = itemView.findViewById(R.id.txtArtist);
            txtStatusBadge = itemView.findViewById(R.id.txtStatusBadge); // Pastikan ID ini ada di XML
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            imgEventAdmin = itemView.findViewById(R.id.imgEventAdmin);
        }
    }
}