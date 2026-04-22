package com.example.kinokassa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboardActivity extends AppCompatActivity {

    Button buttonManageMovies, buttonManageSessions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        Toolbar toolbar = findViewById(R.id.adminToolbar);
        setSupportActionBar(toolbar);

        buttonManageMovies = findViewById(R.id.buttonManageMovies);
        buttonManageSessions = findViewById(R.id.buttonManageSessions);

        buttonManageMovies.setOnClickListener(v -> {
            startActivity(new Intent(this, ManageMoviesActivity.class));
        });

        buttonManageSessions.setOnClickListener(v -> {
            startActivity(new Intent(this, ManageSessionsActivity.class));
        });

        Button buttonLogout = findViewById(R.id.buttonLogout);
        buttonLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
