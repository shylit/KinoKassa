package com.example.kinokassa.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.kinokassa.R;
import com.example.kinokassa.models.Movie;

import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private Context context;
    private List<Movie> movieList;

    public MovieAdapter(Context context, List<Movie> movieList) {
        this.context = context;
        this.movieList = movieList;
    }

    public void setMovieList(List<Movie> newList) {
        this.movieList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.movie_item, parent, false);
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
                .into(holder.imagePoster);

        holder.itemView.setOnClickListener(v -> {
            listener.onMovieClick(movieList.get(position));
        });

    }

    @Override
    public int getItemCount() {
        return movieList != null ? movieList.size() : 0;
    }

    public interface OnMovieClickListener {
        void onMovieClick(Movie movie);
    }


    private OnMovieClickListener listener;

    public MovieAdapter(Context context, List<Movie> movieList, OnMovieClickListener listener) {
        this.context = context;
        this.movieList = movieList;
        this.listener = listener;
    }

    public static class MovieViewHolder extends RecyclerView.ViewHolder {
        ImageView imagePoster;
        TextView textTitle, textGenre, textRating;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            imagePoster = itemView.findViewById(R.id.imagePoster);
            textTitle = itemView.findViewById(R.id.textTitle);
            textGenre = itemView.findViewById(R.id.textGenre);
            textRating = itemView.findViewById(R.id.textRating);
        }
    }
}
