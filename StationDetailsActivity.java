package com.igap.electrago.User;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.Owner.ReminderWorker;
import com.igap.electrago.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class StationDetailsActivity extends AppCompatActivity {

    TextView txtStationName, txtSelectDate, txtSelectTime;
    Spinner spinnerCharger;
    Button btnConfirm;

    String selectedDate = "", selectedTime = "";
    String stationOwnerId = "", stationName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_station_details);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 101);
        }

        txtStationName = findViewById(R.id.txtStationName);
        txtSelectDate = findViewById(R.id.txtSelectDate);
        txtSelectTime = findViewById(R.id.txtSelectTime);
        spinnerCharger = findViewById(R.id.spinnerCharger);
        btnConfirm = findViewById(R.id.btnConfirmBook);

        stationName = getIntent().getStringExtra("stationName");
        stationOwnerId = getIntent().getStringExtra("ownerId");

        txtStationName.setText(stationName);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Fast", "Normal"}
        );
        spinnerCharger.setAdapter(adapter);

        txtSelectDate.setOnClickListener(v -> showDatePicker());
        txtSelectTime.setOnClickListener(v -> showTimePickers());
        btnConfirm.setOnClickListener(v -> saveBooking());
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    month += 1;
                    selectedDate = day + "/" + month + "/" + year;
                    txtSelectDate.setText(selectedDate);
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.show();
    }

    private void showTimePickers() {

        Calendar c = Calendar.getInstance();

        TimePickerDialog startPicker = new TimePickerDialog(this,
                (view, startHour, startMinute) -> {

                    String startTime = String.format("%02d:%02d", startHour, startMinute);

                    TimePickerDialog endPicker = new TimePickerDialog(this,
                            (view1, endHour, endMinute) -> {

                                String endTime = String.format("%02d:%02d", endHour, endMinute);
                                selectedTime = startTime + " - " + endTime;
                                txtSelectTime.setText(selectedTime);

                            },
                            c.get(Calendar.HOUR_OF_DAY),
                            c.get(Calendar.MINUTE),
                            true);

                    endPicker.show();

                },
                c.get(Calendar.HOUR_OF_DAY),
                c.get(Calendar.MINUTE),
                true);

        startPicker.show();
    }

    private void saveBooking() {

        if (selectedDate.isEmpty() || selectedTime.isEmpty()) {
            Toast.makeText(this, "Please select date and time", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();

        String userId = auth.getCurrentUser().getUid();

        db.collection("Users").document(userId).get()
                .addOnSuccessListener(userDoc -> {

                    String userName = userDoc.getString("name");
                    String email = userDoc.getString("email");
                    String mobile = userDoc.getString("mobile");

                    Map<String, Object> booking = new HashMap<>();

                    booking.put("userId", userId);
                    booking.put("ownerId", stationOwnerId);
                    booking.put("name", userName);
                    booking.put("stationName", stationName);
                    booking.put("email", email);
                    booking.put("mobile", mobile);
                    booking.put("chargerType", spinnerCharger.getSelectedItem().toString());
                    booking.put("bookingDate", selectedDate);
                    booking.put("bookingTime", selectedTime);
                    booking.put("status", "Pending");
                    booking.put("createdAt", new Date());

                    db.collection("Bookings")
                            .add(booking)
                            .addOnSuccessListener(docRef -> {

                                Toast.makeText(this,
                                        "Booking Request Sent Successfully",
                                        Toast.LENGTH_SHORT).show();

                                scheduleReminder(stationName);

                            });

                });
    }

    private void scheduleReminder(String stationName) {

        Data data = new Data.Builder()
                .putString("stationName", stationName)
                .build();

        OneTimeWorkRequest reminder =
                new OneTimeWorkRequest.Builder(ReminderWorker.class)
                        .setInputData(data)
                        .setInitialDelay(5, TimeUnit.SECONDS) // TEST
                        .build();

        WorkManager.getInstance(this).enqueue(reminder);
    }
}