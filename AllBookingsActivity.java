package com.igap.electrago.Admin;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.igap.electrago.Adapter.AdminBookingAdapter;
import com.igap.electrago.Adapter.BookingModel;
import com.igap.electrago.Adapter.UserBookingAdapter;
import com.igap.electrago.R;

import java.util.ArrayList;

public class AllBookingsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<BookingModel> list;
    AdminBookingAdapter adapter;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_bookings);

        recyclerView = findViewById(R.id.recyclerAllBookings);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        list = new ArrayList<>();
        adapter = new AdminBookingAdapter(this,list);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        loadAllBookings();
    }

    private void loadAllBookings() {

        db.collection("Bookings")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {

                    if (error != null || value == null) return;

                    for (DocumentSnapshot d : value.getDocuments()) {

                        BookingModel b = d.toObject(BookingModel.class);
                        b.bookingId = d.getId();
                        list.add(b);
                    }

                    adapter.notifyDataSetChanged();
                });
    }

}