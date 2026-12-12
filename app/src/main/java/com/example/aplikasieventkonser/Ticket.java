package com.example.aplikasieventkonser;

public class Ticket {

    private int id;
    private int eventId;
    private int quantity;
    private int totalPrice;

    private String namaEvent;
    private String tanggal;
    private String jam;
    private String lokasi;
    private String status;
    private String imageName;

    public Ticket(
            int id,
            int eventId,
            int quantity,
            int totalPrice,
            String namaEvent,
            String tanggal,
            String jam,
            String lokasi,
            String status,
            String imageName
    ) {

        this.id = id;
        this.eventId = eventId;
        this.quantity = quantity;
        this.totalPrice = totalPrice;

        this.namaEvent = namaEvent;
        this.tanggal = tanggal;
        this.jam = jam;
        this.lokasi = lokasi;
        this.status = status;
        this.imageName = imageName;
    }

    public int getId() {
        return id;
    }

    public int getEventId() {
        return eventId;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public String getNamaEvent() {
        return namaEvent;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getJam() {
        return jam;
    }

    public String getLokasi() {
        return lokasi;
    }

    public String getStatus() {
        return status;
    }

    public String getImageName() {
        return imageName;
    }
}