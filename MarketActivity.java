package com.igap.electrago.User;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.R;

public class MarketActivity extends AppCompatActivity
{

    TextView txtNormalRate, txtFastRate;
    Button btnLoadRates;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_market);

        txtNormalRate = findViewById(R.id.txtNormalRate);
        txtFastRate = findViewById(R.id.txtFastRate);
        btnLoadRates = findViewById(R.id.btnLoadRates);

        db = FirebaseFirestore.getInstance();

        btnLoadRates.setOnClickListener(v -> loadEVRates());
    }

    private void loadEVRates() {

        db.collection("Market")
                .document("ev_rates")
                .get()
                .addOnSuccessListener(documentSnapshot ->
                {

                    if (!documentSnapshot.exists())
                    {
                        Toast.makeText(this, "Rates not found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Long normal = documentSnapshot.getLong("normal");
                    Long fast = documentSnapshot.getLong("faster");

                    txtNormalRate.setText("Normal Charging : ₹ " + normal + " / kWh");
                    txtFastRate.setText("Fast Charging : ₹ " + fast + " / kWh");
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
