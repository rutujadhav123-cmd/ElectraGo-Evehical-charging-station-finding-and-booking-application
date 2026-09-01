package com.igap.electrago.User;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.Adapter.Station;
import com.igap.electrago.Adapter.StationAdapter;
import com.igap.electrago.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class StationListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<Station> stationList = new ArrayList<>();
    FirebaseFirestore db;
    StationAdapter adapter;

    double userLatitude;
    double userLongitude;

    FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_station_list);

        recyclerView = findViewById(R.id.recyclerStations);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        getUserLocation();

        Toast.makeText(this, "Please on user Location", Toast.LENGTH_SHORT).show();
    }

    private void getUserLocation() {

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    101);
            return;
        }

        fusedLocationClient.getCurrentLocation(
                com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                null
        ).addOnSuccessListener(location -> {

            if (location != null) {

                userLatitude = location.getLatitude();
                userLongitude = location.getLongitude();

                Log.d("USER_LOC", userLatitude + " , " + userLongitude);

                loadStations();
            } else {
                Log.d("USER_LOC", "Location null");
            }
        });
    }

    private void loadStations() {

        adapter = new StationAdapter(
                this,
                stationList,
                false,
                userLatitude,
                userLongitude
        );

        recyclerView.setAdapter(adapter);

        db.collection("Stations")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    stationList.clear();

                    for (DocumentSnapshot d : queryDocumentSnapshots) {

                        Station station = d.toObject(Station.class);

                        if (station != null) {
                            station.stationId = d.getId();
                            stationList.add(station);
                        }
                    }

                    Collections.sort(stationList, new Comparator<Station>() {
                        @Override
                        public int compare(Station s1, Station s2) {

                            float[] result1 = new float[1];
                            float[] result2 = new float[1];

                            Location.distanceBetween(
                                    userLatitude,
                                    userLongitude,
                                    s1.getLat(),
                                    s1.getLng(),
                                    result1
                            );

                            Location.distanceBetween(
                                    userLatitude,
                                    userLongitude,
                                    s2.getLat(),
                                    s2.getLng(),
                                    result2
                            );

                            return Float.compare(result1[0], result2[0]);
                        }
                    });

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Log.e("FIREBASE", "Error: " + e.getMessage())
                );
    }
}