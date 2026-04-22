package com.example.kinokassa.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.kinokassa.R;
import com.example.kinokassa.models.Movie;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class ManageMoviesAdapter extends RecyclerView.Adapter<ManageMoviesAdapter.MovieViewHolder> {

    private final Context context;
    private final List<Movie> movieList;

    public ManageMoviesAdapter(Context context, List<Movie> movieList) {
        this.context = context;
        this.movieList = movieList;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_manage_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);

        holder.textTitle.setText(movie.title);
        holder.textGenre.setText("Жанр: " + movie.genre);
        holder.textRating.setText("Рейтинг: " + movie.rating);

        Glide.with(context)
                .load(movie.posterUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_foreground)
                .into(holder.imagePoster);


        holder.buttonDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Удалить фильм")
                    .setMessage("Вы уверены, что хотите удалить \"" + movie.title + "\"?")
                    .setPositiveButton("Да", (dialog, which) -> {
                        FirebaseDatabase.getInstance().getReference("movies")
                                .child(movie.uid).removeValue();
                        Toast.makeText(context, "Фильм удалён", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    public static class MovieViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle, textGenre, textRating;
        ImageButton buttonDelete;

        ImageView imagePoster;


        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textAdminMovieTitle);
            textGenre = itemView.findViewById(R.id.textAdminMovieGenre);
            textRating = itemView.findViewById(R.id.textAdminMovieRating);
            buttonDelete = itemView.findViewById(R.id.buttonDeleteMovie);

            imagePoster = itemView.findViewById(R.id.imagePoster);

        }
    }
}
