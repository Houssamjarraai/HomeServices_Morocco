package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.models.Category;
import com.example.myapplication.repositories.CategoryRepository;
import com.example.myapplication.repositories.ProviderRepository;
import com.example.myapplication.repositories.UserRepository;
import com.example.myapplication.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class RegisterActivity extends AppCompatActivity {

    private RadioGroup rgRole;
    private RadioButton rbCustomer, rbProvider;
    private EditText etFullName, etEmail, etPhone, etPassword;
    private LinearLayout layoutProviderFields;
    private Spinner spinnerCategory;
    private EditText etCity, etHourlyRate, etBio;
    private Button btnRegister;
    private TextView tvLoginLink;

    private UserRepository userRepository;
    private ProviderRepository providerRepository;
    private CategoryRepository categoryRepository;
    private SessionManager sessionManager;

    private List<Category> categoryList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        userRepository = new UserRepository(this);
        providerRepository = new ProviderRepository(this);
        categoryRepository = new CategoryRepository(this);
        sessionManager = new SessionManager(this);

        rgRole = findViewById(R.id.rgRole);
        rbCustomer = findViewById(R.id.rbCustomer);
        rbProvider = findViewById(R.id.rbProvider);
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        layoutProviderFields = findViewById(R.id.layoutProviderFields);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etCity = findViewById(R.id.etCity);
        etHourlyRate = findViewById(R.id.etHourlyRate);
        etBio = findViewById(R.id.etBio);
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginLink = findViewById(R.id.tvLoginLink);

        setupCategorySpinner();

        rgRole.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbProvider) {
                layoutProviderFields.setVisibility(View.VISIBLE);
            } else {
                layoutProviderFields.setVisibility(View.GONE);
            }
        });

        btnRegister.setOnClickListener(v -> handleRegister());
        tvLoginLink.setOnClickListener(v -> finish());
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

    private void handleRegister() {
        String name = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etFullName.setError("Le nom complet est requis");
            etFullName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Adresse email valide requise");
            etEmail.requestFocus();
            return;
        }

        if (userRepository.isEmailRegistered(email)) {
            etEmail.setError("Cet email est déjà enregistré !");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etPassword.setError("Le mot de passe doit contenir au moins 6 caractères");
            etPassword.requestFocus();
            return;
        }

        boolean isProvider = rbProvider.isChecked();
        String role = isProvider ? "PROVIDER" : "CUSTOMER";
        String status = isProvider ? "PENDING" : "ACTIVE";

        long userId = userRepository.registerUser(name, email, password, phone, role, status);

        if (userId > 0) {
            if (isProvider) {
                int catIndex = spinnerCategory.getSelectedItemPosition();
                int catId = (categoryList != null && catIndex < categoryList.size()) ? categoryList.get(catIndex).getId() : 1;
                String city = etCity.getText().toString().trim();
                String bio = etBio.getText().toString().trim();
                double rate = 150.0;
                try {
                    rate = Double.parseDouble(etHourlyRate.getText().toString().trim());
                } catch (Exception ignored) {}

                providerRepository.registerProviderDetails((int) userId, catId, bio, city.isEmpty() ? "Marrakech" : city, "", rate);

                Toast.makeText(this, "Inscription réussie ! Votre compte est en attente de validation par l'Admin.", Toast.LENGTH_LONG).show();
                finish();
            } else {
                sessionManager.createSession((int) userId, name, email, role);
                Toast.makeText(this, "Compte créé avec succès !", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(RegisterActivity.this, CustomerHomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        } else {
            Toast.makeText(this, "Échec de l'inscription.", Toast.LENGTH_SHORT).show();
        }
    }
}
