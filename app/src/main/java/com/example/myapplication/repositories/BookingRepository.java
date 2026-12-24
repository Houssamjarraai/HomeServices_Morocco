package com.example.myapplication.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.Booking;
import com.example.myapplication.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class BookingRepository {
    private final DatabaseHelper dbHelper;

    public BookingRepository(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    public long createBooking(int customerId, int providerId, int serviceId, String date, String time, String address, String problemDesc, double totalPrice) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("customer_id", customerId);
        values.put("provider_id", providerId);
        values.put("service_id", serviceId);
        values.put("booking_date", date);
        values.put("booking_time", time);
        values.put("address", address);
        values.put("problem_description", problemDesc);
        values.put("status", "PENDING");
        values.put("total_price", totalPrice);
        values.put("created_at", DateUtils.getCurrentDateTime());

        return db.insert("bookings", null, values);
    }

    public Booking getBookingById(int bookingId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = getBookingBaseQuery() + " WHERE b.id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(bookingId)});
        Booking booking = null;
        if (cursor.moveToFirst()) {
            booking = extractBookingFromCursor(cursor);
        }
        cursor.close();
        return booking;
    }

    public List<Booking> getBookingsForCustomer(int customerId, String statusFilter) {
        List<Booking> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        StringBuilder query = new StringBuilder(getBookingBaseQuery() + " WHERE b.customer_id = ? ");

        List<String> args = new ArrayList<>();
        args.add(String.valueOf(customerId));

        if (statusFilter != null && !statusFilter.equalsIgnoreCase("ALL")) {
            query.append("AND b.status = ? ");
            args.add(statusFilter);
        }

        query.append("ORDER BY b.id DESC");

        Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));
        if (cursor.moveToFirst()) {
            do {
                list.add(extractBookingFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Booking> getBookingsForProvider(int providerId, String statusFilter) {
        List<Booking> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        StringBuilder query = new StringBuilder(getBookingBaseQuery() + " WHERE b.provider_id = ? ");

        List<String> args = new ArrayList<>();
        args.add(String.valueOf(providerId));

        if (statusFilter != null && !statusFilter.equalsIgnoreCase("ALL")) {
            query.append("AND b.status = ? ");
            args.add(statusFilter);
        }

        query.append("ORDER BY b.id DESC");

        Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));
        if (cursor.moveToFirst()) {
            do {
                list.add(extractBookingFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = getBookingBaseQuery() + " ORDER BY b.id DESC";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(extractBookingFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean updateBookingStatus(int bookingId, String newStatus) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", newStatus);
        int rows = db.update("bookings", values, "id = ?", new String[]{String.valueOf(bookingId)});
        return rows > 0;
    }

    public double getTotalEarningsForProvider(int providerId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT SUM(total_price) FROM bookings WHERE provider_id = ? AND status = 'COMPLETED'";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(providerId)});
        double earnings = 0;
        if (cursor.moveToFirst()) {
            earnings = cursor.getDouble(0);
        }
        cursor.close();
        return earnings;
    }

    public int getBookingCountForProvider(int providerId, String status) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM bookings WHERE provider_id = ?" + (status != null ? " AND status = ?" : "");
        String[] args = status != null ? new String[]{String.valueOf(providerId), status} : new String[]{String.valueOf(providerId)};
        Cursor cursor = db.rawQuery(query, args);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public int getTotalBookingsCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM bookings", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    private String getBookingBaseQuery() {
        return "SELECT b.*, " +
                "cUser.name as customer_name, cUser.phone as customer_phone, " +
                "pUser.name as provider_name, pUser.phone as provider_phone, " +
                "s.name as service_name " +
                "FROM bookings b " +
                "JOIN users cUser ON b.customer_id = cUser.id " +
                "JOIN providers p ON b.provider_id = p.id " +
                "JOIN users pUser ON p.user_id = pUser.id " +
                "LEFT JOIN services s ON b.service_id = s.id";
    }

    private Booking extractBookingFromCursor(Cursor cursor) {
        Booking b = new Booking();
        b.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        b.setCustomerId(cursor.getInt(cursor.getColumnIndexOrThrow("customer_id")));
        b.setCustomerName(cursor.getString(cursor.getColumnIndexOrThrow("customer_name")));
        b.setCustomerPhone(cursor.getString(cursor.getColumnIndexOrThrow("customer_phone")));
        b.setProviderId(cursor.getInt(cursor.getColumnIndexOrThrow("provider_id")));
        b.setProviderName(cursor.getString(cursor.getColumnIndexOrThrow("provider_name")));
        b.setProviderPhone(cursor.getString(cursor.getColumnIndexOrThrow("provider_phone")));
        b.setServiceId(cursor.getInt(cursor.getColumnIndexOrThrow("service_id")));
        b.setServiceName(cursor.getString(cursor.getColumnIndexOrThrow("service_name")));
        b.setBookingDate(cursor.getString(cursor.getColumnIndexOrThrow("booking_date")));
        b.setBookingTime(cursor.getString(cursor.getColumnIndexOrThrow("booking_time")));
        b.setAddress(cursor.getString(cursor.getColumnIndexOrThrow("address")));
        b.setProblemDescription(cursor.getString(cursor.getColumnIndexOrThrow("problem_description")));
        b.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
        b.setTotalPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("total_price")));
        b.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        return b;
    }
}
