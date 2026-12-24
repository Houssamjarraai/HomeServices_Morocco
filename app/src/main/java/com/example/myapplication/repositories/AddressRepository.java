package com.example.myapplication.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.Address;

import java.util.ArrayList;
import java.util.List;

public class AddressRepository {
    private final DatabaseHelper dbHelper;

    public AddressRepository(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    public List<Address> getAddressesForCustomer(int customerId) {
        List<Address> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM addresses WHERE customer_id = ? ORDER BY is_default DESC, id DESC", new String[]{String.valueOf(customerId)});
        if (cursor.moveToFirst()) {
            do {
                Address a = new Address();
                a.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                a.setCustomerId(cursor.getInt(cursor.getColumnIndexOrThrow("customer_id")));
                a.setLabel(cursor.getString(cursor.getColumnIndexOrThrow("label")));
                a.setFullAddress(cursor.getString(cursor.getColumnIndexOrThrow("full_address")));
                a.setDefault(cursor.getInt(cursor.getColumnIndexOrThrow("is_default")) == 1);
                list.add(a);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public long addAddress(int customerId, String label, String fullAddress, boolean isDefault) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        if (isDefault) {
            db.execSQL("UPDATE addresses SET is_default = 0 WHERE customer_id = ?", new Object[]{customerId});
        }
        ContentValues values = new ContentValues();
        values.put("customer_id", customerId);
        values.put("label", label);
        values.put("full_address", fullAddress);
        values.put("is_default", isDefault ? 1 : 0);
        return db.insert("addresses", null, values);
    }

    public boolean deleteAddress(int addressId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("addresses", "id = ?", new String[]{String.valueOf(addressId)});
        return rows > 0;
    }
}
