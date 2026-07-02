package com.example.nhaccuatui.model;

public class Album {
    private int albumId;
    private String title;
    private Integer artistId;
    private String artistName;
    private Integer releaseYear;
    private String coverImage;

    public Album(int albumId, String title, Integer artistId, String artistName, Integer releaseYear, String coverImage) {
        this.albumId = albumId;
        this.title = title;
        this.artistId = artistId;
        this.artistName = artistName;
        this.releaseYear = releaseYear;
        this.coverImage = coverImage;
    }

    public int getAlbumId() { return albumId; }
    public String getTitle() { return title; }
    public Integer getArtistId() { return artistId; }
    public String getArtistName() { return artistName; }
    public Integer getReleaseYear() { return releaseYear; }
    public String getCoverImage() { return coverImage; }

    @Override
    public String toString() {
        return title + (artistName != null ? " - " + artistName : "");
    }
}