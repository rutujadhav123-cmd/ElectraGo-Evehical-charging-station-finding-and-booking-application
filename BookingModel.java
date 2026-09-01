package com.igap.electrago.Adapter;

import com.google.firebase.Timestamp;

public class BookingModel {

        public String bookingId;

        public String getUserId() {
                return userId;
        }

        public String userId;

        public String getStationName() {
                return stationName;
        }

        public String stationName;
        public String ownerId;

        public String getStatus() {
                return status;
        }

        public String status;
        public String name;
        public String email;
        public String mobile;

        public String getBookingId() {
                return bookingId;
        }

        public String getBookingDate() {
                return bookingDate;
        }

        public String getBookingTime() {
                return bookingTime;
        }

        public String bookingDate;
        public String bookingTime;


        public String chargerType;
        public Timestamp createdAt;
        public String getOwnerId() {
                return ownerId;
        }
        public String getChargerType() {
                return chargerType;
        }
        public BookingModel() {

        }
}
