package com.example.myapplication.activities;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.adapters.UserAdapter;
import com.example.myapplication.models.User;
import com.example.myapplication.repositories.UserRepository;

import java.util.List;

public class ManageUsersActivity extends AppCompatActivity {

    private ImageView btnBack;
    private androidx.recyclerview.widget.RecyclerView rvUsers;

    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        userRepository = new UserRepository(this);

        btnBack = findViewById(R.id.btnBack);
        rvUsers = findViewById(R.id.rvUsers);

        btnBack.setOnClickListener(v -> finish());
        rvUsers.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));

        loadUsers();
    }

    private void loadUsers() {
        List<User> userList = userRepository.getAllUsers();
        UserAdapter adapter = new UserAdapter(this, userList, new UserAdapter.OnUserActionListener() {
            @Override
            public void onApprove(User user) {
                userRepository.updateUserStatus(user.getId(), "ACTIVE");
                Toast.makeText(ManageUsersActivity.this, user.getName() + " a été approuvé !", Toast.LENGTH_SHORT).show();
                loadUsers();
            }

            @Override
            public void onSuspend(User user) {
                String newStatus = "SUSPENDED";
                userRepository.updateUserStatus(user.getId(), newStatus);
                Toast.makeText(ManageUsersActivity.this, user.getName() + " suspendu.", Toast.LENGTH_SHORT).show();
                loadUsers();
            }

            @Override
            public void onDelete(User user) {
                new AlertDialog.Builder(ManageUsersActivity.this)
                        .setTitle("Supprimer l'utilisateur")
                        .setMessage("Voulez-vous supprimer le compte de : " + user.getName() + " ?")
                        .setPositiveButton("Supprimer", (dialog, which) -> {
                            userRepository.deleteUser(user.getId());
                            Toast.makeText(ManageUsersActivity.this, "Utilisateur supprimé", Toast.LENGTH_SHORT).show();
                            loadUsers();
                        })
                        .setNegativeButton("Annuler", null)
                        .show();
            }
        });
        rvUsers.setAdapter(adapter);
    }
}
