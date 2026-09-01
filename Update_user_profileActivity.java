package com.igap.electrago.User;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.R;

public class Update_user_profileActivity extends AppCompatActivity {

    FirebaseAuth mAuth;
    FirebaseFirestore firebaseFirestore;

    EditText etName, etEmail, etPassword, etMobile;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_user_profile);

        mAuth = FirebaseAuth.getInstance();
        firebaseFirestore = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etMobile = findViewById(R.id.etMobile);


        loadUserData();
    }

    private void loadUserData()
    {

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
                    }
                });
    }


    public void btnsaveuser(View view)
    {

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
                        "mobile", mobile
                )
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Profile Updated", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show()
                );

        if (!email.equals(user.getEmail()))
        {
            user.updateEmail(email);
        }


        if (!TextUtils.isEmpty(password)) {

            user.updatePassword(password)
                    .addOnSuccessListener(unused ->
                            Toast.makeText(this, "Password Updated", Toast.LENGTH_SHORT).show()
                    );
        }
    }
}
