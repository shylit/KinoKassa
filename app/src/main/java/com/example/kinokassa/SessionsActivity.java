package com.example.kinokassa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;

import com.bumptech.glide.Glide;
import com.example.kinokassa.adapters.SessionAdapter;
import com.example.kinokassa.models.Session;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

import androidx.appcompat.widget.Toolbar;

public class SessionsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    SessionAdapter adapter;
    List<Session> sessionList;
    DatabaseReference sessionRef;
    String movieId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sessions);

        movieId = getIntent().getStringExtra("movieId");
        String movieTitle = getIntent().getStringExtra("movieTitle");
        String movieGenre = getIntent().getStringExtra("movieGenre");
        String posterUrl = getIntent().getStringExtra("posterUrl");
        String movieRating = getIntent().getStringExtra("movieRating");


        Toolbar toolbar = findViewById(R.id.sessionToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // стрелка назад
        }

        TextView textTitle = findViewById(R.id.textTitle);
        TextView textGenre = findViewById(R.id.textGenre);
        ImageView imagePoster = findViewById(R.id.imagePoster);
        TextView textRating = findViewById(R.id.textRating);

        textTitle.setText(movieTitle);
        textGenre.setText(getString(R.string.genre_label, movieGenre));
        textRating.setText(getString(R.string.rating_label, movieRating));

        Glide.with(this)
                .load(posterUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .into(imagePoster);



        recyclerView = findViewById(R.id.recyclerViewSessions);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        sessionList = new ArrayList<>();
        adapter = new SessionAdapter(this, sessionList, movieId, movieTitle, movieGenre, posterUrl);
        recyclerView.setAdapter(adapter);

        sessionRef = FirebaseDatabase.getInstance().getReference("sessions").child(movieId);

        loadSessions();
    }

    private void loadSessions() {
        sessionRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                sessionList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Session session = data.getValue(Session.class);
                    sessionList.add(session);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SessionsActivity.this, "Ошибка: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // закрывает текущую активность
        return true;
    }
}
