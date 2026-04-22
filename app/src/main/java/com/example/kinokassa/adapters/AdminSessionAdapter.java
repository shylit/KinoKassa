package com.example.kinokassa.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kinokassa.R;
import com.example.kinokassa.models.Session;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class AdminSessionAdapter extends RecyclerView.Adapter<AdminSessionAdapter.ViewHolder> {

    Context context;
    List<Session> sessionList;
    String movieId;

    public AdminSessionAdapter(Context context, List<Session> sessionList, String movieId) {
        this.context = context;
        this.sessionList = sessionList;
        this.movieId = movieId;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_session, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Session session = sessionList.get(position);

        String info = session.date + " • " + session.time + " • " + session.hall;
        holder.textInfo.setText(info);
        holder.textFormat.setText("Формат: " + session.format);
        holder.textPrice.setText("Цена: " + session.price + "₽");

        holder.buttonDelete.setOnClickListener(v -> {
            String key = session.date + "_" + session.time + "_" + session.hall;

            new AlertDialog.Builder(context)
                    .setTitle("Удалить сеанс")
                    .setMessage("Удалить сеанс " + info + "?")
                    .setPositiveButton("Да", (dialog, which) -> {
                        FirebaseDatabase.getInstance().getReference("sessions")
                                .child(movieId).child(key).removeValue();
                        Toast.makeText(context, "Сеанс удалён", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return sessionList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textInfo, textFormat, textPrice;
        ImageButton buttonDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textInfo = itemView.findViewById(R.id.textSessionInfo);
            textFormat = itemView.findViewById(R.id.textSessionFormat);
            textPrice = itemView.findViewById(R.id.textSessionPrice);
            buttonDelete = itemView.findViewById(R.id.buttonDeleteSession);
        }
    }
}
