package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.models.Category;
import com.example.myapplication.models.Provider;
import com.example.myapplication.models.User;
import com.example.myapplication.repositories.CategoryRepository;
import com.example.myapplication.repositories.ProviderRepository;
import com.example.myapplication.repositories.UserRepository;
import com.example.myapplication.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class ProviderProfileActivity extends AppCompatActivity {

    private TextView tvInitials, tvProviderName, tvProviderEmail;
    private EditText etFullName, etPhone, etCity, etHourlyRate, etBio;
    private Spinner spinnerCategory;
    private Button btnSaveProfile, btnLogout;
    private BottomNavigationView bottomNavigation;

    private UserRepository userRepository;
    private ProviderRepository providerRepository;
    private CategoryRepository categoryRepository;
    private SessionManager sessionManager;

    private Provider currentProvider;
    private List<Category> categoryList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_provider_profile);

        userRepository = new UserRepository(this);
        providerRepository = new ProviderRepository(this);
        categoryRepository = new CategoryRepository(this);
        sessionManager = new SessionManager(this);

        tvInitials = findViewById(R.id.tvInitials);
        tvProviderName = findViewById(R.id.tvProviderName);
        tvProviderEmail = findViewById(R.id.tvProviderEmail);
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etCity = findViewById(R.id.etCity);
        etHourlyRate = findViewById(R.id.etHourlyRate);
        etBio = findViewById(R.id.etBio);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnLogout = findViewById(R.id.btnLogout);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        setupCategorySpinner();
        loadProviderData();

        btnSaveProfile.setOnClickListener(v -> handleSaveProfile());
        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(ProviderProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        setupBottomNavigation();
    }

    private void setupCategorySpinner() {
        categoryList = categoryRepository.getAllCategories();
        List<String> names = new ArrayList<>();
        for (Category c : categoryList) {
            names.add(c.getName());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void loadProviderData() {
        int userId = sessionManager.getUserId();
        currentProvider = providerRepository.getProviderByUserId(userId);
        User user = userRepository.getUserById(userId);

        if (user != null) {
            tvProviderName.setText(user.getName());
            tvProviderEmail.setText(user.getEmail());
            etFullName.setText(user.getName());
            etPhone.setText(user.getPhone());

            if (user.getName() != null && !user.getName().isEmpty()) {
                String[] parts = user.getName().split(" ");
                String initials = parts.length > 1 ? ("" + parts[0].charAt(0) + parts[1].charAt(0)) : ("" + parts[0].charAt(0));
                tvInitials.setText(initials.toUpperCase());
            }
        }

        if (currentProvider != null) {
            etCity.setText(currentProvider.getCity());
            etHourlyRate.setText(String.valueOf(currentProvider.getHourlyRate()));
            etBio.setText(currentProvider.getBio());

            if (categoryList != null) {
                for (int i = 0; i < categoryList.size(); i++) {
                    if (categoryList.get(i).getId() == currentProvider.getCategoryId()) {
                        spinnerCategory.setSelection(i);
                        break;
                    }
                }
            }
        }
    }

    private void handleSaveProfile() {
        String name = etFullName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String bio = etBio.getText().toString().trim();
        double rate = 150.0;
        try {
            rate = Double.parseDouble(etHourlyRate.getText().toString().trim());
        } catch (Exception ignored) {}

        if (name.isEmpty()) {
            etFullName.setError("Le nom ne peut pas être vide");
            return;
        }

        int userId = sessionManager.getUserId();
        userRepository.updateProfile(userId, name, phone, sessionManager.getUserEmail());

        if (currentProvider != null) {
            int catIndex = spinnerCategory.getSelectedItemPosition();
            int catId = (categoryList != null && catIndex < categoryList.size()) ? categoryList.get(catIndex).getId() : currentProvider.getCategoryId();

            providerRepository.updateProviderProfile(
                    currentProvider.getId(),
                    catId,
                    bio,
                    city,
                    currentProvider.getAddress(),
                    rate,
                    currentProvider.isAvailable()
            );
        }

        sessionManager.createSession(userId, name, sessionManager.getUserEmail(), sessionManager.getUserRole());
        Toast.makeText(this, "Profil mis à jour avec succès !", Toast.LENGTH_SHORT).show();
        loadProviderData();
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_provider_profile);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_provider_dashboard) {
                startActivity(new Intent(ProviderProfileActivity.this, ProviderDashboardActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_provider_bookings) {
                startActivity(new Intent(ProviderProfileActivity.this, ProviderBookingsActivity.class));
                finish();
                return true;
            }
            return true;
        });
    }
}
