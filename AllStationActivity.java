package com.igap.electrago.Admin;

import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.Adapter.Station;
import com.igap.electrago.Adapter.StationAdapter;
import com.igap.electrago.R;

import java.util.ArrayList;

public class AllStationActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<Station> stationList;
    StationAdapter adapter;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_station);

        recyclerView = findViewById(R.id.recyclerAllStations);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        stationList = new ArrayList<>();

        // ✅ ADMIN = true
        adapter = new StationAdapter(
                this,
                stationList,
                true,
                0.0,
                0.0
        );
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        loadAllStations();
    }

    private void loadAllStations() {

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

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Log.e("ADMIN", "Error loading stations: " + e.getMessage())
                );
    }
}