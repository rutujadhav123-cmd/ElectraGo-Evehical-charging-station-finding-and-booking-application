package com.igap.electrago.Owner;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;
import com.igap.electrago.Adapter.BookingModel;
import com.igap.electrago.Adapter.AdminBookingAdapter;
import com.igap.electrago.Owner.ReminderWorker;
import com.igap.electrago.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class ManageStationActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<BookingModel> bookingList;
    AdminBookingAdapter adapter;

    FirebaseFirestore db;
    String ownerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_station);

        recyclerView = findViewById(R.id.recyclerownerBookings);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        bookingList = new ArrayList<>();
        adapter = new AdminBookingAdapter(this, bookingList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            ownerId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            loadBookings();
        } else {
            Toast.makeText(this, "Owner not logged in", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadBookings() {

        db.collection("Bookings")
                .whereEqualTo("status", "Pending")
                .whereEqualTo("ownerId", ownerId)
                .addSnapshotListener((QuerySnapshot value, FirebaseFirestoreException error) -> {

                    if (error != null) {
                        Log.e("OWNER_ERROR", error.getMessage());
                        return;
                    }

                    bookingList.clear();

                    if (value != null && !value.isEmpty()) {

                        for (DocumentSnapshot doc : value.getDocuments()) {

                            BookingModel booking = doc.toObject(BookingModel.class);

                            if (booking != null) {

                                booking.bookingId = doc.getId();
                                bookingList.add(booking);

                                // 🔔 Reminder schedule
                                scheduleReminder(
                                        booking.stationName,
                                        booking.bookingDate,
                                        booking.bookingTime
                                );
                            }
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }

    private void scheduleReminder(String stationName,
                                  String bookingDate,
                                  String bookingTime) {

        try {

            SimpleDateFormat sdf =
                    new SimpleDateFormat("dd/MM/yyyy HH:mm");

            String dateTime = bookingDate + " " + bookingTime;

            Date bookingDateTime = sdf.parse(dateTime);

            long bookingMillis = bookingDateTime.getTime();

            long reminderMillis = bookingMillis - (30 * 60 * 1000);

            long delay = 5;

            if (delay > 0) {

                Data data = new Data.Builder()
                        .putString("stationName", stationName)
                        .putString("bookingTime", bookingTime)
                        .build();

                OneTimeWorkRequest reminder =
                        new OneTimeWorkRequest.Builder(ReminderWorker.class)
                                .setInputData(data)
                                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                                .build();
                WorkManager.getInstance(this).enqueue(reminder);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}