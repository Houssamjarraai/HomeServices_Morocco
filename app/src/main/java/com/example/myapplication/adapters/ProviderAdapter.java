package com.example.myapplication.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.Provider;
import com.example.myapplication.repositories.FavoriteRepository;
import com.example.myapplication.utils.SessionManager;

import java.util.List;
import java.util.Locale;

public class ProviderAdapter extends RecyclerView.Adapter<ProviderAdapter.ViewHolder> {

    public interface OnProviderClickListener {
        void onProviderClick(Provider provider);
    }

    private final Context context;
    private final List<Provider> providerList;
    private final OnProviderClickListener listener;
    private final FavoriteRepository favoriteRepo;
    private final int currentCustomerId;

    public ProviderAdapter(Context context, List<Provider> providerList, OnProviderClickListener listener) {
        this.context = context;
        this.providerList = providerList;
        this.listener = listener;
        this.favoriteRepo = new FavoriteRepository(context);
        this.currentCustomerId = new SessionManager(context).getUserId();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_provider_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Provider provider = providerList.get(position);

        holder.tvName.setText(provider.getName());
        holder.tvCategory.setText(provider.getCategoryName() != null ? provider.getCategoryName() : "Service");

        String locationText = provider.getCity();
        if (provider.getAddress() != null && !provider.getAddress().isEmpty()) {
            locationText += " - " + provider.getAddress();
        }
        holder.tvCity.setText(locationText);

        holder.tvRating.setText(String.format(Locale.getDefault(), "%.1f", provider.getRating()));
        holder.tvReviewCount.setText(String.format(Locale.getDefault(), "(%d avis)", provider.getTotalReviews()));
        holder.tvHourlyRate.setText(String.format(Locale.getDefault(), "%.0f DH/h", provider.getHourlyRate()));

        // Set Initials
        if (provider.getName() != null && !provider.getName().isEmpty()) {
            String[] parts = provider.getName().split(" ");
            String initials = parts.length > 1 ? ("" + parts[0].charAt(0) + parts[1].charAt(0)) : ("" + parts[0].charAt(0));
            holder.tvInitials.setText(initials.toUpperCase());
        }

        // Favorite State
        boolean isFav = currentCustomerId > 0 && favoriteRepo.isFavorite(currentCustomerId, provider.getId());
        holder.btnFavorite.setImageResource(isFav ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);

        holder.btnFavorite.setOnClickListener(v -> {
            if (currentCustomerId > 0) {
                boolean newFav = favoriteRepo.toggleFavorite(currentCustomerId, provider.getId());
                holder.btnFavorite.setImageResource(newFav ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onProviderClick(provider);
        });
    }

    @Override
    public int getItemCount() {
        return providerList != null ? providerList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvInitials, tvName, tvCategory, tvCity, tvRating, tvReviewCount, tvHourlyRate;
        ImageView btnFavorite;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(R.id.tvAvatarInitials);
            tvName = itemView.findViewById(R.id.tvProviderName);
            tvCategory = itemView.findViewById(R.id.tvCategoryName);
            tvCity = itemView.findViewById(R.id.tvCity);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvReviewCount = itemView.findViewById(R.id.tvReviewCount);
            tvHourlyRate = itemView.findViewById(R.id.tvHourlyRate);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
        }
    }
}
