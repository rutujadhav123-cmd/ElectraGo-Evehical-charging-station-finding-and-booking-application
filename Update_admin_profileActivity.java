package com.igap.electrago.Admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.R;

public class Update_admin_profileActivity extends AppCompatActivity {

    FirebaseFirestore firebaseFirestore;
    FirebaseAuth mAuth;

    EditText etName, etEmail, etPassword, etMobile;
    Button btnsave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_admin_profile);

        firebaseFirestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etMobile = findViewById(R.id.etMobile);
        btnsave = findViewById(R.id.btnUpdate);

        // 🔹 Load existing admin data
        loadAdminData();
    }

    private void loadAdminData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;


        firebaseFirestore.collection("Users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        etName.setText(doc.getString("name"));
                        etEmail.setText(doc.getString("email"));
                        etMobile.setText(doc.getString("mobile"));
                        etPassword.setText(doc.getString("password"));
                    } else {
                        Toast.makeText(this, "Admin document not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load data", Toast.LENGTH_SHORT).show()
                );
    }


    public void btnsaveadmin(View view) {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(mobile)) {
            Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        firebaseFirestore.collection("Users")
                .document(user.getUid())
                .update(
                        "name", name,
                        "email", email,
                        "mobile", mobile,
                        "password",password
                )
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Admin Profile Updated", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show()
                );

        if (!email.equals(user.getEmail())) {
            user.updateEmail(email)
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Re-login required to update email", Toast.LENGTH_SHORT).show()
                    );
        }

        if (!TextUtils.isEmpty(password)) {
            user.updatePassword(password)
                    .addOnSuccessListener(unused ->
                            Toast.makeText(this, "Password Updated", Toast.LENGTH_SHORT).show()
                    )
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Re-login required to update password", Toast.LENGTH_SHORT).show()
                    );
        }
    }
}
