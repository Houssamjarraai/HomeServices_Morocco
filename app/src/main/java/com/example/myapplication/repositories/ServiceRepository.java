package com.example.myapplication.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.Service;

import java.util.ArrayList;
import java.util.List;

public class ServiceRepository {
    private final DatabaseHelper dbHelper;

    public ServiceRepository(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    public List<Service> getServicesByCategory(int categoryId) {
        List<Service> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT s.*, c.name as category_name " +
                "FROM services s " +
                "LEFT JOIN categories c ON s.category_id = c.id " +
                "WHERE s.category_id = ? ORDER BY s.name ASC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(categoryId)});
        if (cursor.moveToFirst()) {
            do {
                list.add(extractServiceFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Service> getAllServices() {
        List<Service> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT s.*, c.name as category_name " +
                "FROM services s " +
                "LEFT JOIN categories c ON s.category_id = c.id ORDER BY s.name ASC";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(extractServiceFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Service getServiceById(int serviceId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT s.*, c.name as category_name " +
                "FROM services s " +
                "LEFT JOIN categories c ON s.category_id = c.id WHERE s.id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(serviceId)});
        Service service = null;
        if (cursor.moveToFirst()) {
            service = extractServiceFromCursor(cursor);
        }
        cursor.close();
        return service;
    }

    public long addService(int categoryId, String name, String description, double price) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("category_id", categoryId);
        values.put("name", name);
        values.put("description", description);
        values.put("estimated_price", price);
        return db.insert("services", null, values);
    }

    private Service extractServiceFromCursor(Cursor cursor) {
        Service s = new Service();
        s.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        s.setCategoryId(cursor.getInt(cursor.getColumnIndexOrThrow("category_id")));
        s.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
        s.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
        s.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
        s.setEstimatedPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("estimated_price")));
        return s;
    }
}
