package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.adapters.ProviderAdapter;
import com.example.myapplication.models.Category;
import com.example.myapplication.models.Provider;
import com.example.myapplication.repositories.CategoryRepository;
import com.example.myapplication.repositories.ProviderRepository;

import java.util.ArrayList;
import java.util.List;

public class ServiceListActivity extends AppCompatActivity {

    private ImageView btnBack;
    private EditText etSearchQuery;
    private Spinner spinnerCityFilter, spinnerCategoryFilter;
    private androidx.recyclerview.widget.RecyclerView rvProviders;
    private LinearLayout layoutEmptyState;

    private ProviderRepository providerRepository;
    private CategoryRepository categoryRepository;

    private List<Category> categoryList;
    private int selectedCategoryId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_list);

        providerRepository = new ProviderRepository(this);
        categoryRepository = new CategoryRepository(this);

        btnBack = findViewById(R.id.btnBack);
        etSearchQuery = findViewById(R.id.etSearchQuery);
        spinnerCityFilter = findViewById(R.id.spinnerCityFilter);
        spinnerCategoryFilter = findViewById(R.id.spinnerCategoryFilter);
        rvProviders = findViewById(R.id.rvServicesOrProviders);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);

        btnBack.setOnClickListener(v -> finish());
        rvProviders.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));

        selectedCategoryId = getIntent().getIntExtra("CATEGORY_ID", -1);

        setupSpinners();
        setupSearchListener();
        performFilter();
    }

    private void setupSpinners() {
        // Moroccan Cities Spinner
        String[] moroccanCities = {
                "Toutes les villes",
                "Marrakech",
                "Casablanca",
                "Rabat",
                "Salé",
                "Fès",
                "Meknès",
                "Tanger",
                "Tétouan",
                "Agadir",
                "Safi",
                "Essaouira",
                "Oujda",
                "Kenitra",
                "El Jadida",
                "Beni Mellal",
                "Nador"
        };
        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, moroccanCities);
        cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCityFilter.setAdapter(cityAdapter);

        // Category Spinner
        categoryList = categoryRepository.getAllCategories();
        List<String> categoryNames = new ArrayList<>();
        categoryNames.add("Toutes les catégories");
        int initialPos = 0;
        for (int i = 0; i < categoryList.size(); i++) {
            Category c = categoryList.get(i);
            categoryNames.add(c.getName());
            if (c.getId() == selectedCategoryId) {
                initialPos = i + 1;
            }
        }
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoryFilter.setAdapter(catAdapter);
        spinnerCategoryFilter.setSelection(initialPos);

        AdapterView.OnItemSelectedListener filterChangeListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                performFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spinnerCityFilter.setOnItemSelectedListener(filterChangeListener);
        spinnerCategoryFilter.setOnItemSelectedListener(filterChangeListener);
    }

    private void setupSearchListener() {
        etSearchQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void performFilter() {
        String query = etSearchQuery.getText().toString().trim();

        String city = spinnerCityFilter.getSelectedItem() != null ? spinnerCityFilter.getSelectedItem().toString() : "Toutes les villes";

        int catPos = spinnerCategoryFilter.getSelectedItemPosition();
        int catId = (catPos > 0 && categoryList != null && (catPos - 1) < categoryList.size()) ? categoryList.get(catPos - 1).getId() : -1;

        List<Provider> filtered = providerRepository.searchProviders(query, city, catId, -1);

        if (filtered == null || filtered.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            rvProviders.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            rvProviders.setVisibility(View.VISIBLE);
            ProviderAdapter adapter = new ProviderAdapter(this, filtered, provider -> {
                Intent intent = new Intent(ServiceListActivity.this, ProviderDetailsActivity.class);
                intent.putExtra("PROVIDER_ID", provider.getId());
                startActivity(intent);
            });
            rvProviders.setAdapter(adapter);
        }
    }
}
