package com.example.myapplication.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.Booking;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.ViewHolder> {

    public interface OnBookingActionListener {
        void onBookingClick(Booking booking);
        void onPrimaryAction(Booking booking); // e.g. Accept, Start, Complete, Details
        void onSecondaryAction(Booking booking); // e.g. Reject, Cancel
    }

    private final Context context;
    private final List<Booking> bookingList;
    private final boolean isProviderView;
    private final OnBookingActionListener listener;

    public BookingAdapter(Context context, List<Booking> bookingList, boolean isProviderView, OnBookingActionListener listener) {
        this.context = context;
        this.bookingList = bookingList;
        this.isProviderView = isProviderView;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Booking booking = bookingList.get(position);

        holder.tvServiceName.setText(booking.getServiceName() != null ? booking.getServiceName() : "Service");
        holder.tvBookingDate.setText(String.format("%s à %s", booking.getBookingDate(), booking.getBookingTime()));
        holder.tvTotalPrice.setText(String.format(Locale.getDefault(), "Total: %.0f DH", booking.getTotalPrice()));

        if (isProviderView) {
            holder.tvPersonName.setText("Client: " + booking.getCustomerName());
        } else {
            holder.tvPersonName.setText("Artisan: " + booking.getProviderName());
        }

        // Configure Status Badge
        setupStatusBadge(holder.tvStatusBadge, booking.getStatus());

        // Configure Action Buttons
        setupActionButtons(holder, booking);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onBookingClick(booking);
        });
    }

    private void setupStatusBadge(TextView tvStatus, String status) {
        if (status == null) status = "PENDING";

        String displayStatus = status;
        switch (status.toUpperCase()) {
            case "PENDING":
                displayStatus = "En attente";
                tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_pending));
                break;
            case "ACCEPTED":
                displayStatus = "Accepté";
                tvStatus.setBackgroundResource(R.drawable.bg_status_accepted);
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_accepted));
                break;
            case "IN_PROGRESS":
                displayStatus = "En cours";
                tvStatus.setBackgroundResource(R.drawable.bg_status_in_progress);
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_in_progress));
                break;
            case "COMPLETED":
                displayStatus = "Terminé";
                tvStatus.setBackgroundResource(R.drawable.bg_status_completed);
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_completed));
                break;
            case "CANCELLED":
                displayStatus = "Annulé";
                tvStatus.setBackgroundResource(R.drawable.bg_status_cancelled);
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_cancelled));
                break;
            default:
                tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
                tvStatus.setTextColor(Color.GRAY);
                break;
        }
        tvStatus.setText(displayStatus);
    }

    private void setupActionButtons(ViewHolder holder, Booking booking) {
        holder.btnPrimary.setVisibility(View.VISIBLE);
        holder.btnSecondary.setVisibility(View.GONE);

        String status = booking.getStatus() != null ? booking.getStatus().toUpperCase() : "PENDING";

        if (isProviderView) {
            if (status.equals("PENDING")) {
                holder.btnPrimary.setText("Accepter");
                holder.btnPrimary.setBackgroundColor(ContextCompat.getColor(context, R.color.status_completed));
                holder.btnSecondary.setText("Refuser");
                holder.btnSecondary.setVisibility(View.VISIBLE);
            } else if (status.equals("ACCEPTED")) {
                holder.btnPrimary.setText("Démarrer");
                holder.btnPrimary.setBackgroundColor(ContextCompat.getColor(context, R.color.status_in_progress));
            } else if (status.equals("IN_PROGRESS")) {
                holder.btnPrimary.setText("Terminer");
                holder.btnPrimary.setBackgroundColor(ContextCompat.getColor(context, R.color.status_completed));
            } else {
                holder.btnPrimary.setText("Détails");
                holder.btnPrimary.setBackgroundColor(ContextCompat.getColor(context, R.color.navy_primary));
            }
        } else {
            // Customer View
            if (status.equals("PENDING")) {
                holder.btnPrimary.setText("Détails");
                holder.btnSecondary.setText("Annuler");
                holder.btnSecondary.setVisibility(View.VISIBLE);
            } else if (status.equals("COMPLETED")) {
                holder.btnPrimary.setText("Avis / Détails");
            } else {
                holder.btnPrimary.setText("Détails");
            }
        }

        holder.btnPrimary.setOnClickListener(v -> {
            if (listener != null) listener.onPrimaryAction(booking);
        });

        holder.btnSecondary.setOnClickListener(v -> {
            if (listener != null) listener.onSecondaryAction(booking);
        });
    }

    @Override
    public int getItemCount() {
        return bookingList != null ? bookingList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvServiceName, tvStatusBadge, tvPersonName, tvBookingDate, tvTotalPrice;
        LinearLayout layoutActionButtons;
        MaterialButton btnPrimary, btnSecondary;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvServiceName = itemView.findViewById(R.id.tvServiceName);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
            tvPersonName = itemView.findViewById(R.id.tvPersonName);
            tvBookingDate = itemView.findViewById(R.id.tvBookingDate);
            tvTotalPrice = itemView.findViewById(R.id.tvTotalPrice);
            layoutActionButtons = itemView.findViewById(R.id.layoutActionButtons);
            btnPrimary = itemView.findViewById(R.id.btnPrimaryAction);
            btnSecondary = itemView.findViewById(R.id.btnSecondaryAction);
        }
    }
}
