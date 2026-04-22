package com.example.kinokassa;

import android.os.Bundle;
import android.view.*;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;

import com.example.kinokassa.adapters.ManageMoviesAdapter;
import com.example.kinokassa.models.Movie;
import com.google.firebase.database.*;

import java.util.*;

public class ManageMoviesActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    Button buttonAdd;
    List<Movie> movieList = new ArrayList<>();
    ManageMoviesAdapter adapter;
    DatabaseReference moviesRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_movies);

        Toolbar toolbar = findViewById(R.id.manageMoviesToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }


        recyclerView = findViewById(R.id.recyclerAdminMovies);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        buttonAdd = findViewById(R.id.buttonAddMovie);
        adapter = new ManageMoviesAdapter(this, movieList);
        recyclerView.setAdapter(adapter);

        moviesRef = FirebaseDatabase.getInstance().getReference("movies");

        loadMovies();

        buttonAdd.setOnClickListener(v -> showAddMovieDialog());
    }

    private void loadMovies() {
        moviesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                movieList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    Movie movie = snap.getValue(Movie.class);
                    movie.uid = snap.getKey(); // чтобы можно было удалять
                    movieList.add(movie);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ManageMoviesActivity.this, "Ошибка загрузки", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void showAddMovieDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_movie, null);

        EditText editTitle = dialogView.findViewById(R.id.editMovieTitle);
        EditText editGenre = dialogView.findViewById(R.id.editMovieGenre);
        EditText editRating = dialogView.findViewById(R.id.editMovieRating);
        EditText editPoster = dialogView.findViewById(R.id.editMoviePoster);

        new AlertDialog.Builder(this)
                .setTitle("Добавить фильм")
                .setView(dialogView)
                .setPositiveButton("Добавить", (dialog, which) -> {
                    String title = editTitle.getText().toString().trim();
                    String genre = editGenre.getText().toString().trim();
                    String ratingStr = editRating.getText().toString().trim();
                    String posterUrl = editPoster.getText().toString().trim();

                    if (title.isEmpty() || genre.isEmpty() || ratingStr.isEmpty()) {
                        Toast.makeText(this, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double rating;
                    try {
                        rating = Double.parseDouble(ratingStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Некорректный рейтинг", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Movie newMovie = new Movie(title, genre, rating, posterUrl);
                    FirebaseDatabase.getInstance().getReference("movies").push().setValue(newMovie);
                    Toast.makeText(this, "Фильм добавлен", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }


}
