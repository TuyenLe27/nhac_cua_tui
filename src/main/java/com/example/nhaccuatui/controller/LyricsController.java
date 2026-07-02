// src/main/java/com/example/nhaccuatui/controller/LyricsController.java
package com.example.nhaccuatui.controller;

import com.example.nhaccuatui.service.DBConnection;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LyricsController {

    @FXML private Label currentSongTitle;
    @FXML private Label currentSongArtist;
    @FXML private Button likeBtn;
    @FXML private Button addToPlaylistBtn;
    @FXML private Button shuffleBtn;
    @FXML private Button prevBtn;
    @FXML private Button playPauseBtn;
    @FXML private Button nextBtn;
    @FXML private Button repeatBtn;
    @FXML private Label currentTime;
    @FXML private Label totalTime;
    @FXML private Slider progressSlider;
    @FXML private Slider volumeSlider;

    @FXML private Label lyricsTitle;
    @FXML private ImageView lyricsCover;
    @FXML private TextArea lyricsText;
    @FXML private VBox lyricsContainer;





    private Timeline highlightTimeline;

    private List<String> lyricLines = new ArrayList<>();

    public ImageView getLyricsCover() {
        return lyricsCover;
    }


    public Label getLyricsTitle() {
        return lyricsTitle;
    }

    public void setSong(String title, String lyrics, String coverPath) {
        lyricsTitle.setText(title);
        updateLyricsText(lyrics);
        updateCoverImages(coverPath);
        startHighlighting();
    }



    private void bindToHomePlayer() {
        if (lyricsContainer.getScene() == null) {
            lyricsContainer.sceneProperty().addListener((obs, oldScene, newScene) -> {
                if (newScene != null) {
                    doBind();
                }
            });
        } else {
            doBind();
        }
    }

    private void doBind() {
        StackPane root = (StackPane) lyricsContainer.getScene().getRoot();
        BorderPane homePane = (BorderPane) root.getChildren().get(0);

        Label homeTitle = (Label) homePane.lookup("#currentSongTitle");
        Label homeArtist = (Label) homePane.lookup("#currentSongArtist");
        Label homeCurrentTime = (Label) homePane.lookup("#currentTime");
        Label homeTotalTime = (Label) homePane.lookup("#totalTime");
        Slider homeProgress = (Slider) homePane.lookup("#progressSlider");
        Slider homeVolume = (Slider) homePane.lookup("#volumeSlider");
        Button homePlayPause = (Button) homePane.lookup("#playPauseBtn");
        Button homeShuffle = (Button) homePane.lookup("#shuffleBtn");
        Button homePrev = (Button) homePane.lookup("#prevBtn");
        Button homeNext = (Button) homePane.lookup("#nextBtn");
        Button homeRepeat = (Button) homePane.lookup("#repeatBtn");
        Button homeLike = (Button) homePane.lookup("#likeBtn");
        Button homeAdd = (Button) homePane.lookup("#addToPlaylistBtn");

        // === 1. Bind text & time (1 chiều) ===
        currentSongTitle.textProperty().bind(homeTitle.textProperty());
        currentSongArtist.textProperty().bind(homeArtist.textProperty());
        currentTime.textProperty().bind(homeCurrentTime.textProperty());
        totalTime.textProperty().bind(homeTotalTime.textProperty());

        // === 2. Slider: 2 chiều ===
        progressSlider.valueProperty().bindBidirectional(homeProgress.valueProperty());
        volumeSlider.valueProperty().bindBidirectional(homeVolume.valueProperty());

        // === 3. Buttons: Copy action + sync style/text ===
        syncButton(playPauseBtn, homePlayPause);
        syncButton(shuffleBtn, homeShuffle);
        syncButton(prevBtn, homePrev);
        syncButton(nextBtn, homeNext);
        syncButton(repeatBtn, homeRepeat);
        syncButton(likeBtn, homeLike);
        syncButton(addToPlaylistBtn, homeAdd);

        // === 4. TỰ ĐỘNG CẬP NHẬT TOÀN BỘ LYRICS KHI currentSongTitle THAY ĐỔI ===
        homeTitle.textProperty().addListener((obs, oldTitle, newTitle) -> {
            if (newTitle != null && !newTitle.equals("Chọn 1 bài để phát")) {
                String lyrics = getLyricsFromTitle(newTitle);
                String coverPath = getCoverFromTitle(newTitle);
                Platform.runLater(() -> {
                    lyricsTitle.setText(newTitle);
                    updateLyricsText(lyrics);
                    updateCoverImages(coverPath);
                    startHighlighting(); // Highlight lại lời mới
                });
            }
        });
    }

    private String getLyricsFromTitle(String title) {
        String sql = "SELECT lyrics FROM songs WHERE title = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("lyrics");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Không có lời bài hát";
    }

    private String getCoverFromTitle(String title) {
        String sql = "SELECT cover_image FROM songs WHERE title = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("cover_image");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void updateLyricsText(String lyrics) {
        lyricLines.clear();
        for (String line : lyrics.split("\n")) {
            lyricLines.add(line.trim());
        }
        lyricsText.setText(String.join("\n", lyricLines));
    }

    private void updateCoverImages(String coverPath) {
        // Ảnh lớn
        if (coverPath != null && !coverPath.trim().isEmpty()) {
            String imagePath = DBConnection.getSongFilePath(coverPath);
            if (imagePath != null) {
                lyricsCover.setImage(new Image(imagePath));
            }
        } else {
            lyricsCover.setImage(null);
        }

        // Ảnh nhỏ trong player
        ImageView playerCoverInLyrics = (ImageView) lyricsContainer.lookup("#playerCoverInLyrics");
        if (playerCoverInLyrics == null) {
            Rectangle placeholder = (Rectangle) lyricsContainer.lookup("#playerCoverPlaceholder");
            if (placeholder != null) {
                ImageView imgView = new ImageView();
                imgView.setFitWidth(50);
                imgView.setFitHeight(50);
                imgView.setPreserveRatio(true);
                imgView.setId("playerCoverInLyrics");
                HBox parent = (HBox) placeholder.getParent();
                int index = parent.getChildren().indexOf(placeholder);
                parent.getChildren().set(index, imgView);
                playerCoverInLyrics = imgView;
            }
        }
        if (playerCoverInLyrics != null && coverPath != null && !coverPath.trim().isEmpty()) {
            String imagePath = DBConnection.getSongFilePath(coverPath);
            if (imagePath != null) {
                playerCoverInLyrics.setImage(new Image(imagePath));
            }
        }
    }

    private void syncButton(Button lyricsBtn, Button homeBtn) {
        // 1. Đồng bộ hành động
        lyricsBtn.setOnAction(homeBtn.getOnAction());

        // 2. Đồng bộ text
        lyricsBtn.textProperty().bind(homeBtn.textProperty());

        // 3. Đồng bộ style class (active/inactive) - dùng listener
        homeBtn.getStyleClass().addListener((javafx.collections.ListChangeListener<String>) c -> {
            lyricsBtn.getStyleClass().setAll(homeBtn.getStyleClass());
        });
        // Khởi tạo lần đầu
        lyricsBtn.getStyleClass().setAll(homeBtn.getStyleClass());
    }

    public void updatePlayerBinding() {
        if (lyricsContainer.getScene() != null) {
            doBind(); // gọi lại bind nếu cần
        }
    }


    private void startHighlighting() {
        if (highlightTimeline != null) highlightTimeline.stop();

        highlightTimeline = new Timeline();
        double lineDuration = 3.0;
        for (int i = 0; i < lyricLines.size(); i++) {
            final int index = i;
            KeyFrame keyFrame = new KeyFrame(
                    Duration.seconds(i * lineDuration),
                    e -> highlightLine(index)
            );
            highlightTimeline.getKeyFrames().add(keyFrame);
        }
        highlightTimeline.setCycleCount(1);
        highlightTimeline.play();
    }

    private void highlightLine(int index) {
        if (index >= lyricLines.size()) return;
        String line = lyricLines.get(index);
        int start = lyricsText.getText().indexOf(line);
        int end = start + line.length();
        if (start >= 0) {
            lyricsText.selectRange(start, end);
            scrollToLine(index);
        }
    }

    private void scrollToLine(int index) {
        double lineHeight = 30;
        double scrollTo = index * lineHeight - lyricsText.getHeight() / 3;
        lyricsText.setScrollTop(Math.max(0, scrollTo));
    }



    @FXML
    private void goBack() {
        if (highlightTimeline != null) highlightTimeline.stop();

        StackPane root = (StackPane) lyricsContainer.getScene().getRoot();
        BorderPane homePane = (BorderPane) root.getChildren().stream()
                .filter(node -> node instanceof BorderPane)
                .findFirst().orElse(null);

        if (homePane != null) {
            homePane.setVisible(true);
        }
        lyricsContainer.setVisible(false);

        // === KHÔNG PHÁT LẠI NHẠC TỰ ĐỘNG ===
        // XÓA đoạn mediaPlayer.play()
    }
}