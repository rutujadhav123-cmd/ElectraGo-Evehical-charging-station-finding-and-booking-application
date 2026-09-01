package com.igap.electrago.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.igap.electrago.General.LoginActivity;
import com.igap.electrago.R;

public class AdminDashboardActivity extends AppCompatActivity {

    NavigationView navigationView;
    DrawerLayout drawerLayout;
    ImageView imgDrawer;

    CardView addstation, logout,station,userlist,allbooking,review;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);
        drawerLayout = findViewById(R.id.drawerLayout);
        imgDrawer = findViewById(R.id.imgDrawer);
        navigationView = findViewById(R.id.navigationView);
        addstation = findViewById(R.id.addstation);
        logout = findViewById(R.id.logout);
        station = findViewById(R.id.station);
        allbooking=findViewById(R.id.allbooking);
        userlist = findViewById(R.id.userlist);
        review=findViewById(R.id.review);
        mAuth = FirebaseAuth.getInstance();

        imgDrawer.setOnClickListener(v ->
                drawerLayout.openDrawer(Gravity.END)
        );


        View headerView = navigationView.getHeaderView(0);
        TextView txtName = headerView.findViewById(R.id.txtName);
        TextView txtEmail = headerView.findViewById(R.id.txtEmail);

        FirebaseUser user = mAuth.getCurrentUser();


        if (user != null) {
            txtEmail.setText(user.getEmail());
            txtName.setText("Welcome Admin");
        } else {
            txtEmail.setText("No User");
        }

        logout.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
        });
        addstation.setOnClickListener(v ->
        {
            Intent intent = new Intent(this, AddStationsActivity.class);
            startActivity(intent);
        });
        allbooking.setOnClickListener(v ->
        {
            Intent intent = new Intent(this, AllBookingsActivity.class);
            startActivity(intent);
        });

        station.setOnClickListener(v -> {
            Intent intent = new Intent(this, AllStationActivity.class);
            startActivity(intent);
        });

        userlist.setOnClickListener(v -> {
            Intent intent = new Intent(this, UserListActivity.class);
            startActivity(intent);
        });

        review.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReviewActivity.class);
            startActivity(intent);
        });


        navigationView.setNavigationItemSelectedListener(item ->
        {

            if (item.getItemId() == R.id.nav_logout) {
                mAuth.signOut();
                Intent intent = new Intent(AdminDashboardActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else if (item.getItemId() == R.id.nav_profile) {
                Intent intent = new Intent(AdminDashboardActivity.this, Admin_Profile_Activity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
            else if (item.getItemId() == R.id.nav_rating) {
                Intent intent = new Intent(AdminDashboardActivity.this, ReviewActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
            drawerLayout.closeDrawer(Gravity.END);
            return true;
        });
    }

}