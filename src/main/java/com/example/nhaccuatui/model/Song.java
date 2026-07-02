package com.example.nhaccuatui.model;

public class Song {
    private int songId;
    private String title;
    private Integer artistId;
    private String artistName;
    private Integer albumId;
    private String albumTitle;
    private Integer genreId;
    private String genreName;
    private int duration;
    private String filePath;
    private String coverImage;
    private String lyrics;
    private int playCount;
    private boolean isActive;

    public Song(int songId, String title, Integer artistId, String artistName, Integer albumId, String albumTitle,
                Integer genreId, String genreName, int duration, String filePath, String coverImage, String lyrics,
                int playCount, boolean isActive) {
        this.songId = songId;
        this.title = title;
        this.artistId = artistId;
        this.artistName = artistName;
        this.albumId = albumId;
        this.albumTitle = albumTitle;
        this.genreId = genreId;
        this.genreName = genreName;
        this.duration = duration;
        this.filePath = filePath;
        this.coverImage = coverImage;
        this.lyrics = lyrics;
        this.playCount = playCount;
        this.isActive = isActive;
    }

    // Getters
    public int getSongId() { return songId; }
    public String getTitle() { return title; }
    public Integer getArtistId() { return artistId; }
    public String getArtistName() { return artistName; }
    public Integer getAlbumId() { return albumId; }
    public String getAlbumTitle() { return albumTitle; }
    public Integer getGenreId() { return genreId; }
    public String getGenreName() { return genreName; }
    public int getDuration() { return duration; }
    public String getFilePath() { return filePath; }
    public String getCoverImage() { return coverImage; }
    public String getLyrics() { return lyrics; }
    public int getPlayCount() { return playCount; }
    public boolean isActive() { return isActive; }

    @Override
    public String toString() {
        return title + " - " + (artistName != null ? artistName : "Unknown");
    }
}