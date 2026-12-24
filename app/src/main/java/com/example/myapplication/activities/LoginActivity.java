package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.models.User;
import com.example.myapplication.repositories.UserRepository;
import com.example.myapplication.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegisterLink;

    private UserRepository userRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userRepository = new UserRepository(this);
        sessionManager = new SessionManager(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);

        btnLogin.setOnClickListener(v -> handleLogin());
        tvRegisterLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void handleLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Veuillez saisir votre email");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Veuillez saisir votre mot de passe");
            etPassword.requestFocus();
            return;
        }

        User user = userRepository.loginUser(email, password);

        if (user != null) {
            if ("SUSPENDED".equalsIgnoreCase(user.getStatus())) {
                Toast.makeText(this, "Votre compte a été suspendu par l'Administrateur.", Toast.LENGTH_LONG).show();
                return;
            }

            if ("PROVIDER".equalsIgnoreCase(user.getRole()) && "PENDING".equalsIgnoreCase(user.getStatus())) {
                Toast.makeText(this, "Votre compte professionnel est en attente de validation par l'Admin.", Toast.LENGTH_LONG).show();
                return;
            }

            sessionManager.createSession(user.getId(), user.getName(), user.getEmail(), user.getRole());

            Toast.makeText(this, "Bienvenue, " + user.getName() + " !", Toast.LENGTH_SHORT).show();

            Intent intent;
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
            } else if ("PROVIDER".equalsIgnoreCase(user.getRole())) {
                intent = new Intent(LoginActivity.this, ProviderDashboardActivity.class);
            } else {
                intent = new Intent(LoginActivity.this, CustomerHomeActivity.class);
            }
            startActivity(intent);
            finish();

        } else {
            Toast.makeText(this, "Email ou mot de passe incorrect.", Toast.LENGTH_LONG).show();
        }
    }
}
