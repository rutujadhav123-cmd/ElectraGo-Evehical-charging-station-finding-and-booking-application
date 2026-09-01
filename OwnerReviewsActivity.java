package com.igap.electrago.Owner;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.Adapter.OwnerReviewAdapter;
import com.igap.electrago.Adapter.ReviewModel;
import com.igap.electrago.R;

import java.util.ArrayList;
import java.util.List;

public class OwnerReviewsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    OwnerReviewAdapter adapter;
    ArrayList<ReviewModel> reviewList;
    FirebaseFirestore db;
    TextView txtStationName;
    List list;
    String currentStationName = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_reviews);

        txtStationName = findViewById(R.id.txtStationName);
        recyclerView = findViewById(R.id.recyclerReviews);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        reviewList = new ArrayList<>();
        adapter = new OwnerReviewAdapter(this, reviewList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        if (getIntent() != null && getIntent().hasExtra("stationName")) {
            currentStationName = getIntent().getStringExtra("stationName");
            txtStationName.setText(currentStationName + " Reviews");
        }

        loadReviews();
    }

    private void loadReviews() {

        reviewList.clear();

        db.collection("Ratings")
                .whereEqualTo("stationName", currentStationName)
                .get()

                .addOnSuccessListener(queryDocumentSnapshots -> {

                    if (!queryDocumentSnapshots.isEmpty()) {

                        for (DocumentSnapshot doc : queryDocumentSnapshots) {
                            ReviewModel model = doc.toObject(ReviewModel.class);
                            reviewList.add(model);
                        }

                        adapter.notifyDataSetChanged();

                    } else {
                        Toast.makeText(this, "No Reviews Found", Toast.LENGTH_SHORT).show();
                    }

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

}
