package com.igap.electrago.Owner;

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
import com.igap.electrago.Adapter.OwnerBookingAdapter;
import com.igap.electrago.R;

import java.util.ArrayList;

public class OwnerAllBookingActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<BookingModel> bookingList;
    OwnerBookingAdapter adapter;
    FirebaseFirestore db;
    FirebaseAuth auth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_all_booking);

        recyclerView = findViewById(R.id.recyclerOwnerBookings);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        bookingList = new ArrayList<>();
        adapter = new OwnerBookingAdapter(this, bookingList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        loadOwnerBookings();
    }

    private void loadOwnerBookings() {

        String ownerId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("Bookings")
                .whereEqualTo("ownerId", ownerId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    bookingList.clear();

                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {

                        BookingModel booking = doc.toObject(BookingModel.class);

                        if (booking != null) {
                            booking.bookingId = doc.getId();
                            bookingList.add(booking);
                        }
                    }

                    adapter.notifyDataSetChanged();

                    if (bookingList.isEmpty()) {
                        Toast.makeText(this, "No Booking History", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

}
