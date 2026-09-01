package com.igap.electrago.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.igap.electrago.R;

import java.util.ArrayList;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.ViewHolder> {

    Context context;
    ArrayList<UserModel> userList;

    public AdminUserAdapter(Context context, ArrayList<UserModel> userList) {
        this.context = context;
        this.userList = userList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_admin_user, parent, false);
        return new ViewHolder(v);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        UserModel u = userList.get(pos);
        h.txtName.setText(u.name);
        h.txtEmail.setText(u.email);
        h.txtMobile.setText(u.mobile);
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtEmail, txtMobile;

        public ViewHolder(@NonNull View v)
        {
            super(v);
            txtName = v.findViewById(R.id.txtUserName);
            txtEmail = v.findViewById(R.id.txtUserEmail);
            txtMobile = v.findViewById(R.id.txtUserMobile);
        }
    }
}
