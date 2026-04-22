package com.example.kinokassa.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kinokassa.R;
import com.example.kinokassa.SeatSelectionActivity;
import com.example.kinokassa.models.Session;

import java.util.List;

public class SessionAdapter extends RecyclerView.Adapter<SessionAdapter.SessionViewHolder> {

    private Context context;
    private List<Session> sessionList;
    private String movieId;

    private String movieTitle;

    private String movieGenre;
    private String posterUrl;

    public SessionAdapter(Context context, List<Session> sessionList, String movieId,
                          String movieTitle, String movieGenre, String posterUrl) {
        this.context = context;
        this.sessionList = sessionList;
        this.movieId = movieId;
        this.movieTitle = movieTitle;
        this.movieGenre = movieGenre;
        this.posterUrl = posterUrl;
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.session_item, parent, false);
        return new SessionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        Session session = sessionList.get(position);
        holder.textDate.setText("Дата: " + session.date);
        holder.textTime.setText("Время: " + session.time);
        holder.textHall.setText("Зал: " + session.hall);
        holder.textPrice.setText("Цена: " + session.price + "₽");
        holder.textFormat.setText(session.format);

        holder.buttonBuy.setOnClickListener(v -> {
            Toast.makeText(context, "Переход к покупке: " + session.time, Toast.LENGTH_SHORT).show();

            // Здесь переход к экрану покупки/выбора мест (позже создадим)
            // Intent intent = new Intent(context, SeatSelectionActivity.class);
            // intent.putExtra("movieId", movieId);
            // intent.putExtra("sessionDate", session.date);
            // intent.putExtra("sessionTime", session.time);
            // intent.putExtra("hall", session.hall);
            // context.startActivity(intent);
            Intent intent = new Intent(context, SeatSelectionActivity.class);
            intent.putExtra("title", movieTitle);
            intent.putExtra("genre", movieGenre);
            intent.putExtra("poster", posterUrl);
            intent.putExtra("date", session.date);
            intent.putExtra("time", session.time);
            intent.putExtra("hall", session.hall);
            intent.putExtra("price", session.price);
            intent.putExtra("format", session.format);
            intent.putExtra("movieId", movieId);
            context.startActivity(intent);

        });
    }

    @Override
    public int getItemCount() {
        return sessionList.size();
    }

    public static class SessionViewHolder extends RecyclerView.ViewHolder {
        TextView textDate, textTime, textHall;
        Button buttonBuy;

        TextView textPrice, textFormat;

        public SessionViewHolder(@NonNull View itemView) {
            super(itemView);
            textDate = itemView.findViewById(R.id.textDate);
            textTime = itemView.findViewById(R.id.textTime);
            textHall = itemView.findViewById(R.id.textHall);
            textPrice = itemView.findViewById(R.id.textPrice);
            textFormat = itemView.findViewById(R.id.textFormat);
            buttonBuy = itemView.findViewById(R.id.buttonBuy);
        }
    }
}
