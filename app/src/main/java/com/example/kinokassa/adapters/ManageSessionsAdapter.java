package com.example.kinokassa.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.kinokassa.ManageSessionListActivity;
import com.example.kinokassa.R;
import com.example.kinokassa.models.Movie;

import java.util.List;

public class ManageSessionsAdapter extends RecyclerView.Adapter<ManageSessionsAdapter.MovieViewHolder> {

    Context context;
    List<Movie> movieList;

    public ManageSessionsAdapter(Context context, List<Movie> movieList) {
        this.context = context;
        this.movieList = movieList;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_manage_session_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);

        holder.textTitle.setText(movie.title);
        holder.textGenre.setText("Жанр: " + movie.genre);
        Glide.with(context)
                .load(movie.posterUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_foreground) // покажет ошибку
                .into(holder.imagePoster);

        holder.buttonManage.setOnClickListener(v -> {
            Intent intent = new Intent(context, ManageSessionListActivity.class);
            intent.putExtra("movieId", movie.uid);
            intent.putExtra("movieTitle", movie.title);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        ImageView imagePoster;
        TextView textTitle, textGenre;
        Button buttonManage;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            imagePoster = itemView.findViewById(R.id.imagePoster);
            textTitle = itemView.findViewById(R.id.textTitle);
            textGenre = itemView.findViewById(R.id.textGenre);
            buttonManage = itemView.findViewById(R.id.buttonManageSessions);
        }
    }
}
