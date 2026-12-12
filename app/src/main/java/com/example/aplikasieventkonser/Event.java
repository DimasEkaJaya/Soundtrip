package com.example.aplikasieventkonser;

import java.io.Serializable;

public class Event implements Serializable {

    public int id;
    public String title, artist, price, date, time, location, category, description;
    public int imageRes;

    public Event(int id, String title, String artist, String price,
                 String date, String time, String location,
                 String category, String description, int imageRes) {

        this.id = id;
        this.title = title;
        this.artist = artist;
        this.price = price;
        this.date = date;
        this.time = time;
        this.location = location;
        this.category = category;
        this.description = description;
        this.imageRes = imageRes;
    }
}