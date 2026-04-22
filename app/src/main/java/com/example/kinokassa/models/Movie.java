package com.example.kinokassa.models;

public class Movie {
    public String title;
    public String genre;
    public double rating;
    public String posterUrl;

    public String uid;


    // Пустой конструктор — нужен Firebase
    public Movie() {}

    // Конструктор с параметрами
    public Movie(String title, String genre, double rating, String posterUrl) {
        this.title = title;
        this.genre = genre;
        this.rating = rating;
        this.posterUrl = posterUrl;
    }
}
