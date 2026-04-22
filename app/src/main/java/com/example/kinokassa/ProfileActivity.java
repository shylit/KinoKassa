package com.example.kinokassa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import androidx.appcompat.widget.Toolbar;

import androidx.appcompat.widget.Toolbar;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kinokassa.adapters.TicketHistoryAdapter;
import com.example.kinokassa.models.TicketHistoryItem;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    TextView textEmail;
    Button buttonLogout;

    FirebaseAuth mAuth;

    RecyclerView recyclerHistory;
    List<TicketHistoryItem> historyList = new ArrayList<>();
    TicketHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Toolbar toolbar = findViewById(R.id.profileToolbar);
        setSupportActionBar(toolbar);

        recyclerHistory = findViewById(R.id.recyclerHistory);
        recyclerHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TicketHistoryAdapter(this, historyList);
        recyclerHistory.setAdapter(adapter);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // ← стрелка "назад"
        }

        mAuth = FirebaseAuth.getInstance();

        textEmail = findViewById(R.id.textEmail);
        buttonLogout = findViewById(R.id.buttonLogout);

        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {

            String email = user.getEmail();
            String message = getString(R.string.logged_in_as, email);
            textEmail.setText(message);



            String userId = user.getUid();

            DatabaseReference bookingsRef = FirebaseDatabase.getInstance().getReference("bookings");

            bookingsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    for (DataSnapshot movieSnapshot : snapshot.getChildren()) {
                        String movieId = movieSnapshot.getKey();

                        for (DataSnapshot sessionSnapshot : movieSnapshot.getChildren()) {
                            String sessionKey = sessionSnapshot.getKey();

                            if (sessionSnapshot.hasChild(userId)) {
                                List<String> seats = new ArrayList<>();
                                for (DataSnapshot seatSnap : sessionSnapshot.child(userId).getChildren()) {
                                    seats.add(seatSnap.getValue(String.class));
                                }

                                // Парсим ключ сессии: 2025-05-24_18:00_Зал 1
                                String[] parts = sessionKey.split("_");
                                if (parts.length >= 3) {
                                    String date = parts[0];
                                    String time = parts[1];
                                    String hall = sessionKey.substring(date.length() + time.length() + 2); // после "_дата_время_"

                                    DatabaseReference movieRef = FirebaseDatabase.getInstance()
                                            .getReference("movies")
                                            .child(movieId)
                                            .child("title");

                                    movieRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                        @Override
                                        public void onDataChange(DataSnapshot snapshot) {
                                            String title = snapshot.getValue(String.class);

                                            TicketHistoryItem item = new TicketHistoryItem(movieId, title, date, time, hall, seats);
                                            historyList.add(item);
                                            adapter.notifyItemInserted(historyList.size() - 1); // обновить список
                                        }

                                        @Override
                                        public void onCancelled(DatabaseError error) {
                                            Toast.makeText(ProfileActivity.this, "Ошибка загрузки названия фильма", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                }
                            }
                        }
                    }

                    adapter.notifyDataSetChanged();
                }

                @Override
                public void onCancelled(DatabaseError error) {
                    Toast.makeText(ProfileActivity.this, "Ошибка загрузки истории", Toast.LENGTH_SHORT).show();
                }
            });
        }

        buttonLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish(); // просто закрывает текущую активность
        return true;
    }
}
