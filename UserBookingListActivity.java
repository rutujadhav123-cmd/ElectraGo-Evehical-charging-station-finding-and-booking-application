package com.igap.electrago.User;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.Adapter.BookingModel;
import com.igap.electrago.Adapter.Bookings;
import com.igap.electrago.Adapter.UserBookingAdapter;
import com.igap.electrago.R;

import java.util.ArrayList;

public class UserBookingListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<Bookings> bookingList;
    UserBookingAdapter adapter;
    FirebaseFirestore db;
    FirebaseAuth auth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_booking_list);

        recyclerView = findViewById(R.id.recyclerUserBookings);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        bookingList = new ArrayList<>();
        adapter = new UserBookingAdapter(this, bookingList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        loadUserBookings();
    }

    private void loadUserBookings() {
        String userId = auth.getCurrentUser().getUid();

        db.collection("Bookings")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bookingList.clear();

                    for (DocumentSnapshot d : queryDocumentSnapshots) {
                        Bookings booking = d.toObject(Bookings.class);
                        if (booking != null) {
                            bookingList.add(booking);
                        }
                        Log.d("BOOKING_DEBUG", "Station: " + booking.getStationName());
                    }

                    if (bookingList.isEmpty()) {
                        Toast.makeText(this, "No bookings found", Toast.LENGTH_SHORT).show();
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Log.e("FIREBASE", "Error fetching bookings: " + e.getMessage());
                    Toast.makeText(this, "Failed to load bookings", Toast.LENGTH_SHORT).show();
                });


    }
}
