package com.igap.electrago.Adapter;

import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.igap.electrago.General.AllViewReviewsActivity;
import com.igap.electrago.R;
import com.igap.electrago.User.StationDetailsActivity;

import java.util.ArrayList;

public class StationAdapter extends RecyclerView.Adapter<StationAdapter.ViewHolder> {

    Context context;
    ArrayList<Station> stationList;
    boolean isAdmin;
    double userLatitude;
    double userLongitude;

    public StationAdapter(Context context,
                          ArrayList<Station> stationList,
                          boolean isAdmin,
                          double userLatitude,
                          double userLongitude) {

        this.context = context;
        this.stationList = stationList;
        this.isAdmin = isAdmin;
        this.userLatitude = userLatitude;
        this.userLongitude = userLongitude;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_stations, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Station station = stationList.get(position);

        holder.txtStationName.setText("Station Name:"+station.getStationName());
        holder.txtCity.setText("City:"+station.getCity());
        holder.txtCharger.setText("Charger type:"+station.getChargerType());
        holder.user.setText("Owner Name:"+station.getUserName());

        float[] results = new float[1];

        Location.distanceBetween(
                userLatitude,
                userLongitude,
                station.getLat(),
                station.getLng(),
                results
        );

        Location userLoc = new Location("");
        userLoc.setLatitude(userLatitude);
        userLoc.setLongitude(userLongitude);

        Location stationLoc = new Location("");
        stationLoc.setLatitude(station.getLat());
        stationLoc.setLongitude(station.getLng());

        float distanceInMeters = userLoc.distanceTo(stationLoc);

        float distanceInKm = distanceInMeters / 1000f;

        holder.txtDistance.setText(
                String.format(java.util.Locale.getDefault(),
                        "%.1f km",
                        distanceInKm)
        );


        if (isAdmin) {
            holder.ratingview.setVisibility(View.GONE);
            holder.btnBook.setVisibility(View.GONE);
            holder.txtDistance.setVisibility(View.GONE);
        } else {
            holder.btnBook.setVisibility(View.VISIBLE);

        }

        holder.btnBook.setOnClickListener(null);


        if (!isAdmin) {
            holder.btnBook.setOnClickListener(v -> {

                Intent intent = new Intent(context, StationDetailsActivity.class);
                intent.putExtra("stationId", station.getStationId());
                intent.putExtra("stationName", station.getStationName());
                intent.putExtra("city", station.getCity());
                intent.putExtra("ownerId",station.getOwnerId());
                intent.putExtra("chargerType", station.getChargerType());
                context.startActivity(intent);
            });
        }
        holder.ratingview.setOnClickListener(v -> {
            // Open ReviewsActivity and pass stationName
            Intent intent = new Intent(context, AllViewReviewsActivity.class);
            intent.putExtra("stationName", station.getStationName());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return stationList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtStationName, txtCity, txtCharger,ratingview,user,txtDistance;
        Button btnBook;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtStationName = itemView.findViewById(R.id.txtStationName);
            txtCity = itemView.findViewById(R.id.txtcity);
            txtCharger = itemView.findViewById(R.id.txtChargerType);
            btnBook = itemView.findViewById(R.id.btnbook1);
            ratingview=itemView.findViewById(R.id.rate);
            user=itemView.findViewById(R.id.user);
            txtDistance=itemView.findViewById(R.id.txtDistance);
        }
    }
}
