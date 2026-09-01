package com.igap.electrago.General;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.igap.electrago.Adapter.AllReviewAdapter;
import com.igap.electrago.Adapter.ReviewModel;
import com.igap.electrago.R;

import java.util.ArrayList;

public class AllViewReviewsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    AllReviewAdapter adapter;
    ArrayList<ReviewModel> reviewList;

    FirebaseFirestore db;
    String stationName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_view_reviews);

        recyclerView = findViewById(R.id.recyclerReviews);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        reviewList = new ArrayList<>();
        adapter = new AllReviewAdapter(this, reviewList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        // Get station name from intent
        if (getIntent() != null) {
            stationName = getIntent().getStringExtra("stationName");
        }

        loadReviews();
    }

    private void loadReviews() {
        if (stationName.isEmpty()) return;

        db.collection("Ratings")
                .whereEqualTo("stationName", stationName)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    reviewList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        ReviewModel model = doc.toObject(ReviewModel.class);
                        reviewList.add(model);
                    }
                    adapter.notifyDataSetChanged();

                    if (reviewList.isEmpty()) {
                        Toast.makeText(this, "No reviews for this station yet!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load reviews: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
