package com.example.aplikasieventkonser;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// WAJIB ADA implements Serializable
public class EventModel implements Serializable {

    public String id;
    public String title;
    public String artist;
    public String price;
    public String date;
    public String time;
    public String location;
    public String category;
    public String description;
    public String image_name;
    public String stock;
    public String status;

    public EventModel(
            String id,
            String title,
            String artist,
            String price,
            String date,
            String time,
            String location,
            String category,
            String description,
            String image_name,
            String stock,
            String status
    ) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.price = price;
        this.date = date;
        this.time = time;
        this.location = location;
        this.category = category;
        this.description = description;
        this.image_name = image_name;
        this.stock = stock;
        this.status = status;
    }

    /**
     * Cek apakah event sudah kedaluwarsa (lewat tanggal hari ini).
     * Format tanggal dari DB diasumsikan yyyy-MM-dd
     */
    public boolean isExpired() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date eventDate = sdf.parse(this.date);
            
            // Ambil tanggal hari ini tanpa jam/menit (00:00:00)
            Date today = sdf.parse(sdf.format(new Date()));

            // Jika eventDate sebelum hari ini, berarti sudah lewat
            return eventDate != null && eventDate.before(today);
        } catch (Exception e) {
            return false;
        }
    }
}