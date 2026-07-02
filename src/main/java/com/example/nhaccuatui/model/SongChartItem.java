package com.example.nhaccuatui.model;
// File: src/com/nhaccuatui/model/SongChartItem.java

public class SongChartItem {
    private final int rank;           // Thứ tự (1, 2, 3...)
    private final String title;       // Tên bài hát
    private final String artist;      // Tên nghệ sĩ
    private final int duration;       // Thời lượng (giây)
    private final String coverImage;  // Đường dẫn ảnh
    private final int songId;         // ID bài hát (dùng để play)

    // Constructor
    public SongChartItem(int rank, String title, String artist, int duration, String coverImage, int songId) {
        this.rank = rank;
        this.title = title;
        this.artist = artist != null ? artist : "Không rõ";
        this.duration = duration;
        this.coverImage = coverImage != null ? coverImage : "/images/default_song.jpg";
        this.songId = songId;
    }

    // Getters
    public int getRank() { return rank; }
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public int getDuration() { return duration; }
    public String getCoverImage() { return coverImage; }
    public int getSongId() { return songId; }

    // Format thời lượng: 245s → "4:05"
    public String getFormattedDuration() {
        int minutes = duration / 60;
        int seconds = duration % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    @Override
    public String toString() {
        return rank + ". " + title + " - " + artist;
    }
}