package com.example.kinokassa.models;

import java.util.List;

public class TicketHistoryItem {
    public String movieId;
    public String title;
    public String date;
    public String time;
    public String hall;
    public List<String> seats;

    public TicketHistoryItem() {
        // Для Firebase
    }

    public TicketHistoryItem(String movieId, String title, String date, String time, String hall, List<String> seats) {
        this.movieId = movieId;
        this.title = title;
        this.date = date;
        this.time = time;
        this.hall = hall;
        this.seats = seats;
    }
}
