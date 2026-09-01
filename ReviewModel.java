package com.igap.electrago.Adapter;

public class ReviewModel {

    private String name;
    private String stationName;
    private Double rating;   // Double ठेव
    private String review;

    public ReviewModel() {}  // Firestore साठी required

    public String getName() {
        return name;
    }

    public String getStationName() {
        return stationName;
    }

    public float getRating() {
        if (rating != null) {
            return rating.floatValue();
        }
        return 0f;
    }

    public String getReview()
    {
        return review;
    }
}
