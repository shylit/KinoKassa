package com.example.kinokassa.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kinokassa.R;
import com.example.kinokassa.TicketActivity;
import com.example.kinokassa.models.TicketHistoryItem;

import java.util.ArrayList;
import java.util.List;

public class TicketHistoryAdapter extends RecyclerView.Adapter<TicketHistoryAdapter.TicketViewHolder> {

    private final Context context;
    private final List<TicketHistoryItem> ticketList;

    public TicketHistoryAdapter(Context context, List<TicketHistoryItem> ticketList) {
        this.context = context;
        this.ticketList = ticketList;
    }

    @NonNull
    @Override
    public TicketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_ticket_history, parent, false);
        return new TicketViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TicketViewHolder holder, int position) {
        TicketHistoryItem ticket = ticketList.get(position);

        String session = ticket.date + " • " + ticket.time + " • " + ticket.hall;
        String seats = String.join(", ", ticket.seats);

        holder.textTitle.setText(ticket.title);
        holder.textSession.setText(session);
        String seatsText = context.getString(R.string.seats_label, seats);
        holder.textSeats.setText(seatsText);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, TicketActivity.class);
            intent.putExtra("title", ticket.title);
            intent.putExtra("date", ticket.date);
            intent.putExtra("time", ticket.time);
            intent.putExtra("hall", ticket.hall);
            intent.putStringArrayListExtra("seats", new ArrayList<>(ticket.seats));
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return ticketList.size();
    }

    public static class TicketViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle, textSession, textSeats;

        public TicketViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textTicketTitle);
            textSession = itemView.findViewById(R.id.textTicketSession);
            textSeats = itemView.findViewById(R.id.textTicketSeats);
        }
    }
}
