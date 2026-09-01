package com.igap.electrago.Adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.R;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserBookingAdapter extends RecyclerView.Adapter<UserBookingAdapter.ViewHolder> {

    private Context context;
    private List<Bookings> bookingList;
    public UserBookingAdapter(Context context, List<Bookings> bookingList) {
        this.context = context;
        this.bookingList = bookingList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_bookings, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Bookings booking = bookingList.get(position);

        holder.tvProvider.setText("Station Name:"+booking.getStationName());
        holder.tvCategory.setText("Charger Type:"+booking.getChargerType());
        holder.tvDateTime.setText("Booking Date:"+
                booking.getBookingDate() + " " + "Booking Time:"+booking.getBookingTime()
        );
        holder.tvStatus.setText(booking.getStatus());


        if (booking.getStatus().equalsIgnoreCase("Accepted")) {
            holder.btnrate.setVisibility(View.VISIBLE);
        } else {
            holder.btnrate.setVisibility(View.GONE);
        }

        holder.btnrate.setOnClickListener(v -> {
            checkRatingByStationName(booking);
        });
    }


    private void checkRatingByStationName(Bookings booking) {

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("Ratings")
                .whereEqualTo("stationName", booking.getStationName())
                .whereEqualTo("userId", FirebaseAuth.getInstance().getUid())
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (!snapshot.isEmpty()) {
                        Toast.makeText(context,
                                "You already gave rating for this station",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        showRatingDialog(booking);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(context,
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show()
                );
    }

    private void showRatingDialog(Bookings booking) {

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_ratings, null);
        builder.setView(view);

        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        EditText edtReview = view.findViewById(R.id.edtReview);
        Button btnSubmit = view.findViewById(R.id.btnSubmitRating);

        AlertDialog dialog = builder.create();
        dialog.show();

        btnSubmit.setOnClickListener(v -> {

            float rating = ratingBar.getRating();
            String review = edtReview.getText().toString().trim();

            if (rating == 0) {
                Toast.makeText(context,
                        "Please give rating",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            saveRatingToFirebase(booking, rating, review);
            dialog.dismiss();
        });
    }

    private void saveRatingToFirebase(Bookings booking, float rating, String review) {

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> map = new HashMap<>();
        map.put("stationName", booking.getStationName());
        map.put("name", booking.getName());
        map.put("chargerType", booking.getChargerType());
        map.put("userId", FirebaseAuth.getInstance().getUid());
        map.put("rating", rating);
        map.put("review", review);
        map.put("createdAt", FieldValue.serverTimestamp());

        db.collection("Ratings")
                .add(map)
                .addOnSuccessListener(doc ->
                        Toast.makeText(context,
                                "Rating submitted successfully",
                                Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(context,
                                "Failed to submit rating",
                                Toast.LENGTH_SHORT).show()
                );
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvProvider, tvCategory, tvDateTime, tvStatus;
        Button btnrate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProvider = itemView.findViewById(R.id.txtStationName);
            tvCategory = itemView.findViewById(R.id.txtChargerType);
            tvDateTime = itemView.findViewById(R.id.txtBookingDateTime);
            tvStatus = itemView.findViewById(R.id.txtStatus);
            btnrate = itemView.findViewById(R.id.btnrate);
        }
    }
}
