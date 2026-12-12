package com.example.aplikasieventkonser;

import java.io.Serializable;

public class AdminReportModel implements Serializable {
    private String invoiceNumber;
    private String fullname;
    private String email;
    private String eventTitle;
    private String createdAt;
    private String status;
    private String userId;
    private String ticketCode;
    private int quantity;
    private double totalPrice;
    private double refundAmount;
    private String cancelledAt;

    public AdminReportModel(String invoiceNumber, String fullname, String email, String eventTitle,
                            String createdAt, String status, String userId, String ticketCode,
                            int quantity, double totalPrice, double refundAmount, String cancelledAt) {
        this.invoiceNumber = invoiceNumber;
        this.fullname = fullname;
        this.email = email;
        this.eventTitle = eventTitle;
        this.createdAt = createdAt;
        this.status = status;
        this.userId = userId;
        this.ticketCode = ticketCode;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.refundAmount = refundAmount;
        this.cancelledAt = cancelledAt;
    }

    public String getInvoiceNumber() { return invoiceNumber != null ? invoiceNumber : "-"; }
    public String getFullname() { return fullname != null ? fullname : "-"; }
    public String getEmail() { return email != null ? email : "-"; }
    public String getEventTitle() { return eventTitle != null ? eventTitle : "-"; }
    public String getCreatedAt() { return createdAt != null ? createdAt : "-"; }
    public String getStatus() { return status != null ? status : "-"; }
    public String getUserId() { return userId != null ? userId : "0"; }
    public String getTicketCode() { return ticketCode != null ? ticketCode : "-"; }
    public int getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
    public double getRefundAmount() { return refundAmount; }
    public String getCancelledAt() { return cancelledAt != null ? cancelledAt : "-"; }
}