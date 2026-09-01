package com.igap.electrago.Admin;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.Adapter.AdminReviewAdapter;
import com.igap.electrago.Adapter.ReviewModel;
import com.igap.electrago.R;

import java.util.ArrayList;

public class ReviewActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<ReviewModel> list;
    AdminReviewAdapter adapter;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review);

        recyclerView = findViewById(R.id.recyclerReviews);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        list = new ArrayList<>();
        adapter = new AdminReviewAdapter(this, list);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        loadReviews();
    }

    private void loadReviews() {

        db.collection("Ratings")
                .orderBy("createdAt")
                .get()
                .addOnSuccessListener(snapshot -> {

                    list.clear();
                    for (var doc : snapshot.getDocuments()) {
                        ReviewModel r = doc.toObject(ReviewModel.class);
                        list.add(r);
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
