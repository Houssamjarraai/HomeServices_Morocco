package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.adapters.BookingAdapter;
import com.example.myapplication.models.Booking;
import com.example.myapplication.repositories.BookingRepository;
import com.example.myapplication.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

public class MyBookingsActivity extends AppCompatActivity {

    private ChipGroup chipGroupStatus;
    private androidx.recyclerview.widget.RecyclerView rvBookings;
    private LinearLayout layoutEmptyState;
    private BottomNavigationView bottomNavigation;

    private BookingRepository bookingRepository;
    private SessionManager sessionManager;
    private String currentStatusFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        bookingRepository = new BookingRepository(this);
        sessionManager = new SessionManager(this);

        chipGroupStatus = findViewById(R.id.chipGroupStatus);
        rvBookings = findViewById(R.id.rvBookings);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        rvBookings.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));

        chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chipPending)) currentStatusFilter = "PENDING";
            else if (checkedIds.contains(R.id.chipAccepted)) currentStatusFilter = "ACCEPTED";
            else if (checkedIds.contains(R.id.chipInProgress)) currentStatusFilter = "IN_PROGRESS";
            else if (checkedIds.contains(R.id.chipCompleted)) currentStatusFilter = "COMPLETED";
            else if (checkedIds.contains(R.id.chipCancelled)) currentStatusFilter = "CANCELLED";
            else currentStatusFilter = "ALL";
            loadBookings();
        });

        loadBookings();
        setupBottomNavigation();
    }

    private void loadBookings() {
        int customerId = sessionManager.getUserId();
        List<Booking> list = bookingRepository.getBookingsForCustomer(customerId, currentStatusFilter);

        if (list == null || list.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            rvBookings.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            rvBookings.setVisibility(View.VISIBLE);

            BookingAdapter adapter = new BookingAdapter(this, list, false, new BookingAdapter.OnBookingActionListener() {
                @Override
                public void onBookingClick(Booking booking) {
                    openBookingDetails(booking);
                }

                @Override
                public void onPrimaryAction(Booking booking) {
                    openBookingDetails(booking);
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
        Intent intent = new Intent(MyBookingsActivity.this, BookingDetailsActivity.class);
        intent.putExtra("BOOKING_ID", booking.getId());
        startActivity(intent);
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_bookings);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(MyBookingsActivity.this, CustomerHomeActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_categories) {
                startActivity(new Intent(MyBookingsActivity.this, CategoriesActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(MyBookingsActivity.this, CustomerProfileActivity.class));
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
        bottomNavigation.setSelectedItemId(R.id.nav_bookings);
    }
}
