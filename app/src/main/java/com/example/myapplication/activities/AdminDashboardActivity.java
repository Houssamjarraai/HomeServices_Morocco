package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.repositories.BookingRepository;
import com.example.myapplication.repositories.UserRepository;
import com.example.myapplication.utils.SessionManager;

public class AdminDashboardActivity extends AppCompatActivity {

    private ImageView btnLogout;
    private TextView tvTotalCustomers, tvTotalProviders, tvPendingApprovals, tvTotalBookings;
    private Button btnManageUsers, btnManageCategories;

    private UserRepository userRepository;
    private BookingRepository bookingRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        userRepository = new UserRepository(this);
        bookingRepository = new BookingRepository(this);
        sessionManager = new SessionManager(this);

        btnLogout = findViewById(R.id.btnLogout);
        tvTotalCustomers = findViewById(R.id.tvTotalCustomers);
        tvTotalProviders = findViewById(R.id.tvTotalProviders);
        tvPendingApprovals = findViewById(R.id.tvPendingApprovals);
        tvTotalBookings = findViewById(R.id.tvTotalBookings);
        btnManageUsers = findViewById(R.id.btnManageUsers);
        btnManageCategories = findViewById(R.id.btnManageCategories);

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(AdminDashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnManageUsers.setOnClickListener(v -> startActivity(new Intent(AdminDashboardActivity.this, ManageUsersActivity.class)));
        btnManageCategories.setOnClickListener(v -> startActivity(new Intent(AdminDashboardActivity.this, ManageCategoriesActivity.class)));

        loadMetrics();
    }

    private void loadMetrics() {
        int customersCount = userRepository.getUserCountByRole("CUSTOMER");
        int providersCount = userRepository.getUserCountByRole("PROVIDER");
        int pendingCount = userRepository.getPendingProvidersCount();
        int bookingsCount = bookingRepository.getTotalBookingsCount();

        tvTotalCustomers.setText(String.valueOf(customersCount));
        tvTotalProviders.setText(String.valueOf(providersCount));
        tvPendingApprovals.setText(String.valueOf(pendingCount));
        tvTotalBookings.setText(String.valueOf(bookingsCount));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMetrics();
    }
}
