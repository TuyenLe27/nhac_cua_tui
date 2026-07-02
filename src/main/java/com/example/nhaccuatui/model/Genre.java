package com.example.nhaccuatui.model;

public class Genre {
    private int genreId;
    private String name;
    private String icon;

    public Genre(int genreId, String name, String icon) {
        this.genreId = genreId;
        this.name = name;
        this.icon = icon;
    }

    public int getGenreId() { return genreId; }
    public String getName() { return name; }
    public String getIcon() { return icon; }

    @Override
    public String toString() {
        return name;
    }
}