package com.example.kinokassa;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;

import com.example.kinokassa.adapters.MovieAdapter;
import com.example.kinokassa.models.Movie;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

import androidx.appcompat.widget.SearchView;

import androidx.appcompat.widget.Toolbar;

import android.widget.ImageButton;


public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    MovieAdapter adapter;
    List<Movie> movieList;
    DatabaseReference moviesRef;

    SearchView searchView;
    List<Movie> fullMovieList; // для хранения оригинального списка

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // создадим позже

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerView = findViewById(R.id.recyclerViewMovies);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        movieList = new ArrayList<>();
        adapter = new MovieAdapter(this, movieList, movie -> {
            Intent intent = new Intent(MainActivity.this, SessionsActivity.class);
            intent.putExtra("movieId", movie.uid);
            intent.putExtra("movieTitle", movie.title);
            intent.putExtra("movieGenre", movie.genre);
            intent.putExtra("posterUrl", movie.posterUrl);
            intent.putExtra("movieRating", String.valueOf(movie.rating));
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        moviesRef = FirebaseDatabase.getInstance().getReference("movies");

        loadMoviesFromFirebase();

        searchView = findViewById(R.id.searchView);

        searchView.setIconified(false); // раскрыть строку поиска сразу
        searchView.clearFocus(); // сбросить фокус, чтобы клавиатура не выскакивала автоматически

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false; // игнорируем кнопку "поиск"
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterMovies(newText);
                return true;
            }
        });
        ImageButton buttonProfile = findViewById(R.id.buttonProfile);
        buttonProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });
    }

    private void filterMovies(String query) {
        List<Movie> filteredList = new ArrayList<>();
        for (Movie movie : fullMovieList) {
            if (movie.title.toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(movie);
            }
        }
        adapter.setMovieList(filteredList);
    }

    private void loadMoviesFromFirebase() {

        moviesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                movieList.clear();
                fullMovieList = new ArrayList<>(); // сбрасываем оригинал

                for (DataSnapshot data : snapshot.getChildren()) {
                    Movie movie = data.getValue(Movie.class);
                    movie.uid = data.getKey(); // 👈 сохраняем uid фильма из Firebase
                    movieList.add(movie);
                    fullMovieList.add(movie);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Ошибка загрузки: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
