package com.example.myapplication.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryRepository {
    private final DatabaseHelper dbHelper;

    public CategoryRepository(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT c.*, COUNT(s.id) as service_count " +
                "FROM categories c " +
                "LEFT JOIN services s ON c.id = s.category_id " +
                "GROUP BY c.id ORDER BY c.name ASC";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                Category c = new Category();
                c.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                c.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
                c.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                c.setIconName(cursor.getString(cursor.getColumnIndexOrThrow("icon_name")));
                c.setServiceCount(cursor.getInt(cursor.getColumnIndexOrThrow("service_count")));
                list.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Category getCategoryById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM categories WHERE id = ?", new String[]{String.valueOf(id)});
        Category c = null;
        if (cursor.moveToFirst()) {
            c = new Category();
            c.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
            c.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            c.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
            c.setIconName(cursor.getString(cursor.getColumnIndexOrThrow("icon_name")));
        }
        cursor.close();
        return c;
    }

    public long addCategory(String name, String description, String iconName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("description", description);
        values.put("icon_name", iconName != null ? iconName : "ic_cat_maintenance");
        return db.insert("categories", null, values);
    }

    public boolean updateCategory(int id, String name, String description, String iconName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("description", description);
        if (iconName != null) {
            values.put("icon_name", iconName);
        }
        int rows = db.update("categories", values, "id = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean deleteCategory(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("categories", "id = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public int getCategoryCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM categories", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
}
