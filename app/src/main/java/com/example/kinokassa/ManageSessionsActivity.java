package com.example.kinokassa;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;

import com.example.kinokassa.adapters.ManageSessionsAdapter;
import com.example.kinokassa.models.Movie;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class ManageSessionsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    List<Movie> movieList = new ArrayList<>();
    ManageSessionsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_sessions);

        Toolbar toolbar = findViewById(R.id.manageSessionsToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }


        recyclerView = findViewById(R.id.recyclerManageSessions);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ManageSessionsAdapter(this, movieList);
        recyclerView.setAdapter(adapter);

        FirebaseDatabase.getInstance().getReference("movies")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        movieList.clear();
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            Movie movie = new Movie();
                            movie.uid = snap.getKey();
                            movie.title = snap.child("title").getValue(String.class);
                            movie.genre = snap.child("genre").getValue(String.class);
                            movie.rating = snap.child("rating").getValue(Double.class);
                            movie.posterUrl = snap.child("posterUrl").getValue(String.class);

                            Log.d("DEBUG", "Poster URL = " + movie.posterUrl);
                            movieList.add(movie);
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(ManageSessionsActivity.this, "Ошибка загрузки", Toast.LENGTH_SHORT).show();
                    }
                });

        }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }



}
