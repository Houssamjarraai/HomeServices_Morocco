package com.example.myapplication.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "HomeServices.db";
    private static final int DATABASE_VERSION = 2;

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "email TEXT UNIQUE NOT NULL, " +
                "password_hash TEXT NOT NULL, " +
                "phone TEXT, " +
                "role TEXT NOT NULL, " +
                "status TEXT DEFAULT 'ACTIVE', " +
                "created_at TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "description TEXT, " +
                "icon_name TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS services (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "category_id INTEGER, " +
                "name TEXT NOT NULL, " +
                "description TEXT, " +
                "estimated_price REAL, " +
                "FOREIGN KEY(category_id) REFERENCES categories(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE IF NOT EXISTS providers (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER UNIQUE, " +
                "category_id INTEGER, " +
                "bio TEXT, " +
                "city TEXT, " +
                "address TEXT, " +
                "hourly_rate REAL, " +
                "rating REAL DEFAULT 5.0, " +
                "total_reviews INTEGER DEFAULT 0, " +
                "total_jobs INTEGER DEFAULT 0, " +
                "experience_years INTEGER DEFAULT 1, " +
                "is_available INTEGER DEFAULT 1, " +
                "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(category_id) REFERENCES categories(id) ON DELETE SET NULL)");

        db.execSQL("CREATE TABLE IF NOT EXISTS bookings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "customer_id INTEGER, " +
                "provider_id INTEGER, " +
                "service_id INTEGER, " +
                "booking_date TEXT, " +
                "booking_time TEXT, " +
                "address TEXT, " +
                "problem_description TEXT, " +
                "status TEXT DEFAULT 'PENDING', " +
                "total_price REAL, " +
                "created_at TEXT, " +
                "FOREIGN KEY(customer_id) REFERENCES users(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(provider_id) REFERENCES providers(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(service_id) REFERENCES services(id) ON DELETE SET NULL)");

        db.execSQL("CREATE TABLE IF NOT EXISTS reviews (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "booking_id INTEGER, " +
                "customer_id INTEGER, " +
                "provider_id INTEGER, " +
                "rating REAL, " +
                "comment TEXT, " +
                "review_date TEXT, " +
                "FOREIGN KEY(booking_id) REFERENCES bookings(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(customer_id) REFERENCES users(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(provider_id) REFERENCES providers(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE IF NOT EXISTS favorites (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "customer_id INTEGER, " +
                "provider_id INTEGER, " +
                "UNIQUE(customer_id, provider_id), " +
                "FOREIGN KEY(customer_id) REFERENCES users(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(provider_id) REFERENCES providers(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE IF NOT EXISTS addresses (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "customer_id INTEGER, " +
                "label TEXT, " +
                "full_address TEXT, " +
                "is_default INTEGER DEFAULT 0, " +
                "FOREIGN KEY(customer_id) REFERENCES users(id) ON DELETE CASCADE)");

        createIndexes(db);
        DatabaseSeeder.seedIfNecessary(db);
    }

    private void createIndexes(SQLiteDatabase db) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_providers_city_cat ON providers(city, category_id)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_bookings_customer ON bookings(customer_id, status)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_bookings_provider ON bookings(provider_id, status)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_users_role_status ON users(role, status)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS addresses");
        db.execSQL("DROP TABLE IF EXISTS favorites");
        db.execSQL("DROP TABLE IF EXISTS reviews");
        db.execSQL("DROP TABLE IF EXISTS bookings");
        db.execSQL("DROP TABLE IF EXISTS providers");
        db.execSQL("DROP TABLE IF EXISTS services");
        db.execSQL("DROP TABLE IF EXISTS categories");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }
}
