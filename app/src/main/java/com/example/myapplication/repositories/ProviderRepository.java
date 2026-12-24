package com.example.myapplication.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.Provider;

import java.util.ArrayList;
import java.util.List;

public class ProviderRepository {
    private final DatabaseHelper dbHelper;

    public ProviderRepository(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    public long registerProviderDetails(int userId, int categoryId, String bio, String city, String address, double hourlyRate) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("category_id", categoryId);
        values.put("bio", bio);
        values.put("city", city);
        values.put("address", address);
        values.put("hourly_rate", hourlyRate);
        values.put("rating", 5.0);
        values.put("total_reviews", 0);
        values.put("total_jobs", 0);
        values.put("experience_years", 2);
        values.put("is_available", 1);

        return db.insert("providers", null, values);
    }

    public Provider getProviderById(int providerId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT p.*, u.name, u.email, u.phone, c.name as category_name " +
                "FROM providers p " +
                "JOIN users u ON p.user_id = u.id " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "WHERE p.id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(providerId)});
        Provider provider = null;
        if (cursor.moveToFirst()) {
            provider = extractProviderFromCursor(cursor);
        }
        cursor.close();
        return provider;
    }

    public Provider getProviderByUserId(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT p.*, u.name, u.email, u.phone, c.name as category_name " +
                "FROM providers p " +
                "JOIN users u ON p.user_id = u.id " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "WHERE p.user_id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        Provider provider = null;
        if (cursor.moveToFirst()) {
            provider = extractProviderFromCursor(cursor);
        }
        cursor.close();
        return provider;
    }

    public List<Provider> getAllProviders() {
        return searchProviders(null, null, -1, -1);
    }

    public List<Provider> getPopularProviders(int limit) {
        List<Provider> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT p.*, u.name, u.email, u.phone, c.name as category_name " +
                "FROM providers p " +
                "JOIN users u ON p.user_id = u.id " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "WHERE u.status = 'ACTIVE' " +
                "ORDER BY p.rating DESC, p.total_reviews DESC LIMIT " + limit;
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(extractProviderFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Provider> searchProviders(String keyword, String city, int categoryId, double maxPrice) {
        List<Provider> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        StringBuilder query = new StringBuilder(
                "SELECT p.*, u.name, u.email, u.phone, c.name as category_name " +
                        "FROM providers p " +
                        "JOIN users u ON p.user_id = u.id " +
                        "LEFT JOIN categories c ON p.category_id = c.id " +
                        "WHERE u.status = 'ACTIVE' "
        );

        List<String> args = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            String cleanKey = keyword.trim();
            // Handle accent variants in search (e.g. Gueliz <-> Guéliz)
            String altKey = cleanKey.replace("e", "é").replace("E", "É");
            query.append("AND (u.name LIKE ? OR c.name LIKE ? OR p.bio LIKE ? OR p.address LIKE ? OR p.address LIKE ? OR p.city LIKE ?) ");
            String wild = "%" + cleanKey + "%";
            String wildAlt = "%" + altKey + "%";
            args.add(wild);
            args.add(wild);
            args.add(wild);
            args.add(wild);
            args.add(wildAlt);
            args.add(wild);
        }

        if (city != null && !city.trim().isEmpty() && !city.equalsIgnoreCase("All Cities") && !city.equalsIgnoreCase("Toutes les villes")) {
            query.append("AND (p.city LIKE ? OR p.address LIKE ?) ");
            args.add("%" + city.trim() + "%");
            args.add("%" + city.trim() + "%");
        }

        if (categoryId > 0) {
            query.append("AND p.category_id = ? ");
            args.add(String.valueOf(categoryId));
        }

        if (maxPrice > 0) {
            query.append("AND p.hourly_rate <= ? ");
            args.add(String.valueOf(maxPrice));
        }

        query.append("ORDER BY p.rating DESC, p.total_reviews DESC");

        Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));
        if (cursor.moveToFirst()) {
            do {
                list.add(extractProviderFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean updateProviderProfile(int providerId, int categoryId, String bio, String city, String address, double hourlyRate, boolean isAvailable) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("category_id", categoryId);
        values.put("bio", bio);
        values.put("city", city);
        values.put("address", address);
        values.put("hourly_rate", hourlyRate);
        values.put("is_available", isAvailable ? 1 : 0);

        int rows = db.update("providers", values, "id = ?", new String[]{String.valueOf(providerId)});
        return rows > 0;
    }

    public void updateRatingAndJobsCount(int providerId, double newReviewRating) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Provider p = getProviderById(providerId);
        if (p != null) {
            int newTotalReviews = p.getTotalReviews() + 1;
            double currentSum = p.getRating() * p.getTotalReviews();
            double updatedRating = (currentSum + newReviewRating) / newTotalReviews;

            ContentValues values = new ContentValues();
            values.put("rating", Math.round(updatedRating * 10.0) / 10.0);
            values.put("total_reviews", newTotalReviews);

            db.update("providers", values, "id = ?", new String[]{String.valueOf(providerId)});
        }
    }

    public void incrementJobsCompleted(int providerId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("UPDATE providers SET total_jobs = total_jobs + 1 WHERE id = ?", new Object[]{providerId});
    }

    private Provider extractProviderFromCursor(Cursor cursor) {
        Provider p = new Provider();
        p.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        p.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("user_id")));
        p.setCategoryId(cursor.getInt(cursor.getColumnIndexOrThrow("category_id")));
        p.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
        p.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
        p.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
        p.setPhone(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
        p.setBio(cursor.getString(cursor.getColumnIndexOrThrow("bio")));
        p.setCity(cursor.getString(cursor.getColumnIndexOrThrow("city")));
        p.setAddress(cursor.getString(cursor.getColumnIndexOrThrow("address")));
        p.setHourlyRate(cursor.getDouble(cursor.getColumnIndexOrThrow("hourly_rate")));
        p.setRating(cursor.getDouble(cursor.getColumnIndexOrThrow("rating")));
        p.setTotalReviews(cursor.getInt(cursor.getColumnIndexOrThrow("total_reviews")));
        p.setTotalJobs(cursor.getInt(cursor.getColumnIndexOrThrow("total_jobs")));
        p.setExperienceYears(cursor.getInt(cursor.getColumnIndexOrThrow("experience_years")));
        p.setAvailable(cursor.getInt(cursor.getColumnIndexOrThrow("is_available")) == 1);
        return p;
    }
}
