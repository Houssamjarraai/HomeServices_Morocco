package com.example.myapplication.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.User;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    public interface OnUserActionListener {
        void onApprove(User user);
        void onSuspend(User user);
        void onDelete(User user);
    }

    private final Context context;
    private final List<User> userList;
    private final OnUserActionListener listener;

    public UserAdapter(Context context, List<User> userList, OnUserActionListener listener) {
        this.context = context;
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = userList.get(position);

        holder.tvName.setText(user.getName());
        holder.tvEmail.setText(user.getEmail());
        holder.tvPhone.setText(user.getPhone());
        holder.tvRole.setText(user.getRole());
        holder.tvStatusBadge.setText(user.getStatus());

        String status = user.getStatus() != null ? user.getStatus().toUpperCase() : "ACTIVE";
        if (status.equals("PENDING")) {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_pending);
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_pending));
            holder.btnApprove.setVisibility(View.VISIBLE);
            holder.btnSuspend.setText("Refuser");
        } else if (status.equals("SUSPENDED")) {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_cancelled);
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_cancelled));
            holder.btnApprove.setVisibility(View.VISIBLE);
            holder.btnApprove.setText("Réactiver");
            holder.btnSuspend.setVisibility(View.GONE);
        } else {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_status_completed);
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.status_completed));
            holder.btnApprove.setVisibility(View.GONE);
            holder.btnSuspend.setVisibility(View.VISIBLE);
            holder.btnSuspend.setText("Suspendre");
        }

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            holder.btnApprove.setVisibility(View.GONE);
            holder.btnSuspend.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
        } else {
            holder.btnDelete.setVisibility(View.VISIBLE);
        }

        holder.btnApprove.setOnClickListener(v -> {
            if (listener != null) listener.onApprove(user);
        });

        holder.btnSuspend.setOnClickListener(v -> {
            if (listener != null) listener.onSuspend(user);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(user);
        });
    }

    @Override
    public int getItemCount() {
        return userList != null ? userList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvPhone, tvRole, tvStatusBadge;
        MaterialButton btnApprove, btnSuspend;
        ImageView btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvUserName);
            tvEmail = itemView.findViewById(R.id.tvUserEmail);
            tvPhone = itemView.findViewById(R.id.tvUserPhone);
            tvRole = itemView.findViewById(R.id.tvRoleTag);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnSuspend = itemView.findViewById(R.id.btnSuspend);
            btnDelete = itemView.findViewById(R.id.btnDeleteUser);
        }
    }
}
