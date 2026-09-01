package com.igap.electrago.Owner;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.Adapter.BookingModel;
import com.igap.electrago.Adapter.OwnerUserAdapter;
import com.igap.electrago.Adapter.OwnerUserModel;
import com.igap.electrago.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class OwnerUsersActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    OwnerUserAdapter adapter;
    List<OwnerUserModel> userList;
    FirebaseFirestore db;
    FirebaseAuth auth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_users);

        recyclerView = findViewById(R.id.recyclerOwnerUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        userList = new ArrayList<>();
        adapter = new OwnerUserAdapter(this, userList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        loadOwnerUsers();
    }

    private void loadOwnerUsers() {
        String ownerId = auth.getCurrentUser().getUid();

        db.collection("Bookings")
                .whereEqualTo("ownerId", ownerId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    Set<String> userIds = new HashSet<>();
                    for (DocumentSnapshot doc : querySnapshot) {
                        BookingModel booking = doc.toObject(BookingModel.class);
                        if (booking != null && booking.getUserId() != null) {
                            userIds.add(booking.getUserId()); // unique users only
                        }
                    }

                    if (userIds.isEmpty()) {
                        Toast.makeText(this, "No users found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Fetch user details from Users collection
                    for (String uid : userIds) {
                        db.collection("Users")
                                .document(uid)
                                .get()
                                .addOnSuccessListener(userDoc -> {
                                    if (userDoc.exists()) {
                                        String name = userDoc.getString("name");
                                        String email = userDoc.getString("email");
                                        String mobile = userDoc.getString("mobile");

                                        OwnerUserModel user = new OwnerUserModel(uid, name, email, mobile);
                                        userList.add(user);
                                        adapter.notifyDataSetChanged();
                                    }
                                })
                                .addOnFailureListener(e ->
                                        Log.e("FIREBASE", "Error fetching user: " + e.getMessage()));
                    }

                })
                .addOnFailureListener(e -> {
                    Log.e("FIREBASE", "Error fetching bookings: " + e.getMessage());
                    Toast.makeText(this, "Failed to load users", Toast.LENGTH_SHORT).show();
                });
    }
}
