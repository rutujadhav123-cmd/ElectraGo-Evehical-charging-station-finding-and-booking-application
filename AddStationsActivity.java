package com.igap.electrago.Admin;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.R;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class AddStationsActivity extends AppCompatActivity {

    EditText etStationName, etCity, etLatitude, etLongitude;
    EditText ownerName, ownerEmail, ownerMobile, ownerPass;
    RadioGroup rgCharger;
    RadioButton rbFast, rbNormal;
    Spinner spinnerAvailability;
    Button saveStation, btnPickTime;

    FirebaseFirestore db;
    FirebaseAuth auth;
    Timestamp availableFromTimestamp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_stations);

        etStationName = findViewById(R.id.stationname);
        etCity = findViewById(R.id.city);
        etLatitude = findViewById(R.id.lattitude);
        etLongitude = findViewById(R.id.longitude);

        ownerName = findViewById(R.id.ownername);
        ownerEmail = findViewById(R.id.ownemail);
        ownerMobile = findViewById(R.id.mobile);
        ownerPass = findViewById(R.id.pass);

        rgCharger = findViewById(R.id.rgCharger);
        rbFast = findViewById(R.id.rbFast);
        rbNormal = findViewById(R.id.rbNormal);

        spinnerAvailability = findViewById(R.id.spinnerAvailability);
        saveStation = findViewById(R.id.saveStation);
        btnPickTime = findViewById(R.id.btnPickTime);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Available", "Busy", "Closed"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAvailability.setAdapter(adapter);

        btnPickTime.setOnClickListener(v -> pickDateTime());
        saveStation.setOnClickListener(v -> createOwnerAndStation());
    }

    private void pickDateTime() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (d, y, m, day) -> {
            calendar.set(y, m, day);
            new TimePickerDialog(this, (t, h, min) -> {
                calendar.set(Calendar.HOUR_OF_DAY, h);
                calendar.set(Calendar.MINUTE, min);
                availableFromTimestamp = new Timestamp(calendar.getTime());
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void createOwnerAndStation()
    {

        String email = ownerEmail.getText().toString().trim();
        String password = ownerPass.getText().toString().trim();

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = auth.getCurrentUser();
                    if (user != null) {
                        saveOwner(user.getUid());
                        saveStation(user.getUid());
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void saveOwner(String uid)
    {
        Map<String, Object> owner = new HashMap<>();
        owner.put("name", ownerName.getText().toString());
        owner.put("email", ownerEmail.getText().toString());
        owner.put("mobile", ownerMobile.getText().toString());
        owner.put("password", ownerPass.getText().toString());
        owner.put("role", "owner");

        db.collection("Users").document(uid).set(owner);
    }

    private void saveStation(String ownerId) {

        Map<String, Object> station = new HashMap<>();
        station.put("stationName", etStationName.getText().toString());
        station.put("city", etCity.getText().toString());
        station.put("lat", Double.parseDouble(etLatitude.getText().toString()));
        station.put("lng", Double.parseDouble(etLongitude.getText().toString()));
        station.put("chargerType", rbFast.isChecked() ? "Fast" : "Normal");
        station.put("availability", spinnerAvailability.getSelectedItem().toString());
        station.put("ownerId", ownerId);
        station.put("email", ownerEmail.getText().toString());
        station.put("mobile", ownerMobile.getText().toString());
        station.put("password", ownerPass.getText().toString());
        station.put("userName",ownerName.getText().toString());
        station.put("createdAt", System.currentTimeMillis());

        if (availableFromTimestamp != null)
            station.put("availableFrom", availableFromTimestamp);

        db.collection("Stations")
                .add(station)
                .addOnSuccessListener(d ->
                        Toast.makeText(this, "Station & Owner Added", Toast.LENGTH_LONG).show());
                 clearFields();
    }

    private void clearFields() {
        etStationName.setText("");
        etCity.setText("");
        etLatitude.setText("");
        etLongitude.setText("");

        ownerName.setText("");
        ownerEmail.setText("");
        ownerMobile.setText("");
        ownerPass.setText("");

        rgCharger.clearCheck();
        spinnerAvailability.setSelection(0);

        availableFromTimestamp = null;
    }
}
