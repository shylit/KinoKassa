package com.example.kinokassa.models;

public class Session {
    public String date;
    public String time;
    public String hall;
    public int price;
    public String format;

    public Session() {}

    public Session(String date, String time, String hall, int price, String format) {
        this.date = date;
        this.time = time;
        this.hall = hall;
        this.price = price;
        this.format = format;
    }
}

