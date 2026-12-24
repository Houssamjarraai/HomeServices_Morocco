package com.example.myapplication.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.Review;
import com.example.myapplication.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class ReviewRepository {
    private final DatabaseHelper dbHelper;
    private final Context context;

    public ReviewRepository(Context context) {
        this.context = context;
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public long addReview(int bookingId, int customerId, int providerId, float rating, String comment) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("booking_id", bookingId);
        values.put("customer_id", customerId);
        values.put("provider_id", providerId);
        values.put("rating", rating);
        values.put("comment", comment);
        values.put("review_date", DateUtils.getCurrentDate());

        long result = db.insert("reviews", null, values);

        if (result > 0) {
            ProviderRepository providerRepo = new ProviderRepository(context);
            providerRepo.updateRatingAndJobsCount(providerId, rating);
        }

        return result;
    }

    public List<Review> getReviewsForProvider(int providerId) {
        List<Review> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT r.*, u.name as customer_name " +
                "FROM reviews r " +
                "JOIN users u ON r.customer_id = u.id " +
                "WHERE r.provider_id = ? ORDER BY r.id DESC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(providerId)});
        if (cursor.moveToFirst()) {
            do {
                Review r = new Review();
                r.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                r.setBookingId(cursor.getInt(cursor.getColumnIndexOrThrow("booking_id")));
                r.setCustomerId(cursor.getInt(cursor.getColumnIndexOrThrow("customer_id")));
                r.setCustomerName(cursor.getString(cursor.getColumnIndexOrThrow("customer_name")));
                r.setProviderId(cursor.getInt(cursor.getColumnIndexOrThrow("provider_id")));
                r.setRating(cursor.getFloat(cursor.getColumnIndexOrThrow("rating")));
                r.setComment(cursor.getString(cursor.getColumnIndexOrThrow("comment")));
                r.setReviewDate(cursor.getString(cursor.getColumnIndexOrThrow("review_date")));
                list.add(r);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean hasReviewedBooking(int bookingId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM reviews WHERE booking_id = ?", new String[]{String.valueOf(bookingId)});
        boolean reviewed = cursor.getCount() > 0;
        cursor.close();
        return reviewed;
    }
}
