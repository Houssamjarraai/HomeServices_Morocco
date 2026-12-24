package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.adapters.CategoryAdapter;
import com.example.myapplication.models.Category;
import com.example.myapplication.repositories.CategoryRepository;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class CategoriesActivity extends AppCompatActivity {

    private ImageView btnBack;
    private androidx.recyclerview.widget.RecyclerView rvCategories;
    private BottomNavigationView bottomNavigation;
    private CategoryRepository categoryRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);

        categoryRepository = new CategoryRepository(this);

        btnBack = findViewById(R.id.btnBack);
        rvCategories = findViewById(R.id.rvCategoriesGrid);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        btnBack.setOnClickListener(v -> finish());

        rvCategories.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(this, 2));

        List<Category> categories = categoryRepository.getAllCategories();
        CategoryAdapter adapter = new CategoryAdapter(this, categories, true, category -> {
            Intent intent = new Intent(CategoriesActivity.this, ServiceListActivity.class);
            intent.putExtra("CATEGORY_ID", category.getId());
            startActivity(intent);
        });
        rvCategories.setAdapter(adapter);

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_categories);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(CategoriesActivity.this, CustomerHomeActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_bookings) {
                startActivity(new Intent(CategoriesActivity.this, MyBookingsActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(CategoriesActivity.this, CustomerProfileActivity.class));
                finish();
                return true;
            }
            return true;
        });
    }
}
