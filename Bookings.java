package com.igap.electrago.Adapter;

import java.util.Date;

public class Bookings {

    public Bookings() {
        // Default constructor required for Firestore
    }

    private String userId;
    private String name;

    private String bookingId;
    private String stationName;// Station Name
    private String chargerType;   // Fast / Normal
    private String bookingDate;   // Selected Date
    private String bookingTime;   // Selected Time
    private String status;        // Pending / Approved / Completed
    private Date createdAt;

    public String getStationName()
    {
        return stationName;
    }
    // Getter & Setter methods
    public String getBookingId() {
        return bookingId;
    }
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getChargerType() {
        return chargerType;
    }

    public void setChargerType(String chargerType) {
        this.chargerType = chargerType;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getBookingTime() {
        return bookingTime;
    }

    public void setBookingTime(String bookingTime) {
        this.bookingTime = bookingTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
