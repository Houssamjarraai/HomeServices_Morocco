package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.adapters.ReviewAdapter;
import com.example.myapplication.models.Provider;
import com.example.myapplication.models.Review;
import com.example.myapplication.repositories.FavoriteRepository;
import com.example.myapplication.repositories.ProviderRepository;
import com.example.myapplication.repositories.ReviewRepository;
import com.example.myapplication.utils.SessionManager;

import java.util.List;
import java.util.Locale;

public class ProviderDetailsActivity extends AppCompatActivity {

    private ImageView btnBack, btnFavorite;
    private TextView tvAvatarInitials, tvProviderName, tvCategoryName;
    private TextView tvRating, tvReviewCount, tvJobsCompleted, tvExperience;
    private TextView tvBio, tvLocation, tvHourlyRate;
    private Button btnBookService;
    private androidx.recyclerview.widget.RecyclerView rvReviews;

    private ProviderRepository providerRepository;
    private ReviewRepository reviewRepository;
    private FavoriteRepository favoriteRepository;
    private SessionManager sessionManager;

    private int providerId = -1;
    private Provider currentProvider;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_provider_details);

        providerRepository = new ProviderRepository(this);
        reviewRepository = new ReviewRepository(this);
        favoriteRepository = new FavoriteRepository(this);
        sessionManager = new SessionManager(this);

        providerId = getIntent().getIntExtra("PROVIDER_ID", -1);

        btnBack = findViewById(R.id.btnBack);
        btnFavorite = findViewById(R.id.btnFavorite);
        tvAvatarInitials = findViewById(R.id.tvAvatarInitials);
        tvProviderName = findViewById(R.id.tvProviderName);
        tvCategoryName = findViewById(R.id.tvCategoryName);
        tvRating = findViewById(R.id.tvRating);
        tvReviewCount = findViewById(R.id.tvReviewCount);
        tvJobsCompleted = findViewById(R.id.tvJobsCompleted);
        tvExperience = findViewById(R.id.tvExperience);
        tvBio = findViewById(R.id.tvBio);
        tvLocation = findViewById(R.id.tvLocation);
        tvHourlyRate = findViewById(R.id.tvHourlyRate);
        btnBookService = findViewById(R.id.btnBookService);
        rvReviews = findViewById(R.id.rvReviews);

        btnBack.setOnClickListener(v -> finish());
        rvReviews.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));

        loadProviderData();

        btnBookService.setOnClickListener(v -> {
            if (currentProvider != null) {
                Intent intent = new Intent(ProviderDetailsActivity.this, BookingActivity.class);
                intent.putExtra("PROVIDER_ID", currentProvider.getId());
                intent.putExtra("CATEGORY_ID", currentProvider.getCategoryId());
                startActivity(intent);
            }
        });
    }

    private void loadProviderData() {
        currentProvider = providerRepository.getProviderById(providerId);
        if (currentProvider == null) {
            Toast.makeText(this, "Détails du professionnel introuvables", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvProviderName.setText(currentProvider.getName());
        tvCategoryName.setText(currentProvider.getCategoryName() != null ? currentProvider.getCategoryName() : "Professionnel");
        tvRating.setText(String.format(Locale.getDefault(), "%.1f ★", currentProvider.getRating()));
        tvReviewCount.setText(String.format(Locale.getDefault(), "%d avis", currentProvider.getTotalReviews()));
        tvJobsCompleted.setText(String.valueOf(currentProvider.getTotalJobs()));
        tvExperience.setText(String.format(Locale.getDefault(), "%d ans", currentProvider.getExperienceYears()));
        tvBio.setText(currentProvider.getBio());
        tvLocation.setText(currentProvider.getCity() + (currentProvider.getAddress() != null ? ", " + currentProvider.getAddress() : ""));
        tvHourlyRate.setText(String.format(Locale.getDefault(), "%.0f DH/h", currentProvider.getHourlyRate()));

        if (currentProvider.getName() != null && !currentProvider.getName().isEmpty()) {
            String[] parts = currentProvider.getName().split(" ");
            String initials = parts.length > 1 ? ("" + parts[0].charAt(0) + parts[1].charAt(0)) : ("" + parts[0].charAt(0));
            tvAvatarInitials.setText(initials.toUpperCase());
        }

        int userId = sessionManager.getUserId();
        boolean isFav = userId > 0 && favoriteRepository.isFavorite(userId, currentProvider.getId());
        btnFavorite.setImageResource(isFav ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);

        btnFavorite.setOnClickListener(v -> {
            if (userId > 0) {
                boolean newFav = favoriteRepository.toggleFavorite(userId, currentProvider.getId());
                btnFavorite.setImageResource(newFav ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);
            }
        });

        List<Review> reviews = reviewRepository.getReviewsForProvider(currentProvider.getId());
        ReviewAdapter reviewAdapter = new ReviewAdapter(this, reviews);
        rvReviews.setAdapter(reviewAdapter);
    }
}
