package com.igap.electrago.Owner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.General.LoginActivity;
import com.igap.electrago.R;

import java.util.HashMap;
import java.util.Map;

public class OwnerProfileActivity extends AppCompatActivity {

    EditText edtName, edtEmail, edtMobile, edtPass;
    Button btnUpdate, btnLogout;

    FirebaseAuth mAuth;
    FirebaseFirestore db;
    String documentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_profile);

        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtMobile = findViewById(R.id.edtMobile);
        edtPass = findViewById(R.id.edtPass);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnLogout = findViewById(R.id.btnLogout);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Owner not logged in!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        loadOwnerProfile();

        btnUpdate.setOnClickListener(v -> showUpdateDialog());

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    // 🔥 LOAD PROFILE USING LOGIN EMAIL (SAFE METHOD)
    private void loadOwnerProfile() {

        String ownerEmail = mAuth.getCurrentUser().getEmail();

        db.collection("Stations")
                .get()
                .addOnSuccessListener(query -> {

                    if (query.isEmpty()) {
                        Toast.makeText(this, "Stations collection empty!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    for (DocumentSnapshot doc : query.getDocuments()) {

                        String dbEmail = doc.getString("email");

                        if (dbEmail != null &&
                                dbEmail.trim().equalsIgnoreCase(ownerEmail.trim())) {

                            documentId = doc.getId(); // Save real document id

                            edtName.setText(doc.getString("userName"));
                            edtEmail.setText(doc.getString("email"));
                            edtMobile.setText(doc.getString("mobile"));
                            edtPass.setText(doc.getString("password"));

                            return;
                        }
                    }

                    Toast.makeText(this, "Profile not found!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    // 🔥 UPDATE PROFILE
    private void showUpdateDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Update Profile");

        final android.view.View view =
                getLayoutInflater().inflate(R.layout.dialog_update_owner, null);

        builder.setView(view);

        final EditText edtDialogName = view.findViewById(R.id.edtDialogName);
        final EditText edtDialogEmail = view.findViewById(R.id.edtDialogEmail);
        final EditText edtDialogMobile = view.findViewById(R.id.edtDialogMobile);
        final EditText edtDialogPass = view.findViewById(R.id.edtDialogPass);

        edtDialogName.setText(edtName.getText().toString());
        edtDialogEmail.setText(edtEmail.getText().toString());
        edtDialogMobile.setText(edtMobile.getText().toString());
        edtDialogPass.setText(edtPass.getText().toString());

        builder.setPositiveButton("Save", (dialog, which) -> {

            String name = edtDialogName.getText().toString().trim();
            String email = edtDialogEmail.getText().toString().trim();
            String mobile = edtDialogMobile.getText().toString().trim();
            String pass = edtDialogPass.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() ||
                    mobile.isEmpty() || pass.isEmpty()) {

                Toast.makeText(this, "Please fill all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> map = new HashMap<>();
            map.put("userName", name);
            map.put("email", email);
            map.put("mobile", mobile);
            map.put("password", pass);

            db.collection("Stations")
                    .document(documentId)
                    .update(map)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this,
                                "Profile Updated Successfully",
                                Toast.LENGTH_SHORT).show();
                        loadOwnerProfile();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Update Failed: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show()
                    );
        });

        builder.setNegativeButton("Cancel",
                (dialog, which) -> dialog.dismiss());

        builder.show();
    }
}
