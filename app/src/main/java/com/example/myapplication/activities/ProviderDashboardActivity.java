package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.adapters.BookingAdapter;
import com.example.myapplication.models.Booking;
import com.example.myapplication.models.Provider;
import com.example.myapplication.repositories.BookingRepository;
import com.example.myapplication.repositories.ProviderRepository;
import com.example.myapplication.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.List;
import java.util.Locale;

public class ProviderDashboardActivity extends AppCompatActivity {

    private TextView tvProviderName, tvEarnings, tvPendingCount, tvCompletedJobs, tvRating;
    private SwitchMaterial switchAvailability;
    private androidx.recyclerview.widget.RecyclerView rvIncomingBookings;
    private BottomNavigationView bottomNavigation;

    private ProviderRepository providerRepository;
    private BookingRepository bookingRepository;
    private SessionManager sessionManager;
    private Provider currentProvider;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_provider_dashboard);

        providerRepository = new ProviderRepository(this);
        bookingRepository = new BookingRepository(this);
        sessionManager = new SessionManager(this);

        tvProviderName = findViewById(R.id.tvProviderName);
        tvEarnings = findViewById(R.id.tvEarnings);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvCompletedJobs = findViewById(R.id.tvCompletedJobs);
        tvRating = findViewById(R.id.tvRating);
        switchAvailability = findViewById(R.id.switchAvailability);
        rvIncomingBookings = findViewById(R.id.rvIncomingBookings);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        rvIncomingBookings.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));

        loadProviderDashboard();
        setupBottomNavigation();
    }

    private void loadProviderDashboard() {
        int userId = sessionManager.getUserId();
        currentProvider = providerRepository.getProviderByUserId(userId);

        if (currentProvider == null) {
            Toast.makeText(this, "Compte professionnel introuvable.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvProviderName.setText(currentProvider.getName());
        switchAvailability.setChecked(currentProvider.isAvailable());

        double earnings = bookingRepository.getTotalEarningsForProvider(currentProvider.getId());
        int pending = bookingRepository.getBookingCountForProvider(currentProvider.getId(), "PENDING");
        int completed = bookingRepository.getBookingCountForProvider(currentProvider.getId(), "COMPLETED");

        tvEarnings.setText(String.format(Locale.getDefault(), "%.0f DH", earnings));
        tvPendingCount.setText(String.valueOf(pending));
        tvCompletedJobs.setText(String.valueOf(completed));
        tvRating.setText(String.format(Locale.getDefault(), "%.1f ★", currentProvider.getRating()));

        switchAvailability.setOnCheckedChangeListener((buttonView, isChecked) -> {
            providerRepository.updateProviderProfile(
                    currentProvider.getId(),
                    currentProvider.getCategoryId(),
                    currentProvider.getBio(),
                    currentProvider.getCity(),
                    currentProvider.getAddress(),
                    currentProvider.getHourlyRate(),
                    isChecked
            );
            Toast.makeText(this, isChecked ? "Statut : Disponible" : "Statut : Indisponible", Toast.LENGTH_SHORT).show();
        });

        List<Booking> incoming = bookingRepository.getBookingsForProvider(currentProvider.getId(), "PENDING");
        BookingAdapter adapter = new BookingAdapter(this, incoming, true, new BookingAdapter.OnBookingActionListener() {
            @Override
            public void onBookingClick(Booking booking) {
                openBookingDetails(booking);
            }

            @Override
            public void onPrimaryAction(Booking booking) {
                bookingRepository.updateBookingStatus(booking.getId(), "ACCEPTED");
                loadProviderDashboard();
            }

            @Override
            public void onSecondaryAction(Booking booking) {
                bookingRepository.updateBookingStatus(booking.getId(), "CANCELLED");
                loadProviderDashboard();
            }
        });
        rvIncomingBookings.setAdapter(adapter);
    }

    private void openBookingDetails(Booking booking) {
        Intent intent = new Intent(ProviderDashboardActivity.this, BookingDetailsActivity.class);
        intent.putExtra("BOOKING_ID", booking.getId());
        startActivity(intent);
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_provider_dashboard);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_provider_bookings) {
                startActivity(new Intent(ProviderDashboardActivity.this, ProviderBookingsActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_provider_profile) {
                startActivity(new Intent(ProviderDashboardActivity.this, ProviderProfileActivity.class));
                finish();
                return true;
            }
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProviderDashboard();
        bottomNavigation.setSelectedItemId(R.id.nav_provider_dashboard);
    }
}
