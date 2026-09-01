package com.igap.electrago.User;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.igap.electrago.R;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class UserMapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_map);

        db = FirebaseFirestore.getInstance();

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        Toast.makeText(this, "Map is Ready", Toast.LENGTH_SHORT).show();

        fetchStations();
    }

    private void fetchStations() {
        db.collection("Stations")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        Toast.makeText(this, "No stations found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    boolean firstStationMoved = false;

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String name = doc.getString("stationName");
                        String chargerType = doc.getString("chargerType");
                        String availability = doc.getString("availability");
                        Timestamp availableFrom = doc.getTimestamp("availableFrom");


                        Number latNum = doc.getDouble("lat");
                        Number lngNum = doc.getDouble("lng");
                        if (latNum == null || lngNum == null) continue;

                        double lat = latNum.doubleValue();
                        double lng = lngNum.doubleValue();


                        String displayAvailability = availability;
                        if (availableFrom != null)
                        {
                            long now = System.currentTimeMillis();
                            long from = availableFrom.toDate().getTime();

                            if (now < from) {
                                displayAvailability = "Available from " +
                                        new SimpleDateFormat("hh:mm a", Locale.getDefault())
                                                .format(availableFrom.toDate());
                            } else {
                                displayAvailability = "Available";
                            }
                        }

                        float color = BitmapDescriptorFactory.HUE_GREEN;
                        if ("Busy".equalsIgnoreCase(availability)) color = BitmapDescriptorFactory.HUE_ORANGE;
                        if ("Closed".equalsIgnoreCase(availability)) color = BitmapDescriptorFactory.HUE_RED;

                        LatLng position = new LatLng(lat, lng);
                        mMap.addMarker(new MarkerOptions()
                                .position(position)
                                .title(name)
                                .snippet(chargerType + "\n" + displayAvailability)
                                .icon(BitmapDescriptorFactory.defaultMarker(color)));


                        if (!firstStationMoved) {
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 12f));
                            firstStationMoved = true;
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error fetching stations: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
