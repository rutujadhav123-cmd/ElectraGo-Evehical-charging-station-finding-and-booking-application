package com.igap.electrago.User;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.General.LoginActivity;
import com.igap.electrago.R;

public class UserDashboardActivity extends AppCompatActivity {

    NavigationView navigationView;
    DrawerLayout drawerLayout;
    ImageView imgDrawer;
    CardView userProfile, map,weather,market,booking,mybooking;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);


        drawerLayout = findViewById(R.id.drawerLayout);
        imgDrawer = findViewById(R.id.imgDrawer);
        navigationView = findViewById(R.id.navigationView);
        userProfile = findViewById(R.id.userProfile);
        map = findViewById(R.id.map);
        market=findViewById(R.id.market);
        weather=findViewById(R.id.weather);
        booking=findViewById(R.id.book);
        mybooking=findViewById(R.id.mybooking);


        mAuth = FirebaseAuth.getInstance();


        imgDrawer.setOnClickListener(v -> drawerLayout.openDrawer(Gravity.END));

        View headerView = navigationView.getHeaderView(0);
        TextView txtName = headerView.findViewById(R.id.txtName);
        TextView txtEmail = headerView.findViewById(R.id.txtEmail);
        FirebaseUser user = mAuth.getCurrentUser();
        db = FirebaseFirestore.getInstance();

        if (user != null) {
            txtEmail.setText(user.getEmail());

            db.collection("Users").document(user.getUid())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("name");
                            txtName.setText("Welcome"+name);
                        } else {
                            txtName.setText("User");
                        }
                    })
                    .addOnFailureListener(e -> {
                        txtName.setText("Error");
                    });

        } else {
            txtEmail.setText("No User");
            txtName.setText("Welcome");
        }

        booking.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, StationListActivity.class);
            startActivity(intent);
        });
        mybooking.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, UserBookingListActivity.class);
            startActivity(intent);
        });

        userProfile.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, User_Profile_Activity.class);
            startActivity(intent);
        });
        market.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, MarketActivity.class);
            startActivity(intent);
        });
        weather.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, WeatherActivity.class);
            startActivity(intent);
        });
        map.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, UserMapActivity.class);
            startActivity(intent);
        });


        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if(id == R.id.nav_logout){
                mAuth.signOut();
                Intent intent = new Intent(UserDashboardActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
            else if(id == R.id.nav_profile){
                Intent profileIntent = new Intent(UserDashboardActivity.this, User_Profile_Activity.class);
                startActivity(profileIntent);
            }
            else if(id == R.id.nav_help){
                Intent profileIntent = new Intent(UserDashboardActivity.this, HelpActivity.class);
                startActivity(profileIntent);
            }
            drawerLayout.closeDrawer(Gravity.END);
            return true;
        });
    }
}

