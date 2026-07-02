// File: src/main/java/com/example/nhaccuatui/model/PlayList.java

package com.example.nhaccuatui.model;

public class PlayList {
    private final int id;
    private final String name;
    private final String coverImage;
    private final boolean isPublic;
    private final int songCount;

    // Constructor đầy đủ (dùng cho PlaylistService)
    public PlayList(int id, String name, String coverImage, boolean isPublic, int songCount) {
        this.id = id;
        this.name = name;
        this.coverImage = coverImage;
        this.isPublic = isPublic;
        this.songCount = songCount;
    }

    // Constructor rút gọn (dùng cho UI nếu cần)
    public PlayList(int id, String name, int songCount) {
        this(id, name, null, false, songCount);
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCoverImage() { return coverImage; }
    public boolean isPublic() { return isPublic; }
    public int getSongCount() { return songCount; }

    @Override
    public String toString() {
        return name + " (" + songCount + " bài)";
    }
}