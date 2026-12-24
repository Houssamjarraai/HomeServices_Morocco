package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.adapters.AddressAdapter;
import com.example.myapplication.models.Address;
import com.example.myapplication.models.User;
import com.example.myapplication.repositories.AddressRepository;
import com.example.myapplication.repositories.UserRepository;
import com.example.myapplication.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class CustomerProfileActivity extends AppCompatActivity {

    private TextView tvUserName, tvUserEmail, tvAddAddress;
    private EditText etFullName, etPhone;
    private Button btnSaveProfile, btnLogout;
    private androidx.recyclerview.widget.RecyclerView rvAddresses;
    private BottomNavigationView bottomNavigation;

    private UserRepository userRepository;
    private AddressRepository addressRepository;
    private SessionManager sessionManager;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_profile);

        userRepository = new UserRepository(this);
        addressRepository = new AddressRepository(this);
        sessionManager = new SessionManager(this);

        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvAddAddress = findViewById(R.id.btnAddAddress);
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnLogout = findViewById(R.id.btnLogout);
        rvAddresses = findViewById(R.id.rvAddresses);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        rvAddresses.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));

        loadUserData();
        loadAddresses();

        btnSaveProfile.setOnClickListener(v -> handleSaveProfile());
        tvAddAddress.setOnClickListener(v -> openAddAddressDialog());
        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(CustomerProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        setupBottomNavigation();
    }

    private void loadUserData() {
        int userId = sessionManager.getUserId();
        currentUser = userRepository.getUserById(userId);
        if (currentUser != null) {
            tvUserName.setText(currentUser.getName());
            tvUserEmail.setText(currentUser.getEmail());
            etFullName.setText(currentUser.getName());
            etPhone.setText(currentUser.getPhone());
        }
    }

    private void loadAddresses() {
        int userId = sessionManager.getUserId();
        List<Address> list = addressRepository.getAddressesForCustomer(userId);
        AddressAdapter adapter = new AddressAdapter(this, list, new AddressAdapter.OnAddressClickListener() {
            @Override
            public void onAddressClick(Address address) {}

            @Override
            public void onDeleteClick(Address address) {
                addressRepository.deleteAddress(address.getId());
                loadAddresses();
            }
        });
        rvAddresses.setAdapter(adapter);
    }

    private void handleSaveProfile() {
        String name = etFullName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (name.isEmpty()) {
            etFullName.setError("Le nom ne peut pas être vide");
            return;
        }

        int userId = sessionManager.getUserId();
        boolean success = userRepository.updateProfile(userId, name, phone, sessionManager.getUserEmail());
        if (success) {
            sessionManager.createSession(userId, name, sessionManager.getUserEmail(), sessionManager.getUserRole());
            tvUserName.setText(name);
            Toast.makeText(this, "Profil mis à jour avec succès !", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Échec de la mise à jour.", Toast.LENGTH_SHORT).show();
        }
    }

    private void openAddAddressDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_address, null);
        EditText etAddressLabel = dialogView.findViewById(R.id.etAddressLabel);
        EditText etFullAddress = dialogView.findViewById(R.id.etFullAddress);
        CheckBox cbIsDefault = dialogView.findViewById(R.id.cbIsDefault);

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("Ajouter", (dialog, which) -> {
                    String label = etAddressLabel.getText().toString().trim();
                    String full = etFullAddress.getText().toString().trim();
                    boolean isDef = cbIsDefault.isChecked();

                    if (!full.isEmpty()) {
                        addressRepository.addAddress(sessionManager.getUserId(), label.isEmpty() ? "Adresse" : label, full, isDef);
                        loadAddresses();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_profile);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(CustomerProfileActivity.this, CustomerHomeActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_categories) {
                startActivity(new Intent(CustomerProfileActivity.this, CategoriesActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_bookings) {
                startActivity(new Intent(CustomerProfileActivity.this, MyBookingsActivity.class));
                finish();
                return true;
            }
            return true;
        });
    }
}
