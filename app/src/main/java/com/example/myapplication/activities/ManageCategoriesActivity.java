package com.example.myapplication.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.adapters.CategoryAdapter;
import com.example.myapplication.models.Category;
import com.example.myapplication.repositories.CategoryRepository;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.List;

public class ManageCategoriesActivity extends AppCompatActivity {

    private ImageView btnBack;
    private androidx.recyclerview.widget.RecyclerView rvCategories;
    private ExtendedFloatingActionButton fabAddCategory;

    private CategoryRepository categoryRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_categories);

        categoryRepository = new CategoryRepository(this);

        btnBack = findViewById(R.id.btnBack);
        rvCategories = findViewById(R.id.rvCategories);
        fabAddCategory = findViewById(R.id.fabAddCategory);

        btnBack.setOnClickListener(v -> finish());
        rvCategories.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));

        fabAddCategory.setOnClickListener(v -> openCategoryDialog(null));

        loadCategories();
    }

    private void loadCategories() {
        List<Category> categoryList = categoryRepository.getAllCategories();
        CategoryAdapter adapter = new CategoryAdapter(this, categoryList, true, category -> {
            new AlertDialog.Builder(ManageCategoriesActivity.this)
                    .setTitle("Options Catégorie : " + category.getName())
                    .setItems(new String[]{"Modifier la catégorie", "Supprimer la catégorie"}, (dialog, which) -> {
                        if (which == 0) {
                            openCategoryDialog(category);
                        } else {
                            categoryRepository.deleteCategory(category.getId());
                            Toast.makeText(ManageCategoriesActivity.this, "Catégorie supprimée", Toast.LENGTH_SHORT).show();
                            loadCategories();
                        }
                    })
                    .show();
        });
        rvCategories.setAdapter(adapter);
    }

    private void openCategoryDialog(Category existing) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_category, null);
        EditText etName = view.findViewById(R.id.etCategoryName);
        EditText etDesc = view.findViewById(R.id.etCategoryDesc);

        if (existing != null) {
            etName.setText(existing.getName());
            etDesc.setText(existing.getDescription());
        }

        String title = existing == null ? "Ajouter une catégorie" : "Modifier la catégorie";

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(view)
                .setPositiveButton("Enregistrer", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String desc = etDesc.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(ManageCategoriesActivity.this, "Le nom de la catégorie est requis", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (existing == null) {
                        categoryRepository.addCategory(name, desc, "ic_cat_maintenance");
                        Toast.makeText(ManageCategoriesActivity.this, "Catégorie créée avec succès", Toast.LENGTH_SHORT).show();
                    } else {
                        categoryRepository.updateCategory(existing.getId(), name, desc, existing.getIconName());
                        Toast.makeText(ManageCategoriesActivity.this, "Catégorie mise à jour", Toast.LENGTH_SHORT).show();
                    }
                    loadCategories();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}
