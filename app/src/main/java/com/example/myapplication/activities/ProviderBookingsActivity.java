package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.adapters.BookingAdapter;
import com.example.myapplication.models.Booking;
import com.example.myapplication.models.Provider;
import com.example.myapplication.repositories.BookingRepository;
import com.example.myapplication.repositories.ProviderRepository;
import com.example.myapplication.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

public class ProviderBookingsActivity extends AppCompatActivity {

    private ChipGroup chipGroupStatus;
    private androidx.recyclerview.widget.RecyclerView rvBookings;
    private LinearLayout layoutEmptyState;
    private BottomNavigationView bottomNavigation;

    private ProviderRepository providerRepository;
    private BookingRepository bookingRepository;
    private SessionManager sessionManager;
    private Provider currentProvider;

    private String currentStatusFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_provider_bookings);

        providerRepository = new ProviderRepository(this);
        bookingRepository = new BookingRepository(this);
        sessionManager = new SessionManager(this);

        chipGroupStatus = findViewById(R.id.chipGroupStatus);
        rvBookings = findViewById(R.id.rvProviderBookings);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        rvBookings.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));

        currentProvider = providerRepository.getProviderByUserId(sessionManager.getUserId());

        chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chipPending)) currentStatusFilter = "PENDING";
            else if (checkedIds.contains(R.id.chipAccepted)) currentStatusFilter = "ACCEPTED";
            else if (checkedIds.contains(R.id.chipInProgress)) currentStatusFilter = "IN_PROGRESS";
            else if (checkedIds.contains(R.id.chipCompleted)) currentStatusFilter = "COMPLETED";
            else currentStatusFilter = "ALL";
            loadBookings();
        });

        loadBookings();
        setupBottomNavigation();
    }

    private void loadBookings() {
        if (currentProvider == null) return;

        List<Booking> list = bookingRepository.getBookingsForProvider(currentProvider.getId(), currentStatusFilter);

        if (list == null || list.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            rvBookings.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            rvBookings.setVisibility(View.VISIBLE);

            BookingAdapter adapter = new BookingAdapter(this, list, true, new BookingAdapter.OnBookingActionListener() {
                @Override
                public void onBookingClick(Booking booking) {
                    openBookingDetails(booking);
                }

                @Override
                public void onPrimaryAction(Booking booking) {
                    String status = booking.getStatus() != null ? booking.getStatus().toUpperCase() : "PENDING";
                    if ("PENDING".equals(status)) {
                        bookingRepository.updateBookingStatus(booking.getId(), "ACCEPTED");
                    } else if ("ACCEPTED".equals(status)) {
                        bookingRepository.updateBookingStatus(booking.getId(), "IN_PROGRESS");
                    } else if ("IN_PROGRESS".equals(status)) {
                        bookingRepository.updateBookingStatus(booking.getId(), "COMPLETED");
                        providerRepository.incrementJobsCompleted(currentProvider.getId());
                    } else {
                        openBookingDetails(booking);
                        return;
                    }
                    loadBookings();
                }

                @Override
                public void onSecondaryAction(Booking booking) {
                    bookingRepository.updateBookingStatus(booking.getId(), "CANCELLED");
                    loadBookings();
                }
            });
            rvBookings.setAdapter(adapter);
        }
    }

    private void openBookingDetails(Booking booking) {
        Intent intent = new Intent(ProviderBookingsActivity.this, BookingDetailsActivity.class);
        intent.putExtra("BOOKING_ID", booking.getId());
        startActivity(intent);
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_provider_bookings);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_provider_dashboard) {
                startActivity(new Intent(ProviderBookingsActivity.this, ProviderDashboardActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_provider_profile) {
                startActivity(new Intent(ProviderBookingsActivity.this, ProviderProfileActivity.class));
                finish();
                return true;
            }
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings();
        bottomNavigation.setSelectedItemId(R.id.nav_provider_bookings);
    }
}
