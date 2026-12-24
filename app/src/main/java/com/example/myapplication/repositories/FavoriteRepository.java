package com.example.myapplication.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.models.Provider;

import java.util.ArrayList;
import java.util.List;

public class FavoriteRepository {
    private final DatabaseHelper dbHelper;
    private final Context context;

    public FavoriteRepository(Context context) {
        this.context = context;
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public boolean isFavorite(int customerId, int providerId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM favorites WHERE customer_id = ? AND provider_id = ?",
                new String[]{String.valueOf(customerId), String.valueOf(providerId)});
        boolean isFav = cursor.getCount() > 0;
        cursor.close();
        return isFav;
    }

    public boolean toggleFavorite(int customerId, int providerId) {
        if (isFavorite(customerId, providerId)) {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.delete("favorites", "customer_id = ? AND provider_id = ?",
                    new String[]{String.valueOf(customerId), String.valueOf(providerId)});
            return false;
        } else {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("customer_id", customerId);
            values.put("provider_id", providerId);
            db.insert("favorites", null, values);
            return true;
        }
    }

    public List<Provider> getFavoriteProvidersForCustomer(int customerId) {
        List<Provider> list = new ArrayList<>();
        ProviderRepository providerRepo = new ProviderRepository(context);

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT provider_id FROM favorites WHERE customer_id = ?", new String[]{String.valueOf(customerId)});
        if (cursor.moveToFirst()) {
            do {
                int pId = cursor.getInt(0);
                Provider p = providerRepo.getProviderById(pId);
                if (p != null) list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}
