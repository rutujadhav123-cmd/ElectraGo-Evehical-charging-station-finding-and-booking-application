package com.igap.electrago.Admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.General.LoginActivity;
import com.igap.electrago.R;

public class Admin_Profile_Activity extends AppCompatActivity {

    FirebaseAuth mAuth;
    FirebaseFirestore firebaseFirestore;

    TextView txtname, txtemail,txtpass,txtmobile;
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_profile);

        mAuth = FirebaseAuth.getInstance();
        firebaseFirestore=FirebaseFirestore.getInstance();
        txtname=findViewById(R.id.txtname);
        txtemail=findViewById(R.id.txtemail);
        txtpass=findViewById(R.id.txtpass);
        txtmobile=findViewById(R.id.txtmobile);

        loadAdmindata();
    }
    private void loadAdmindata() {

        String userId = mAuth.getCurrentUser().getUid();

        firebaseFirestore.collection("Users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (documentSnapshot.exists()) {

                        String name = documentSnapshot.getString("name");
                        String email = documentSnapshot.getString("email");
                        String password = documentSnapshot.getString("password");
                        String mobile = documentSnapshot.getString("mobile");

                        txtname.setText("Name : " + name);
                        txtemail.setText("Email : " + email);
                        txtpass.setText("Password : " + password);
                        txtmobile.setText("Mobile : " + mobile);

                    } else {
                        Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error : " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
    public void btnupdateadmin(View view)
    {
        Intent intent=new Intent(this, Update_admin_profileActivity.class);
        startActivity(intent);
    }
    public void btnlogout(View view)
    {
        mAuth.signOut();
        Intent intent=new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}