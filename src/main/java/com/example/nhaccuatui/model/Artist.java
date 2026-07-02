package com.example.nhaccuatui.model;

public class Artist {
    private int artistId;
    private String name;
    private String bio;
    private String avatar;

    public Artist(int artistId, String name, String bio, String avatar) {
        this.artistId = artistId;
        this.name = name;
        this.bio = bio;
        this.avatar = avatar;
    }

    public int getArtistId() { return artistId; }
    public String getName() { return name; }
    public String getBio() { return bio; }
    public String getAvatar() { return avatar; }

    @Override
    public String toString() {
        return name;
    }
}