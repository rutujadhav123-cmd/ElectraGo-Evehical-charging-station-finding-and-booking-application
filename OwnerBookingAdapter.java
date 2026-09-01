package com.igap.electrago.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.igap.electrago.Adapter.BookingModel;
import com.igap.electrago.R;

import java.util.List;

public class OwnerBookingAdapter extends RecyclerView.Adapter<OwnerBookingAdapter.ViewHolder> {

    private Context context;
    private List<BookingModel> bookingList;

    public OwnerBookingAdapter(Context context, List<BookingModel> bookingList) {
        this.context = context;
        this.bookingList = bookingList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_owner_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingModel booking = bookingList.get(position);

        holder.tvStationName.setText(booking.getStationName());
        holder.tvChargerType.setText("Charger type:"+booking.getChargerType());
        holder.tvUserName.setText("User Name:"+booking.name);
        holder.tvBookingDate.setText("Booking Date:"+booking.getBookingDate() + " " + "Booking Time:"+booking.getBookingTime());
        holder.tvStatus.setText("Booking status:"+booking.getStatus());
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStationName, tvChargerType, tvUserName, tvBookingDate, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStationName = itemView.findViewById(R.id.tvStationName);
            tvChargerType = itemView.findViewById(R.id.tvChargerType);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvBookingDate = itemView.findViewById(R.id.tvBookingDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}
