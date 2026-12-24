package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.adapters.CategoryAdapter;
import com.example.myapplication.adapters.ProviderAdapter;
import com.example.myapplication.models.Booking;
import com.example.myapplication.models.Category;
import com.example.myapplication.models.Provider;
import com.example.myapplication.repositories.BookingRepository;
import com.example.myapplication.repositories.CategoryRepository;
import com.example.myapplication.repositories.ProviderRepository;
import com.example.myapplication.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;
import java.util.Locale;

public class CustomerHomeActivity extends AppCompatActivity {

    private TextView tvCustomerName;
    private View searchBox;
    private TextView tvViewAllCategories, tvViewAllProviders;
    private androidx.recyclerview.widget.RecyclerView rvCategories, rvProviders;
    private LinearLayout layoutRecentBooking;
    private BottomNavigationView bottomNavigation;

    private CategoryRepository categoryRepository;
    private ProviderRepository providerRepository;
    private BookingRepository bookingRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_home);

        sessionManager = new SessionManager(this);
        categoryRepository = new CategoryRepository(this);
        providerRepository = new ProviderRepository(this);
        bookingRepository = new BookingRepository(this);

        tvCustomerName = findViewById(R.id.tvCustomerName);
        searchBox = findViewById(R.id.searchBox);
        tvViewAllCategories = findViewById(R.id.tvViewAllCategories);
        tvViewAllProviders = findViewById(R.id.tvViewAllProviders);
        rvCategories = findViewById(R.id.rvCategoriesHorizontal);
        rvProviders = findViewById(R.id.rvPopularProviders);
        layoutRecentBooking = findViewById(R.id.layoutRecentBooking);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        tvCustomerName.setText(sessionManager.getUserName());

        searchBox.setOnClickListener(v -> startActivity(new Intent(CustomerHomeActivity.this, ServiceListActivity.class)));
        tvViewAllCategories.setOnClickListener(v -> startActivity(new Intent(CustomerHomeActivity.this, CategoriesActivity.class)));
        tvViewAllProviders.setOnClickListener(v -> startActivity(new Intent(CustomerHomeActivity.this, ServiceListActivity.class)));

        setupCategoriesList();
        setupProvidersList();
        setupRecentBooking();
        setupBottomNavigation();
    }

    private void setupCategoriesList() {
        List<Category> categories = categoryRepository.getAllCategories();
        rvCategories.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this, androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL, false));
        CategoryAdapter adapter = new CategoryAdapter(this, categories, false, category -> {
            Intent intent = new Intent(CustomerHomeActivity.this, ServiceListActivity.class);
            intent.putExtra("CATEGORY_ID", category.getId());
            startActivity(intent);
        });
        rvCategories.setAdapter(adapter);
    }

    private void setupProvidersList() {
        List<Provider> popularProviders = providerRepository.getPopularProviders(5);
        rvProviders.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));
        ProviderAdapter adapter = new ProviderAdapter(this, popularProviders, provider -> {
            Intent intent = new Intent(CustomerHomeActivity.this, ProviderDetailsActivity.class);
            intent.putExtra("PROVIDER_ID", provider.getId());
            startActivity(intent);
        });
        rvProviders.setAdapter(adapter);
    }

    private void setupRecentBooking() {
        int userId = sessionManager.getUserId();
        List<Booking> bookings = bookingRepository.getBookingsForCustomer(userId, "ALL");
        if (bookings != null && !bookings.isEmpty()) {
            layoutRecentBooking.setVisibility(View.VISIBLE);
            Booking recent = bookings.get(0);
            View card = findViewById(R.id.cardRecentBooking);
            TextView tvServiceName = card.findViewById(R.id.tvServiceName);
            TextView tvStatus = card.findViewById(R.id.tvStatusBadge);
            TextView tvPerson = card.findViewById(R.id.tvPersonName);
            TextView tvDate = card.findViewById(R.id.tvBookingDate);
            TextView tvPrice = card.findViewById(R.id.tvTotalPrice);

            tvServiceName.setText(recent.getServiceName());
            tvStatus.setText(recent.getStatus());
            tvPerson.setText("Artisan: " + recent.getProviderName());
            tvDate.setText(recent.getBookingDate() + " à " + recent.getBookingTime());
            tvPrice.setText(String.format(Locale.getDefault(), "Total: %.0f DH", recent.getTotalPrice()));

            card.setOnClickListener(v -> {
                Intent intent = new Intent(CustomerHomeActivity.this, BookingDetailsActivity.class);
                intent.putExtra("BOOKING_ID", recent.getId());
                startActivity(intent);
            });
        } else {
            layoutRecentBooking.setVisibility(View.GONE);
        }
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_home);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_categories) {
                startActivity(new Intent(CustomerHomeActivity.this, CategoriesActivity.class));
                return true;
            } else if (itemId == R.id.nav_bookings) {
                startActivity(new Intent(CustomerHomeActivity.this, MyBookingsActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(CustomerHomeActivity.this, CustomerProfileActivity.class));
                return true;
            }
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupRecentBooking();
        bottomNavigation.setSelectedItemId(R.id.nav_home);
    }
}
