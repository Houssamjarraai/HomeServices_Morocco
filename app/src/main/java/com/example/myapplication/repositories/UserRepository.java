package com.example.myapplication.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.User;
import com.example.myapplication.utils.DateUtils;
import com.example.myapplication.utils.PasswordUtils;

import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    private final DatabaseHelper dbHelper;

    public UserRepository(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    public long registerUser(String name, String email, String password, String phone, String role, String status) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email.trim().toLowerCase());
        values.put("password_hash", PasswordUtils.hashPassword(password));
        values.put("phone", phone);
        values.put("role", role);
        values.put("status", status != null ? status : "ACTIVE");
        values.put("created_at", DateUtils.getCurrentDateTime());

        return db.insert("users", null, values);
    }

    public User loginUser(String email, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String hashedPassword = PasswordUtils.hashPassword(password);

        Cursor cursor = db.rawQuery(
                "SELECT * FROM users WHERE email = ? AND password_hash = ?",
                new String[]{email.trim().toLowerCase(), hashedPassword}
        );

        User user = null;
        if (cursor.moveToFirst()) {
            user = extractUserFromCursor(cursor);
        }
        cursor.close();
        return user;
    }

    public boolean isEmailRegistered(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE email = ?", new String[]{email.trim().toLowerCase()});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE id = ?", new String[]{String.valueOf(userId)});
        User user = null;
        if (cursor.moveToFirst()) {
            user = extractUserFromCursor(cursor);
        }
        cursor.close();
        return user;
    }

    public boolean updateProfile(int userId, String name, String phone, String email) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("phone", phone);
        values.put("email", email.trim().toLowerCase());

        int rows = db.update("users", values, "id = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean updatePassword(int userId, String newPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("password_hash", PasswordUtils.hashPassword(newPassword));

        int rows = db.update("users", values, "id = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public List<User> getAllUsers() {
        List<User> userList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                userList.add(extractUserFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return userList;
    }

    public boolean updateUserStatus(int userId, String newStatus) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", newStatus);
        int rows = db.update("users", values, "id = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean deleteUser(int userId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("users", "id = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public int getUserCountByRole(String role) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM users WHERE role = ?", new String[]{role});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public int getPendingProvidersCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM users WHERE role = 'PROVIDER' AND status = 'PENDING'", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    private User extractUserFromCursor(Cursor cursor) {
        User user = new User();
        user.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        user.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
        user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
        user.setPasswordHash(cursor.getString(cursor.getColumnIndexOrThrow("password_hash")));
        user.setPhone(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
        user.setRole(cursor.getString(cursor.getColumnIndexOrThrow("role")));
        user.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
        user.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
        return user;
    }
}
