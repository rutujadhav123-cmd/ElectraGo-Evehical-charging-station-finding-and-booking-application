package com.igap.electrago.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.igap.electrago.R;

import java.util.ArrayList;

public class AdminBookingAdapter extends RecyclerView.Adapter<AdminBookingAdapter.ViewHolder> {

    Context context;
    ArrayList<BookingModel> list;
    FirebaseFirestore db;

    public AdminBookingAdapter(Context context, ArrayList<BookingModel> list) {
        this.context = context;
        this.list = list;
        db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_admin_manage_booking, parent, false);

        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {

        BookingModel b = list.get(pos);

        h.txtStationName.setText(b.getStationName());
        h.txtUserId.setText("User: " + b.name);
        h.txtStatus.setText("Status: " + b.status);


        if ("Pending".equalsIgnoreCase(b.status)) {
            h.btnConfirm.setVisibility(View.VISIBLE);
            h.btnCancel.setVisibility(View.VISIBLE);
        } else {
            h.btnConfirm.setVisibility(View.GONE);
            h.btnCancel.setVisibility(View.GONE);
        }

        h.btnConfirm.setOnClickListener(v ->
                updateStatus(b.bookingId, "Accepted"));

        h.btnCancel.setOnClickListener(v ->
                updateStatus(b.bookingId, "Rejected"));
    }

    private void updateStatus(String bookingId, String newStatus) {

        db.collection("Bookings")
                .document(bookingId)
                .update("status", newStatus);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtStationName, txtUserId, txtStatus;
        Button btnConfirm, btnCancel;

        public ViewHolder(@NonNull View v) {
            super(v);

            txtStationName = v.findViewById(R.id.txtStationName);
            txtUserId = v.findViewById(R.id.txtUserId);
            txtStatus = v.findViewById(R.id.txtStatus);
            btnConfirm = v.findViewById(R.id.btnConfirm);
            btnCancel = v.findViewById(R.id.btnCancel);
        }
    }
}
