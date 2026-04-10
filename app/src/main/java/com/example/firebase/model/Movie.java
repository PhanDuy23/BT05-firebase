package com.example.firebase.model;

public class Movie {
    private String id;
    private String title;
    private String genre;
    private String duration; // e.g. "120 min"
    private String description;
    private String posterUrl;
    private float rating;

    public Movie() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
}
