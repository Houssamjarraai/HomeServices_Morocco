package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager session = new SessionManager(SplashActivity.this);
            if (session.isLoggedIn()) {
                String role = session.getUserRole();
                if ("ADMIN".equalsIgnoreCase(role)) {
                    startActivity(new Intent(SplashActivity.this, AdminDashboardActivity.class));
                } else if ("PROVIDER".equalsIgnoreCase(role)) {
                    startActivity(new Intent(SplashActivity.this, ProviderDashboardActivity.class));
                } else {
                    startActivity(new Intent(SplashActivity.this, CustomerHomeActivity.class));
                }
            } else {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
            finish();
        }, 1500);
    }
}
