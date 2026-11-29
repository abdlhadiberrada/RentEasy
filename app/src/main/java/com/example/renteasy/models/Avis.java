package com.example.renteasy.models;

public class Avis {
    public long ownerId;        // propriétaire noté
    public long reservationId;  // un seul avis par location (RG-05)
    public String author;
    public float rating;
    public String comment;
    public long date;

    public Avis(long ownerId, long reservationId, String author, float rating, String comment, long date) {
        this.ownerId = ownerId;
        this.reservationId = reservationId;
        this.author = author;
        this.rating = rating;
        this.comment = comment;
        this.date = date;
    }
}