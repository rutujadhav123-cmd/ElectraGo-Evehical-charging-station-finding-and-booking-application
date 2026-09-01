package com.igap.electrago.Admin;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.Adapter.AdminUserAdapter;
import com.igap.electrago.Adapter.UserModel;
import com.igap.electrago.R;

import java.util.ArrayList;

public class UserListActivity extends AppCompatActivity {


    RecyclerView recyclerView;
    ArrayList<UserModel> userList = new ArrayList<>();
    AdminUserAdapter adapter;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);

        recyclerView = findViewById(R.id.recyclerUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new AdminUserAdapter(this, userList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        db.collection("Users")
                .whereEqualTo("role", "user")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    userList.clear();
                    for (DocumentSnapshot d : value.getDocuments()) {
                        UserModel u = d.toObject(UserModel.class);
                        userList.add(u);
                    }

                    adapter.notifyDataSetChanged();
                });
    }

}