package com.igap.electrago.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.igap.electrago.R;

import java.util.List;

public class AdminReviewAdapter
        extends RecyclerView.Adapter<AdminReviewAdapter.ViewHolder> {

    Context context;
    List<ReviewModel> list;

    public AdminReviewAdapter(Context context, List<ReviewModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_admin_review, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {

        ReviewModel r = list.get(pos);

        h.txtUserName.setText("User: " + r.getName());
        h.txtStationName.setText("Station: " +r.getStationName());
        h.txtRating.setText("Rating: " + r.getRating());
        h.txtReview.setText("Review: " + r.getReview());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtUserName, txtStationName, txtRating, txtReview;

        public ViewHolder(@NonNull View v) {
            super(v);
            txtUserName = v.findViewById(R.id.txtUserName);
            txtStationName = v.findViewById(R.id.txtStationName);
            txtRating = v.findViewById(R.id.txtRating);
            txtReview = v.findViewById(R.id.txtReview);
        }
    }
}
