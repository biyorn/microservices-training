package com.epam.microservices.songservice.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "songs")
public class Song {

    @Id
    private int id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String artist;

    @Column(nullable = false, length = 100)
    private String album;

    @Column(nullable = false, length = 5)
    private String duration;

    @Column(nullable = false, length = 4)
    private String year;

    protected Song() {}

    public Song(int id, String name, String artist, String album, String duration, String year) {
        this.id = id;
        this.name = name;
        this.artist = artist;
        this.album = album;
        this.duration = duration;
        this.year = year;
    }

    public int id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String artist() {
        return artist;
    }

    public String album() {
        return album;
    }

    public String duration() {
        return duration;
    }

    public String year() {
        return year;
    }
}
