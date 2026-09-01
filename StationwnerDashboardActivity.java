package com.igap.electrago.Owner;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.General.LoginActivity;
import com.igap.electrago.R;

public class StationwnerDashboardActivity extends AppCompatActivity
{
    NavigationView navigationView;
    DrawerLayout drawerLayout;
    ImageView imgDrawer;
    FirebaseAuth mAuth;
    CardView manage,allbooking,userlist,review;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_stationwner_dashboard);
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        imgDrawer = findViewById(R.id.imgDrawer);
        mAuth = FirebaseAuth.getInstance();
        manage=findViewById(R.id.manage);
        allbooking=findViewById(R.id.allbooking);
        userlist=findViewById(R.id.userlist);
        review=findViewById(R.id.review);


        imgDrawer.setOnClickListener(v ->
                drawerLayout.openDrawer(Gravity.END)
        );

        View headerView = navigationView.getHeaderView(0);
        TextView txtOwnerEmail = headerView.findViewById(R.id.txtEmail);

        manage.setOnClickListener(v -> {
            Intent intent = new Intent(this, ManageStationActivity.class);
            startActivity(intent);
        });
        allbooking.setOnClickListener(v -> {
            Intent intent = new Intent(this, OwnerAllBookingActivity.class);
            startActivity(intent);
        });
        userlist.setOnClickListener(v -> {
            Intent intent = new Intent(this, OwnerUsersActivity.class);
            startActivity(intent);
        });
        review.setOnClickListener(v -> {
            String ownerId = FirebaseAuth.getInstance().getUid();

            FirebaseFirestore.getInstance().collection("Bookings")
                    .whereEqualTo("ownerId", ownerId)
                    .limit(1) // first station
                    .get()
                    .addOnSuccessListener(query -> {
                        if (!query.isEmpty()) {
                            String stationName = query.getDocuments().get(0).getString("stationName");

                            // OwnerReviewsActivity ला pass करा
                            Intent intent = new Intent(this, OwnerReviewsActivity.class);
                            intent.putExtra("stationName", stationName);
                            startActivity(intent);
                        } else {
                            Toast.makeText(this, "No stations found", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });


        if (mAuth.getCurrentUser() != null) {
            String email = mAuth.getCurrentUser().getEmail();
            txtOwnerEmail.setText(email);
        }

        TextView txtOwnerName = headerView.findViewById(R.id.txtOwnerName);

        String ownerId = mAuth.getUid(); //
        FirebaseFirestore.getInstance()
                .collection("Users")
                .document(ownerId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");

                        txtOwnerName.setText("Welcome " + name);
                    } else {
                        txtOwnerName.setText("Welcome Owner");
                    }
                })
                .addOnFailureListener(e -> {
                    txtOwnerName.setText("Welcome Owner");
                });
        navigationView.setNavigationItemSelectedListener(item -> {

            if (item.getItemId() == R.id.nav_logout) {
                mAuth.signOut();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
            if (item.getItemId() == R.id.nav_help) {
                Intent intent = new Intent(this, OwnerHelpActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
            if (item.getItemId() == R.id.nav_profile) {
                Intent intent = new Intent(this, OwnerProfileActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                intent.putExtra("ownerId", ownerId);
                startActivity(intent);
                finish();
            }
            drawerLayout.closeDrawer(Gravity.END);
            return true;
        });
    }
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(Gravity.END)) {
            drawerLayout.closeDrawer(Gravity.END);
        } else {
            super.onBackPressed();
        }
    }
}
