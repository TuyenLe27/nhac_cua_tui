package com.example.nhaccuatui.controller;

import com.example.nhaccuatui.model.PlayList;
import com.example.nhaccuatui.model.SongChartItem;
import com.example.nhaccuatui.service.PlaylistService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.EventHandler;
import javafx.scene.Cursor;
import javafx.scene.shape.SVGPath;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.event.ActionEvent;
//import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.io.File;
import javafx.geometry.Insets;
import com.example.nhaccuatui.App;
import com.example.nhaccuatui.model.User;
import com.example.nhaccuatui.service.DBConnection;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.shape.Circle;

import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.Node;
import javafx.util.StringConverter;
import org.w3c.dom.Text;

import javafx.scene.input.MouseButton;

import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;

import javafx.geometry.Side;


import javafx.geometry.Side;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HomeUserController {

    @FXML private HBox genreRow1;
    @FXML private HBox genreRow2;

    @FXML private BorderPane homePane;
    @FXML private VBox lyricsInclude;  // THÊM DÒNG NÀY


    // === FXML INJECTIONS ===
    @FXML private Label greetingLabel;

    // SỬA 5 DÒNG NÀY
    @FXML private ListView<SongChartItem> top50List;
    @FXML private ListView<SongChartItem> vietList;
    @FXML private ListView<SongChartItem> remixList;
    @FXML private ListView<SongChartItem> favoriteList;   // ← SỬA TỪ String
    @FXML private ListView<SongChartItem> recentList;     // ← SỬA TỪ String

    @FXML private Button addToPlaylistBtn;

    @FXML private Rectangle avatarRect;

    // PLAYER
    @FXML private Label currentSongTitle;
    @FXML private Label currentSongArtist;
    @FXML private Button playPauseBtn;
    @FXML private Button shuffleBtn;
    @FXML private Button prevBtn;
    @FXML private Button nextBtn;
    @FXML private Button repeatBtn;
    @FXML private Button likeBtn;
    @FXML private Label currentTime;
    @FXML private Label totalTime;
    @FXML private Slider progressSlider;
    @FXML private Slider volumeSlider;
    @FXML private Button lyricsBtn;
    @FXML private TextField searchField;

    // SIDEBAR NAVIGATION
    @FXML private Button exploreBtn;
    @FXML private Button forYouBtn;
    @FXML private Button myMusicBtn;
    @FXML private Button favoriteNavBtn;
    @FXML private Button recentNavBtn;

    @FXML private Button myPlaylistBtn;

    // CONTENT AREAS
    @FXML private ScrollPane mainContent;
    @FXML private VBox homeContent;
    @FXML private VBox favoriteContent;

    @FXML private HBox artistRow;

    @FXML private StackPane avatarContainer;

    // LYRICS
    @FXML private Pane lyricsView;
    private LyricsController lyricsController;

    @FXML private BorderPane adminInclude;
    private AdminPanelController adminController;



    // Thêm vào đầu class
    public String lastPlayedTitle = null;
    public String lastPlayedFilePath = null;




    // MEDIA PLAYER & PLAYLIST
    public static MediaPlayer mediaPlayer;
    public static boolean isPlaying = false;
    private List<String> currentPlaylist = new ArrayList<>();
    private int currentSongIndex = -1;
    private boolean isShuffle = false;
    private boolean isRepeat = false;
    private List<String> originalPlaylist = new ArrayList<>();
    private VBox recentContent;

    // Thêm vào phần biến
    private VBox forYouContent;
    private List<SongRecommendation> recommendationHistory = new ArrayList<>();
    private int currentRecIndex = -1;

    private VBox myMusicContent;
    private VBox currentPlaylistContent;
    private int currentPlaylistId = -1;
    private Task<Void> searchTask;


    // THÊM VÀO ĐẦU CLASS (sau các biến)
    public static HomeUserController instance;

//    private static class PlaylistInfo {
//        int id;
//        String title;
//        PlaylistInfo(int id, String title) {
//            this.id = id;
//            this.title = title;
//        }
//
//        @Override
//        public String toString() {
//            return title; // HIỂN THỊ TÊN PLAYLIST
//        }
//    }


    // === DÙNG CHUNG CHO TẤT CẢ BXH ===
    public static ListCell<SongChartItem> chartCellFactory(ListView<SongChartItem> listView) {
        return new ListCell<>() {
            private final ImageView cover = new ImageView();
            private final Label titleLabel = new Label();
            private final Label artistLabel = new Label();
            private final HBox hbox = new HBox(10);

            {
                cover.setFitWidth(40);
                cover.setFitHeight(40);
                cover.setPreserveRatio(true);
                titleLabel.getStyleClass().add("chart-song-title");
                artistLabel.getStyleClass().add("chart-song-artist");
                hbox.setAlignment(Pos.CENTER_LEFT);
                hbox.getChildren().addAll(cover, new VBox(titleLabel, artistLabel));
                hbox.setPrefHeight(50);
            }

            @Override
            protected void updateItem(SongChartItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    titleLabel.setText(item.getRank() + ". " + item.getTitle());
                    artistLabel.setText(item.getArtist());
                    if (item.getCoverImage() != null && !item.getCoverImage().isEmpty()) {
                        String path = DBConnection.getSongFilePath(item.getCoverImage());
                        if (path != null) {
                            cover.setImage(new Image(path, 40, 40, true, true));
                        } else {
                            cover.setImage(null);
                        }
                    } else {
                        cover.setImage(null);
                    }
                    setGraphic(hbox);
                }
            }
        };
    }




    private void loadTopArtists() {
        String sql = """
        SELECT a.artist_id, a.name, a.avatar, COUNT(DISTINCT s.song_id) as song_count
        FROM artists a
        JOIN songs s ON a.artist_id = s.artist_id
        WHERE s.is_active = TRUE
        GROUP BY a.artist_id, a.name, a.avatar
        ORDER BY song_count DESC, a.name
        LIMIT 10
        """;

        List<Node> artistCards = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int artistId = rs.getInt("artist_id");
                String name = rs.getString("name");
                String avatarPath = rs.getString("avatar");
                int songCount = rs.getInt("song_count");

                // Tạo card
                VBox card = createArtistCard(artistId, name, avatarPath, songCount);
                artistCards.add(card);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Cập nhật UI
        Platform.runLater(() -> {
            HBox container = (HBox) homeContent.lookup("#artistRow");
            if (container != null) {
                container.getChildren().setAll(artistCards);
            }
        });
    }

    // === METHOD RIÊNG: TẠO CARD NGHỆ SĨ (ẢNH VUÔNG, BO GÓC) ===
    private VBox createArtistCard(int artistId, String name, String avatarPath, int songCount) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(150);
        card.setStyle(
                "-fx-background: linear-gradient(to bottom right, #1e1e1e, #1a1a1a); " +
                        "-fx-background-radius: 20; " +
                        "-fx-padding: 18; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 20, 0, 0, 6); " +
                        "-fx-cursor: hand;"
        );

        // Hover effect
        String baseStyle = card.getStyle();
        card.setOnMouseEntered(e -> card.setStyle(baseStyle +
                "-fx-scale-x: 1.06; -fx-scale-y: 1.06; " +
                "-fx-effect: dropshadow(gaussian, #ff6b6b, 25, 0.5, 0, 0);"
        ));
        card.setOnMouseExited(e -> card.setStyle(baseStyle));

        // === ẢNH VUÔNG + BO GÓC (KHÔNG TRÒN) ===
        StackPane imgContainer = new StackPane();
        imgContainer.setPrefSize(100, 100);
        imgContainer.setStyle("-fx-background-color: #2a2a2a; -fx-background-radius: 16;"); // nền + bo góc

        ImageView img = new ImageView();
        img.setFitWidth(100);
        img.setFitHeight(100);
        img.setPreserveRatio(true);
        img.setSmooth(true);
        img.setStyle("-fx-background-radius: 16;"); // bo góc ảnh

        if (avatarPath != null && !avatarPath.isEmpty()) {
            String path = DBConnection.getSongFilePath(avatarPath);
            if (path != null) {
                img.setImage(new Image(path, 100, 100, true, true));
            }
        }

        imgContainer.getChildren().add(img);

        // Tên nghệ sĩ
        Label nameLbl = new Label(name);
        nameLbl.setStyle("-fx-font-size: 15; -fx-font-weight: 700; -fx-text-fill: #ffffff;");

        // Số bài hát
        Label countLbl = new Label(songCount + " bài hát");
        countLbl.setStyle("-fx-font-size: 12; -fx-text-fill: #8b949e;");

        card.getChildren().addAll(imgContainer, nameLbl, countLbl);
        card.setOnMouseClicked(e -> showArtistDetail(artistId, name));

        return card;
    }

    private void showArtistDetail(int artistId, String artistName) {
        setActiveNav(null); // Tắt active sidebar

        VBox page = new VBox(25);
        page.getStyleClass().add("p-5");

        // HEADER: ảnh lớn + tên + nút phát tất cả
        HBox header = new HBox(30);
        header.setAlignment(Pos.CENTER_LEFT);

        // Ảnh lớn
        StackPane bigCover = new StackPane();
        bigCover.setPrefSize(300, 300);
        Circle bigClip = new Circle(150, 150, 150);
        ImageView bigImg = new ImageView();
        bigImg.setFitWidth(300);
        bigImg.setFitHeight(300);
        bigImg.setClip(bigClip);

        String avatarPath = getArtistAvatar(artistId);
        if (avatarPath != null) {
            String path = DBConnection.getSongFilePath(avatarPath);
            if (path != null) bigImg.setImage(new Image(path));
        }
        bigCover.getChildren().add(bigImg);

        // Info
        VBox info = new VBox(10);
        Label nameLbl = new Label(artistName);
        nameLbl.getStyleClass().add("artist-detail-name");
        nameLbl.setStyle("-fx-font-size: 36; -fx-font-weight: 800; -fx-text-fill: #ffffff;"); // TO HƠN

        Label followerLbl = new Label("14.183 followers"); // Tạm thời
        followerLbl.getStyleClass().add("artist-detail-followers");

        Button playAllBtn = new Button("Phát tất cả");
        playAllBtn.getStyleClass().addAll("btn", "btn-success", "btn-lg");
        playAllBtn.setOnAction(e -> playAllSongsByArtist(artistId));

        info.getChildren().addAll(nameLbl, followerLbl, playAllBtn);
        header.getChildren().addAll(bigCover, info);

        // Danh sách bài hát
        Label songsHeader = new Label("Bài hát");
        songsHeader.getStyleClass().add("section-subheader");

        ListView<SongChartItem> songList = new ListView<>();
        songList.getStyleClass().add("chart-list");
        songList.setPrefHeight(500);
        songList.setCellFactory(HomeUserController::chartCellFactory);
        songList.setOnMouseClicked(e -> playSongFromChartList(songList));

        loadSongsByArtist(artistId, songList);

        // === PHẦN ALBUM ===
        Label albumHeader = new Label("Album");
        albumHeader.getStyleClass().add("section-subheader");
        VBox albumContainer = new VBox(10);
        albumContainer.setAlignment(Pos.CENTER_LEFT);

        page.getChildren().addAll(header, songsHeader, songList, albumHeader, albumContainer);

        loadAlbumsByArtist(artistId, albumContainer); // TẢI ALBUM

        mainContent.setContent(page);
        hideOtherContents();
    }




    private void loadAlbumsByArtist(int artistId, VBox container) {
        String sql = """
    SELECT al.album_id, al.title, al.cover_image, al.release_year, COUNT(s.song_id) as song_count
    FROM albums al
    LEFT JOIN songs s ON al.album_id = s.album_id AND s.is_active = TRUE
    WHERE al.artist_id = ?
    GROUP BY al.album_id, al.title, al.cover_image, al.release_year
    ORDER BY al.release_year DESC, al.title
    """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, artistId);
            ResultSet rs = ps.executeQuery();

            List<Node> albumCards = new ArrayList<>();
            while (rs.next()) {
                int albumId = rs.getInt("album_id");
                String title = rs.getString("title");
                String cover = rs.getString("cover_image");
                int year = rs.getInt("release_year");
                int songCount = rs.getInt("song_count");

                VBox card = new VBox(8);
                card.setAlignment(Pos.CENTER);
                card.setPrefWidth(160);
                card.setMinHeight(220);
                card.getStyleClass().add("album-card");

                StackPane imgContainer = new StackPane();
                imgContainer.setPrefSize(140, 140);
                Rectangle clip = new Rectangle(140, 140);
                clip.setArcWidth(16); clip.setArcHeight(16);
                ImageView imgView = new ImageView();
                imgView.setFitWidth(140);
                imgView.setFitHeight(140);
                imgView.setPreserveRatio(true);
                imgView.setClip(clip);

                if (cover != null && !cover.isEmpty()) {
                    String path = DBConnection.getSongFilePath(cover);
                    if (path != null) imgView.setImage(new Image(path));
                }
                imgContainer.getChildren().add(imgView);

                Label titleLbl = new Label(title);
                titleLbl.getStyleClass().add("album-title");

                Label infoLbl = new Label(year + " • " + songCount + " bài");
                infoLbl.getStyleClass().add("album-info");

                card.getChildren().addAll(imgContainer, titleLbl, infoLbl);
                card.setOnMouseClicked(e -> playAlbum(albumId));
                albumCards.add(card);
            }

            Platform.runLater(() -> {
                if (albumCards.isEmpty()) {
                    Label noAlbum = new Label("Chưa có album");
                    noAlbum.getStyleClass().add("text-muted");
                    container.getChildren().add(noAlbum);
                    return;
                }

                ScrollPane scroll = new ScrollPane();
                scroll.setFitToHeight(true);
                scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

                HBox content = new HBox(15);
                content.setAlignment(Pos.CENTER_LEFT);
                content.getChildren().addAll(albumCards);
                scroll.setContent(content);

                Button leftBtn = new Button();
                leftBtn.setPrefSize(36, 36);
                leftBtn.setStyle("-fx-background-radius: 18; -fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 1; -fx-border-radius: 18;");
                leftBtn.setOnAction(e -> scroll.setHvalue(scroll.getHvalue() - 0.3));
                ImageView leftIcon = new ImageView();
                leftIcon.setFitWidth(18); leftIcon.setFitHeight(18);
                leftBtn.setGraphic(leftIcon);

                Button rightBtn = new Button();
                rightBtn.setPrefSize(36, 36);
                rightBtn.setStyle("-fx-background-radius: 18; -fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 1; -fx-border-radius: 18;");
                rightBtn.setOnAction(e -> scroll.setHvalue(scroll.getHvalue() + 0.3));
                ImageView rightIcon = new ImageView();
                rightIcon.setFitWidth(18); rightIcon.setFitHeight(18);
                rightBtn.setGraphic(rightIcon);

                HBox nav = new HBox(10, leftBtn, scroll, rightBtn);
                nav.setAlignment(Pos.CENTER);
                HBox.setHgrow(scroll, Priority.ALWAYS);

                String leftPath = getIconFromDB("Left Arrow");
                String rightPath = getIconFromDB("Right Arrow");
                if (leftPath != null) {
                    String url = DBConnection.getSongFilePath(leftPath);
                    if (url != null) leftIcon.setImage(new Image(url));
                }
                if (rightPath != null) {
                    String url = DBConnection.getSongFilePath(rightPath);
                    if (url != null) rightIcon.setImage(new Image(url));
                }

                container.getChildren().add(nav);
            });

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    private void playAlbum(int albumId) {
        String sql = """
    SELECT s.title, a.name
    FROM songs s
    JOIN artists a ON s.artist_id = a.artist_id
    WHERE s.album_id = ? AND s.is_active = TRUE
    ORDER BY s.title
    """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, albumId);
            ResultSet rs = ps.executeQuery();

            currentPlaylist.clear();
            originalPlaylist.clear();
            while (rs.next()) {
                String item = rs.getString("title") + " - " + rs.getString("name");
                currentPlaylist.add(item);
                originalPlaylist.add(item);
            }

            if (!currentPlaylist.isEmpty()) {
                currentSongIndex = 0;
                playCurrentSong();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private String getArtistAvatar(int artistId) {
        String sql = "SELECT avatar FROM artists WHERE artist_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, artistId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("avatar");
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private void loadSongsByArtist(int artistId, ListView<SongChartItem> list) {
        String sql = """
    SELECT 
        s.song_id,
        s.title, 
        a.name AS artist_name, 
        s.duration,
        s.cover_image
    FROM songs s
    JOIN artists a ON s.artist_id = a.artist_id
    WHERE s.artist_id = ? AND s.is_active = TRUE
    ORDER BY s.play_count DESC
    """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, artistId);
            ResultSet rs = ps.executeQuery();
            ObservableList<SongChartItem> items = FXCollections.observableArrayList();
            int rank = 1;
            while (rs.next()) {
                items.add(new SongChartItem(
                        rank++,
                        rs.getString("title"),
                        rs.getString("artist_name"),
                        rs.getInt("duration"),
                        rs.getString("cover_image"),
                        rs.getInt("song_id")
                ));
            }
            list.setItems(items);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void playAllSongsByArtist(int artistId) {
        String sql = """
        SELECT s.title, a.name
        FROM songs s
        JOIN artists a ON s.artist_id = a.artist_id
        WHERE s.artist_id = ? AND s.is_active = TRUE
        ORDER BY s.play_count DESC
        """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, artistId);
            ResultSet rs = ps.executeQuery();
            currentPlaylist.clear();
            originalPlaylist.clear();
            while (rs.next()) {
                String item = rs.getString("title") + " - " + rs.getString("name");
                currentPlaylist.add(item);
                originalPlaylist.add(item);
            }
            if (!currentPlaylist.isEmpty()) {
                currentSongIndex = 0;
                playCurrentSong();
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }





    private int ensureMyPlaylistExists() {
        User user = App.getCurrentUser();
        if (user == null) return -1;

        String title = "Playlist của bạn";
        String sql = "SELECT playlist_id FROM user_playlists WHERE user_id = ? AND title = ?";
        String insertSql = "INSERT INTO user_playlists (user_id, title, created_at) VALUES (?, ?, NOW())";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, user.getUserId());
            ps.setString(2, title);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("playlist_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, user.getUserId());
            ps.setString(2, title);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }


    public void loadGenresFromDB() {
        String sql = "SELECT name, icon FROM genres ORDER BY genre_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<VBox> genreCards = new ArrayList<>();
            while (rs.next()) {
                String name = rs.getString("name");
                String icon = rs.getString("icon");

                VBox card = new VBox(10);
                card.setAlignment(Pos.CENTER);
                card.setPrefWidth(180);
                card.getStyleClass().add("playlist-card");

                Rectangle img = new Rectangle(140, 140);
                img.getStyleClass().add("card-image");
                if (icon != null && !icon.isEmpty()) {
                    String path = DBConnection.getSongFilePath(icon);
                    if (path != null) {
                        img.setStyle("-fx-fill: url('" + path + "'); -fx-background-size: cover;");
                    }
                }

                Label title = new Label(name);
                title.getStyleClass().add("card-title");

                card.getChildren().addAll(img, title);

                // Click → phát nhạc theo thể loại
                card.setOnMouseClicked(e -> playGenre(name));

                genreCards.add(card);
            }

            // Chia 2 hàng
            Platform.runLater(() -> {
                genreRow1.getChildren().clear();  // XÓA HÀNG 1 CŨ
                genreRow2.getChildren().clear();  // XÓA HÀNG 2 CŨ

                for (int i = 0; i < genreCards.size(); i++) {
                    if (i < 5) {
                        genreRow1.getChildren().add(genreCards.get(i));
                    } else if (i < 10) {
                        genreRow2.getChildren().add(genreCards.get(i));
                    }
                }
            });

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void playGenre(String genreName) {
        String sql = """
        SELECT s.title, a.name
        FROM songs s
        LEFT JOIN artists a ON s.artist_id = a.artist_id
        JOIN genres g ON s.genre_id = g.genre_id
        WHERE g.name = ? AND s.is_active = TRUE
        ORDER BY s.play_count DESC
        LIMIT 20
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, genreName);
            ResultSet rs = ps.executeQuery();

            currentPlaylist.clear();
            originalPlaylist.clear();

            while (rs.next()) {
                String title = rs.getString("title");
                String artistName = rs.getString("name");
                if (artistName == null || artistName.trim().isEmpty()) {
                    artistName = "Unknown Artist";
                }
                // Đảm bảo artist tồn tại
                ensureArtistExists(artistName);

                String item = title + " - " + artistName;
                currentPlaylist.add(item);
                originalPlaylist.add(item);
            }

            if (!currentPlaylist.isEmpty()) {
                currentSongIndex = 0;
                playCurrentSong();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadSearchSongs(String keyword, ListView<SongChartItem> list) {
        String sql = """
    SELECT 
        s.song_id,
        s.title, 
        a.name AS artist_name, 
        s.duration,
        s.cover_image
    FROM songs s
    LEFT JOIN artists a ON s.artist_id = a.artist_id
    WHERE s.title LIKE ? OR a.name LIKE ?
    ORDER BY s.title
    LIMIT 10
    """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ResultSet rs = ps.executeQuery();
            ObservableList<SongChartItem> items = FXCollections.observableArrayList();
            int rank = 1;
            while (rs.next()) {
                items.add(new SongChartItem(
                        rank++,
                        rs.getString("title"),
                        rs.getString("artist_name") != null ? rs.getString("artist_name") : "Unknown",
                        rs.getInt("duration"),
                        rs.getString("cover_image"),
                        rs.getInt("song_id")
                ));
            }
            list.setItems(items);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private VBox createSummaryBox(String title, int count, String iconPath) {
        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPrefWidth(180);
        box.setPrefHeight(180);
        box.getStyleClass().add("summary-box");
        box.setCursor(Cursor.HAND);

        // === ICON (DÙNG ImageView) ===
        ImageView icon = new ImageView();
        icon.setFitWidth(64);
        icon.setFitHeight(64);
        icon.setPreserveRatio(true);
        icon.getStyleClass().add("summary-icon-img");

        try {
            String path = DBConnection.getSongFilePath(iconPath);
            if (path != null) {
                Image img = new Image(path, 64, 64, true, true);
                if (!img.isError()) {
                    icon.setImage(img);
                }
            }
        } catch (Exception ignored) {}

        // === TIÊU ĐỀ ===
        Label label = new Label(title);
        label.getStyleClass().add("summary-title");

        // === SỐ LƯỢNG ===
        Label countLabel = new Label(count + (count <= 1 ? " bài hát" : " bài hát"));
        if (title.contains("Playlist")) {
            countLabel.setText(count + (count <= 1 ? " playlist" : " playlist"));
        }
        countLabel.getStyleClass().add("summary-count");

        box.getChildren().addAll(icon, label, countLabel);

        // === HOVER MƯỢT ===
//        box.setOnMouseEntered(e -> box.setStyle(
//                "-fx-background-color: #2a2a2a; -fx-background-radius: 16; " +
//                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0.3, 0, 5); " +
//                        "-fx-scale-x: 1.05; -fx-scale-y: 1.05;"
//        ));
//        box.setOnMouseExited(e -> box.setStyle(
//                "-fx-background-color: transparent; -fx-background-radius: 16; " +
//                        "-fx-effect: none; -fx-scale-x: 1; -fx-scale-y: 1;"
//        ));




        // === KHÔNG GHI ĐÈ NỀN → CHO PHÉP INLINE STYLE TỪ createMyMusicPage() ===
        return box;
    }

    private String extractSvgPathContent(String svgContent) {
        Pattern pattern = Pattern.compile(
                "<path[^>]*d=[\"']([^\"']+)[\"'][^>]*>",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL
        );
        Matcher matcher = pattern.matcher(svgContent);
        return matcher.find() ? matcher.group(1) : null;
    }

    private int getFavoriteCount() {
        String sql = "SELECT COUNT(*) FROM user_favorites WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, App.getCurrentUser().getUserId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private int getRecentCount() {
        String sql = "SELECT COUNT(DISTINCT song_id) FROM user_history WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, App.getCurrentUser().getUserId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private int getPlaylistCount() {
        String sql = "SELECT COUNT(*) FROM user_playlists WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, App.getCurrentUser().getUserId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private void loadMyPlaylistsSummary(VBox container) {
        String sql = """
        SELECT up.title, COUNT(ps.song_id) as song_count
        FROM user_playlists up
        LEFT JOIN playlist_songs ps ON up.playlist_id = ps.playlist_id
        WHERE up.user_id = ?
        GROUP BY up.playlist_id, up.title
        ORDER BY up.created_at DESC
        """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, App.getCurrentUser().getUserId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String name = rs.getString("title");
                int count = rs.getInt("song_count");
                HBox item = new HBox(15);
                item.setAlignment(Pos.CENTER_LEFT);
                item.getStyleClass().add("playlist-summary-item");

                Rectangle wave = new Rectangle(40, 40);
                wave.getStyleClass().add("wave-placeholder");

                VBox info = new VBox(2);
                Label titleLbl = new Label(name);
                titleLbl.getStyleClass().add("playlist-summary-title");
                Label countLbl = new Label(count + " bài hát");
                countLbl.getStyleClass().add("playlist-summary-count");
                info.getChildren().addAll(titleLbl, countLbl);

                item.getChildren().addAll(wave, info);
                container.getChildren().add(item);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void showMyMusic() {
        setActiveNav(myMusicBtn);
        myMusicContent = createMyMusicPage(); // TẠO MỚI MỖI LẦN → SỐ MỚI NHẤT
        mainContent.setContent(myMusicContent);
        myMusicContent.setVisible(true);
        hideOtherContents();
    }

    private VBox createMyMusicPage() {
        VBox page = new VBox(30);
        page.setAlignment(Pos.CENTER);
        page.getStyleClass().add("p-5");
        page.setStyle("-fx-background: linear-gradient(to bottom, #0f0f0f, #1a1a1a);");

        // === THÔNG TIN NGƯỜI DÙNG: ẢNH TRÁI + INFO PHẢI ===
        HBox userInfoBox = new HBox(25);
        userInfoBox.setAlignment(Pos.CENTER_LEFT);
        userInfoBox.setMaxWidth(800);
//        userInfoBox.setStyle(
//                "-fx-background-color: #1e1e1e; " +
//                        "-fx-background-radius: 20; " +
//                        "-fx-padding: 30; " +
//                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 20, 0.3, 0, 8); " +
//                        "-fx-border-color: #333; " +
//                        "-fx-border-width: 1; " +
//                        "-fx-border-radius: 20;"
//        );

        // --- ẢNH AVATAR BÊN TRÁI ---
        StackPane avatarContainer = new StackPane();
        avatarContainer.setPrefSize(120, 120);
        avatarContainer.setStyle(
                "-fx-background-color: #2a2a2a; " +
                        "-fx-background-radius: 60; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 12, 0, 0, 4);"
        );

        ImageView avatarImg = new ImageView();
        avatarImg.setFitWidth(110);
        avatarImg.setFitHeight(110);
        avatarImg.setPreserveRatio(true);
        avatarImg.setSmooth(true);
        avatarImg.setStyle("-fx-background-radius: 55;");

        User user = App.getCurrentUser();
        if (user != null && user.getAvatar() != null && !user.getAvatar().equals("/images/default_avatar.png")) {
            String path = DBConnection.getSongFilePath(user.getAvatar());
            if (path != null) {
                avatarImg.setImage(new Image(path, 110, 110, true, true));
            }
        }
        avatarContainer.getChildren().add(avatarImg);

        // --- THÔNG TIN BÊN PHẢI ---
        VBox infoBox = new VBox(8);
        infoBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(infoBox, Priority.ALWAYS);

        Label nameLabel = new Label(user != null ? user.getFullName() : "Người dùng");
        nameLabel.setStyle(
                "-fx-font-size: 24; " +
                        "-fx-font-weight: 800; " +
                        "-fx-text-fill: #ffffff; " +
                        "-fx-padding: 0 0 5 0;"
        );

        Label emailLabel = new Label(user != null ? user.getEmail() : "email@example.com");
        emailLabel.setStyle(
                "-fx-font-size: 15; " +
                        "-fx-font-weight: 600; " +
                        "-fx-text-fill: #8b949e;"
        );

//        Label joinDateLabel = new Label();
//        if (user != null && user.getCreatedAt() != null) {
//            joinDateLabel.setText("Tham gia: " +
//                    user.getCreatedAt().toLocalDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
//        } else {
//            joinDateLabel.setText("Tham gia: Chưa xác định");
//        }
//        joinDateLabel.setStyle(
//                "-fx-font-size: 13; " +
//                        "-fx-font-weight: 500; " +
//                        "-fx-text-fill: #666;"
//        );, joinDateLabel

        infoBox.getChildren().addAll(nameLabel, emailLabel);

        userInfoBox.getChildren().addAll(avatarContainer, infoBox);

        // === TIÊU ĐỀ "CỦA TÔI" ===
//        Label title = new Label("Của tôi");
//        title.setStyle(
//                "-fx-font-size: 36; " +
//                        "-fx-font-weight: 800; " +
//                        "-fx-text-fill: #ffffff; " +
//                        "-fx-padding: 20 0;"
//        );
//        title.setMaxWidth(Double.MAX_VALUE);
//        title.setAlignment(Pos.CENTER);

        // === GRID 3 Ô ===
        GridPane grid = new GridPane();
        grid.setHgap(30);
        grid.setVgap(30);
        grid.setAlignment(Pos.CENTER);

        int myPlaylistId = ensureMyPlaylistExists();
        int myPlaylistCount = getMyPlaylistSongCount(myPlaylistId);

        VBox favBox = createSummaryBox("Yêu Thích", getFavoriteCount(), getIconFromDB("Yêu Thích"));
        favBox.setStyle(
                "-fx-background-color: #1e1e1e; -fx-background-radius: 16; -fx-padding: 20; " +
                        "-fx-border-color: #ff6b6b; -fx-border-width: 2; -fx-border-radius: 16; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 12, 0, 0, 4);"
        );
        favBox.lookup(".summary-title").setStyle("-fx-font-weight: 800; -fx-text-fill: #ffffff;");
        favBox.lookup(".summary-count").setStyle("-fx-font-weight: 700; -fx-text-fill: #ff6b6b;");
        favBox.setOnMouseClicked(e -> showFavorites());

        VBox recentBox = createSummaryBox("Nghe gần đây", getRecentCount(), getIconFromDB("Nghe gần đây"));
        recentBox.setStyle(
                "-fx-background-color: #1e1e1e; -fx-background-radius: 16; -fx-padding: 20; " +
                        "-fx-border-color: #1db954; -fx-border-width: 2; -fx-border-radius: 16; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 12, 0, 0, 4);"
        );
        recentBox.lookup(".summary-title").setStyle("-fx-font-weight: 800; -fx-text-fill: #ffffff;");
        recentBox.lookup(".summary-count").setStyle("-fx-font-weight: 700; -fx-text-fill: #1db954;");
        recentBox.setOnMouseClicked(e -> showRecent());

        VBox myPlaylistBox = createSummaryBox("Playlist của tôi", myPlaylistCount, getIconFromDB("Playlist của tôi"));
        myPlaylistBox.setStyle(
                "-fx-background-color: #1e1e1e; -fx-background-radius: 16; -fx-padding: 20; " +
                        "-fx-border-color: #9c27b0; -fx-border-width: 2; -fx-border-radius: 16; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 12, 0, 0, 4);"
        );
        myPlaylistBox.lookup(".summary-title").setStyle("-fx-font-weight: 800; -fx-text-fill: #ffffff;");
        myPlaylistBox.lookup(".summary-count").setStyle("-fx-font-weight: 700; -fx-text-fill: #9c27b0;");
        myPlaylistBox.setOnMouseClicked(e -> showMyPlaylistPage(myPlaylistId));

        grid.add(favBox, 0, 0);
        grid.add(recentBox, 1, 0);
        grid.add(myPlaylistBox, 2, 0);

        // === THÊM VÀO PAGE ===title,
        page.getChildren().addAll(userInfoBox, grid);
        return page;
    }

    // === HỖ TRỢ: LẤY ICON TỪ DB ===
    private String getIconFromDB(String name) {
        String sql = "SELECT icon FROM genres WHERE name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("icon"); // VD: "/images/heart-icon.svg"
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private int getMyPlaylistSongCount(int playlistId) {
        if (playlistId == -1) return 0;
        String sql = "SELECT COUNT(*) FROM playlist_songs WHERE playlist_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Class nội bộ
    private static class SongRecommendation {
        String title, artist, cover, lyrics;
        SongRecommendation(String t, String a, String c, String l) {
            this.title = t; this.artist = a; this.cover = c; this.lyrics = l;
        }
    }

    // === AVATAR MENU ===
    private void setupAvatarMenu() {
        ContextMenu contextMenu = new ContextMenu();
        User user = App.getCurrentUser();
        if (user == null) return;

        // === THAY AVATAR ===
        CustomMenuItem changeAvatarItem = createMenuItem("Thay avatar", e -> showChangeAvatarDialog());

        // === ADMIN PANEL ===
        CustomMenuItem adminPanelItem = null;
        if ("ADMIN".equals(user.getRole())) {
            adminPanelItem = createMenuItem("Admin Panel", e -> openAdminPanel());
            adminPanelItem.getContent().setStyle(
                    adminPanelItem.getContent().getStyle().replace("#e6edf3", "#ff6b6b") // ĐỎ
            );
        }

        // === ĐĂNG XUẤT ===
        CustomMenuItem logoutItem = createMenuItem("Đăng xuất", e -> logout());

        // === THÊM VÀO MENU ===
        contextMenu.getItems().add(changeAvatarItem);
        if (adminPanelItem != null) {
            contextMenu.getItems().add(new SeparatorMenuItem());
            contextMenu.getItems().add(adminPanelItem);
        }
        contextMenu.getItems().add(new SeparatorMenuItem());
        contextMenu.getItems().add(logoutItem);

        // === STYLE MENU ===
        contextMenu.setStyle(
                "-fx-background-color: #1e1e1e; " +
                        "-fx-background-radius: 12; " +
                        "-fx-border-color: #333; " +
                        "-fx-border-width: 1; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 20, 0.3, 0, 8); " +
                        "-fx-padding: 8;"
        );

        avatarContainer.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                updateAvatarDisplay();
                contextMenu.show(avatarContainer, Side.BOTTOM, 0, 0);
            }
        });
    }

    // === HÀM TẠO MENU ITEM (TÁI SỬ DỤNG) ===
    private CustomMenuItem createMenuItem(String text, EventHandler<ActionEvent> action) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-text-fill: #e6edf3; " +
                        "-fx-font-size: 14; " +
                        "-fx-font-weight: 600; " +
                        "-fx-padding: 10 20; " +
                        "-fx-background-radius: 8; " +
                        "-fx-cursor: hand;"
        );
        label.setOnMouseEntered(e -> label.setStyle(
                label.getStyle() +
                        "-fx-background-color: #2a2a2a; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 1);"
        ));
        label.setOnMouseExited(e -> label.setStyle(
                label.getStyle().replace(
                        "-fx-background-color: #2a2a2a; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 1);", ""
                )
        ));

        CustomMenuItem item = new CustomMenuItem(label);
        item.setOnAction(action);
        return item;
    }

    // === DIALOG THAY AVATAR ===
    private void showChangeAvatarDialog() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Hình ảnh", "*.jpg", "*.jpeg", "*.png")
        );
        File file = fileChooser.showOpenDialog(avatarRect.getScene().getWindow());
        if (file == null) return;

        try {
            // Crop vuông 200x200
            File croppedFile = cropAvatarToSquare(file);
            String destPath = copyFileToResources(croppedFile, "avatars");

            // Cập nhật DB
            String sql = "UPDATE users SET avatar = ? WHERE user_id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, destPath);
                ps.setInt(2, App.getCurrentUser().getUserId());
                ps.executeUpdate();
            }

            // Cập nhật User object
            App.getCurrentUser().setAvatar(destPath);

            // Cập nhật giao diện
            Platform.runLater(this::updateAvatarDisplay); // CẬP NHẬT NGAY

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText(null);
            alert.setContentText("Đổi avatar thành công!");
            alert.show();

        } catch (Exception ex) {
            ex.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText(null);
            alert.setContentText("Lỗi: " + ex.getMessage());
            alert.show();
        }
    }

    private File cropAvatarToSquare(File inputFile) throws IOException {
        BufferedImage original = ImageIO.read(inputFile);
        if (original == null) throw new IOException("Không thể đọc ảnh");

        int size = Math.min(original.getWidth(), original.getHeight());
        int x = (original.getWidth() - size) / 2;
        int y = (original.getHeight() - size) / 2;
        BufferedImage cropped = original.getSubimage(x, y, size, size);

        BufferedImage resized = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resized.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(cropped, 0, 0, 200, 200, null);
        g2d.dispose();

        String format = inputFile.getName().toLowerCase().contains("png") ? "png" : "jpg";
        File temp = File.createTempFile("avatar_", "." + format);
        temp.deleteOnExit();
        ImageIO.write(resized, format, temp);
        return temp;
    }

    private String copyFileToResources(File file, String subfolder) throws IOException {
        Path destDir = Paths.get("src/main/resources/com/example/nhaccuatui/images/" + subfolder);
        if (!Files.exists(destDir)) {
            Files.createDirectories(destDir);
        }

        String userId = String.valueOf(App.getCurrentUser().getUserId());
        String ext = file.getName().substring(file.getName().lastIndexOf('.'));
        Path dest = destDir.resolve("avatar_user" + userId + ext);

        // GHI ĐÈ FILE CŨ NẾU ĐÃ TỒN TẠI
        Files.copy(file.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);

        return "/images/" + subfolder + "/avatar_user" + userId + ext;
    }

    private Node currentAdminRoot = null; // KHỞI TẠO RÕ RÀNG

    // === PHƯƠNG THỨC CÔNG KHAI ĐỂ ADMIN GỌI ===
    public void resumeLastSong() {
        if (lastPlayedTitle != null && lastPlayedFilePath != null) {
            currentSongTitle.setText(lastPlayedTitle);
            currentSongArtist.setText(extractArtist(lastPlayedTitle));
            playMusic(lastPlayedFilePath);
            saveToHistory(lastPlayedTitle);
            updateLikeButtonState(lastPlayedTitle);

            // Cập nhật ảnh bìa
            String cover = getCoverFromTitle(lastPlayedTitle);
            updatePlayerCoverIfSongMatches(lastPlayedTitle, cover);
        }
    }



    private void openAdminPanel() {
        if (!"ADMIN".equals(App.getCurrentUser().getRole())) return;
        try {
            // === LƯU TRẠNG THÁI NHẠC TRƯỚC KHI DỪNG ===
            if (mediaPlayer != null && isPlaying) {
                lastPlayedTitle = currentSongTitle.getText();
                lastPlayedFilePath = getFilePathFromTitle(lastPlayedTitle);
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/nhaccuatui/fxml/admin-panel.fxml"));
            BorderPane adminRoot = loader.load();
            adminController = loader.getController();
            StackPane root = (StackPane) homePane.getParent();
            root.getChildren().add(adminRoot);

            homePane.setVisible(false);
            homePane.setManaged(false);
            if (lyricsInclude != null) {
                lyricsInclude.setVisible(false);
                lyricsInclude.setManaged(false);
            }

            // DỪNG NHẠC
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.dispose();
                mediaPlayer = null;
            }

            adminRoot.setVisible(true);
            adminController.showDashboard();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void logout() {
        App.setCurrentUser(null);
        try {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.dispose();
                mediaPlayer = null;
            }
            App.setRoot("login");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }



    private void showForYou() {
        setActiveNav(forYouBtn);

        if (forYouContent == null) {
            forYouContent = createForYouPage();
        }

        mainContent.setContent(forYouContent);
        forYouContent.setVisible(true);
        homeContent.setVisible(false);

        // TỰ ĐỘNG PHÁT BÀI GỢI Ý ĐẦU TIÊN KHI VÀO TRANG
        Platform.runLater(() -> {
            if (recommendationHistory.isEmpty()) {
                showNextRecommendation(
                        (VBox) ((VBox) forYouContent.getChildren().get(1)).getChildren().get(0),
                        (ImageView) forYouContent.lookup(".for-you-card ImageView"),
                        (Label) forYouContent.lookup(".for-you-song-title"),
                        (Label) forYouContent.lookup(".for-you-artist"),
                        (TextArea) forYouContent.lookup(".for-you-lyrics")
                );
            } else {
                // Nếu đã có lịch sử → phát lại bài hiện tại
                SongRecommendation current = recommendationHistory.get(currentRecIndex);
                playRecommendedSong(current);
            }
        });
    }

    private VBox createForYouPage() {
        VBox page = new VBox(20);
        page.setAlignment(Pos.CENTER);
        page.getStyleClass().add("p-5");
        page.setStyle("-fx-background: linear-gradient(to bottom, #0f0f0f, #1a1a1a);");

        // === TIÊU ĐỀ NHỎ ===
        Label title = new Label("Dành riêng cho bạn");
        title.setStyle(
                "-fx-font-size: 22; " +
                        "-fx-font-weight: 700; " +
                        "-fx-text-fill: #ffffff; " +
                        "-fx-padding: 0 0 15 0;"
        );

        // === CARD NHỎ NHƯNG RỘNG 2 BÊN (700px) ===
        VBox card = new VBox(18);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(700);
        card.setPrefWidth(700);
        card.setStyle(
                "-fx-background-color: #1e1e1e; " +
                        "-fx-background-radius: 16; " +
                        "-fx-padding: 25 40; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 20, 0.3, 0, 8); " +
                        "-fx-border-color: #333; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 16;"
        );

        // === ẢNH + INFO BÊN TRÁI ===
        HBox contentRow = new HBox(25);
        contentRow.setAlignment(Pos.CENTER_LEFT);

        // --- ẢNH BÌA NHỎ ---
        StackPane coverContainer = new StackPane();
        coverContainer.setPrefSize(140, 140);
        coverContainer.setStyle(
                "-fx-background-color: #2a2a2a; " +
                        "-fx-background-radius: 12; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 8, 0, 0, 2);"
        );

        ImageView coverImg = new ImageView();
        coverImg.setFitWidth(130);
        coverImg.setFitHeight(130);
        coverImg.setPreserveRatio(true);
        coverImg.setSmooth(true);
        coverImg.setStyle("-fx-background-radius: 10;");
        coverContainer.getChildren().add(coverImg);

        // --- INFO BÊN PHẢI ---
        VBox infoBox = new VBox(8);
        infoBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(infoBox, Priority.ALWAYS);

        Label songTitle = new Label();
        songTitle.setStyle(
                "-fx-font-size: 19; " +
                        "-fx-font-weight: 700; " +
                        "-fx-text-fill: #ffffff; " +
                        "-fx-padding: 0 0 4 0;"
        );
        songTitle.setMaxWidth(500);
        songTitle.setWrapText(true);

        Label artistName = new Label();
        artistName.setStyle(
                "-fx-font-size: 15; " +
                        "-fx-font-weight: 600; " +
                        "-fx-text-fill: #1db954;"
        );

        // --- LYRICS NHỎ, CUỘN DỌC ---
        TextArea lyricsText = new TextArea();
        lyricsText.setWrapText(true);
        lyricsText.setEditable(false);
        lyricsText.setPrefRowCount(4);
        lyricsText.setPrefWidth(500);
        lyricsText.setStyle(
                "-fx-background-color: #2a2a2a; " +
                        "-fx-background-radius: 12; " +
                        "-fx-text-fill: #e0e0e0; " +
                        "-fx-font-size: 13; " +
                        "-fx-padding: 12; " +
                        "-fx-border-color: #404040; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 12;"
        );

        ScrollPane lyricsScroll = new ScrollPane(lyricsText);
        lyricsScroll.setFitToWidth(true);
        lyricsScroll.setPrefHeight(100);
        lyricsScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        infoBox.getChildren().addAll(songTitle, artistName, lyricsScroll);

        contentRow.getChildren().addAll(coverContainer, infoBox);

        // === NÚT UP/DOWN NHỎ DƯỚI ===
        HBox navButtons = new HBox(16);
        navButtons.setAlignment(Pos.CENTER);

        Button prevBtn = createMiniNavButton();
        ImageView upIcon = new ImageView();
        upIcon.setFitWidth(16);
        upIcon.setFitHeight(16);
        prevBtn.setGraphic(upIcon);
        prevBtn.setOnAction(e -> showPreviousRecommendation(card, coverImg, songTitle, artistName, lyricsText));

        Button nextBtn = createMiniNavButton();
        ImageView downIcon = new ImageView();
        downIcon.setFitWidth(16);
        downIcon.setFitHeight(16);
        nextBtn.setGraphic(downIcon);
        nextBtn.setOnAction(e -> showNextRecommendation(card, coverImg, songTitle, artistName, lyricsText));

        navButtons.getChildren().addAll(prevBtn, nextBtn);

        // === THÊM VÀO CARD ===
        card.getChildren().addAll(contentRow, navButtons);

        // === CĂN GIỮA TRÊN MÀN HÌNH ===
        StackPane wrapper = new StackPane(card);
        wrapper.setAlignment(Pos.CENTER);
        page.getChildren().addAll(title, wrapper);

        // === LOAD ICON ===
        Platform.runLater(() -> {
            String upPath = getIconFromDB("Up Button");
            String downPath = getIconFromDB("Down Button");
            if (upPath != null) {
                String url = DBConnection.getSongFilePath(upPath);
                if (url != null) upIcon.setImage(new Image(url));
            }
            if (downPath != null) {
                String url = DBConnection.getSongFilePath(downPath);
                if (url != null) downIcon.setImage(new Image(url));
            }
        });

        showNextRecommendation(card, coverImg, songTitle, artistName, lyricsText);
        return page;
    }

    // === NÚT MINI ===
    private Button createMiniNavButton() {
        Button btn = new Button();
        btn.setStyle(
                "-fx-background-color: #2a2a2a; " +
                        "-fx-background-radius: 50; " +
                        "-fx-min-width: 36; -fx-min-height: 36; " +
                        "-fx-cursor: hand; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 1);"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(btn.getStyle() + "-fx-background-color: #1db954; -fx-scale-x: 1.1; -fx-scale-y: 1.1;"));
        btn.setOnMouseExited(e -> btn.setStyle(btn.getStyle().replace("-fx-background-color: #1db954; -fx-scale-x: 1.1; -fx-scale-y: 1.1;", "")));
        return btn;
    }

    private void showNextRecommendation(VBox card, ImageView img, Label titleLbl, Label artistLbl, TextArea lyricsTxt) {
        SongRecommendation rec = getRandomSong();
        if (rec == null) return;
        recommendationHistory.add(rec);
        currentRecIndex = recommendationHistory.size() - 1;
        updateRecommendationUI(rec, img, titleLbl, artistLbl, lyricsTxt);
        playRecommendedSong(rec);
    }

    private void showPreviousRecommendation(VBox card, ImageView img, Label titleLbl, Label artistLbl, TextArea lyricsTxt) {
        if (currentRecIndex <= 0) return;
        currentRecIndex--;
        SongRecommendation rec = recommendationHistory.get(currentRecIndex);
        updateRecommendationUI(rec, img, titleLbl, artistLbl, lyricsTxt);

        // TỰ ĐỘNG PHÁT BÀI
        playRecommendedSong(rec);
    }

    private void playRecommendedSong(SongRecommendation rec) {
        currentSongTitle.setText(rec.title);
        currentSongArtist.setText(rec.artist);
        String filePath = getFilePathFromTitle(rec.title);
        if (filePath != null) {
            playMusic(filePath);
            saveToHistory(rec.title);
            updateLikeButtonState(rec.title);
            updatePlayerCoverIfSongMatches(rec.title, rec.cover);

            // === TỰ ĐỘNG CHUYỂN BÀI KHI HẾT ===
            if (mediaPlayer != null) {
                mediaPlayer.setOnEndOfMedia(() -> {
                    Platform.runLater(() -> {
                        // LẤY CARD ĐÚNG CÁCH (không ép kiểu sai)
                        VBox card = (VBox) forYouContent.getChildren().get(1);
                        ImageView img = (ImageView) card.lookup(".for-you-card ImageView");
                        Label titleLbl = (Label) card.lookup(".for-you-song-title");
                        Label artistLbl = (Label) card.lookup(".for-you-artist");
                        TextArea lyricsTxt = (TextArea) card.lookup(".for-you-lyrics");

                        showNextRecommendation(card, img, titleLbl, artistLbl, lyricsTxt);
                    });
                });
            }
        } else {
            currentSongTitle.setText("Không tìm thấy: " + rec.title);
        }
    }

    private void updateRecommendationUI(SongRecommendation rec, ImageView img, Label titleLbl, Label artistLbl, TextArea lyricsTxt) {
        titleLbl.setText(rec.title);
        artistLbl.setText(rec.artist);
        lyricsTxt.setText(rec.lyrics);

        // Load ảnh
        if (rec.cover != null && !rec.cover.isEmpty()) {
            try {
                String imagePath = DBConnection.getSongFilePath(rec.cover);
                if (imagePath != null) {
                    img.setImage(new Image(imagePath));
                }
            } catch (Exception e) {
                img.setImage(null);
            }
        } else {
            img.setImage(null);
        }
    }

    private SongRecommendation getRandomSong() {
        String sql = """
        SELECT s.title, a.name, s.cover_image, s.lyrics
        FROM songs s
        LEFT JOIN artists a ON s.artist_id = a.artist_id
        WHERE s.is_active = TRUE
        ORDER BY RAND()
        LIMIT 1
        """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new SongRecommendation(
                        rs.getString("title"),
                        rs.getString("name") != null ? rs.getString("name") : "Unknown",
                        rs.getString("cover_image"),
                        rs.getString("lyrics") != null ? rs.getString("lyrics") : "Không có lời"
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


    private int createPlaylistInDB(String name) {
        String sql = "INSERT INTO user_playlists (user_id, title, created_at) VALUES (?, ?, NOW())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, App.getCurrentUser().getUserId());
            ps.setString(2, name);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private void addPlaylistToSidebar(String name, int playlistId) {
        Platform.runLater(() -> {
            VBox container = (VBox) mainContent.getScene().lookup("#userPlaylistContainer");
            if (container == null) return;

            Button btn = new Button(name);
            btn.getStyleClass().add("nav-btn");
            btn.setOnAction(e -> showPlaylistPage(playlistId, name));

            container.getChildren().add(0, btn); // HIỆN TRÊN CÙNG (mới nhất)
            // HOẶC: container.getChildren().add(btn); // HIỆN DƯỚI CÙNG
        });
    }



    private VBox createPlaylistPageWithSongs(int playlistId, String playlistName) {
        VBox page = new VBox(20);
        page.getStyleClass().add("p-5");

        // Header
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        StackPane coverPlaceholder = new StackPane();
        coverPlaceholder.setPrefSize(120, 120);
        coverPlaceholder.setStyle("-fx-background-color: #333; -fx-background-radius: 10;");
        Label waveIcon = new Label("Wave");
        waveIcon.setStyle("-fx-font-size: 48; -fx-text-fill: #666;");
        coverPlaceholder.getChildren().add(waveIcon);

        VBox info = new VBox(5);
        Label title = new Label(playlistName);
        title.getStyleClass().add("playlist-title");
        Label count = new Label("Playlist • 0 bài hát");
        count.getStyleClass().add("playlist-subtitle");
        info.getChildren().addAll(title, count);
        header.getChildren().addAll(coverPlaceholder, info);

        // Nút
        HBox buttons = new HBox(10);
        Button playAll = new Button("Phát tất cả");
        playAll.getStyleClass().addAll("btn", "btn-success", "btn-sm");
        playAll.setOnAction(e -> playPlaylist(playlistId));
        playAll.setDisable(true);
        buttons.getChildren().add(playAll);

        // Danh sách bài hát
        ListView<SongChartItem> songList = new ListView<>();
        songList.getStyleClass().add("chart-list");
        songList.setPrefHeight(400);
        songList.setCellFactory(HomeUserController::chartCellFactory);
        songList.setOnMouseClicked(e -> playSongFromChartList(songList));

        // THÊM TẤT CẢ VÀO PAGE
        page.getChildren().addAll(header, buttons, songList);

        return page;
    }

    private void loadPlaylistSongs(int playlistId, ListView<SongChartItem> list, Label countLabel, Button playAllBtn) {
        String sql = """
    SELECT 
        s.song_id,
        s.title, 
        a.name AS artist_name, 
        s.duration,
        s.cover_image, 
        ps.position
    FROM playlist_songs ps
    JOIN songs s ON ps.song_id = s.song_id
    LEFT JOIN artists a ON s.artist_id = a.artist_id
    WHERE ps.playlist_id = ?
    ORDER BY ps.position
    """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            ResultSet rs = ps.executeQuery();
            ObservableList<SongChartItem> items = FXCollections.observableArrayList();
            int count = 0;
            while (rs.next()) {
                items.add(new SongChartItem(
                        rs.getInt("position"),
                        rs.getString("title"),
                        rs.getString("artist_name") != null ? rs.getString("artist_name") : "Unknown",
                        rs.getInt("duration"),
                        rs.getString("cover_image"),
                        rs.getInt("song_id")
                ));
                count++;
            }
            list.setItems(items);
            countLabel.setText("Playlist • " + count + " bài hát");
            playAllBtn.setDisable(count == 0);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private void playPlaylist(int playlistId) {
        String sql = """
        SELECT s.title, a.name
        FROM playlist_songs ps
        JOIN songs s ON ps.song_id = s.song_id
        LEFT JOIN artists a ON s.artist_id = a.artist_id
        WHERE ps.playlist_id = ?
        ORDER BY ps.position
        """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            ResultSet rs = ps.executeQuery();
            currentPlaylist.clear();
            originalPlaylist.clear();
            while (rs.next()) {
                String item = rs.getString("title") + " - " + (rs.getString("name") != null ? rs.getString("name") : "Unknown");
                currentPlaylist.add(item);
                originalPlaylist.add(item);
            }
            if (!currentPlaylist.isEmpty()) {
                currentSongIndex = 0;
                playCurrentSong();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    public void loadUserPlaylists() {
        String sql = "SELECT playlist_id, title FROM user_playlists WHERE user_id = ? ORDER BY created_at DESC";
        List<PlaylistInfo> playlists = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, App.getCurrentUser().getUserId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    playlists.add(new PlaylistInfo(rs.getInt("playlist_id"), rs.getString("title")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }

        Platform.runLater(() -> {
            VBox container = (VBox) mainContent.getScene().lookup("#userPlaylistContainer");
            if (container == null) return;

            // === XÓA TẤT CẢ PLAYLIST CŨ TRƯỚC KHI THÊM MỚI ===
            container.getChildren().clear();

            for (PlaylistInfo p : playlists) {
                Button btn = new Button(p.title);
                btn.getStyleClass().add("nav-btn");
                btn.setOnAction(e -> showPlaylistPage(p.id, p.title));
                container.getChildren().add(btn); // Thêm ở dưới cùng
            }
        });
    }

    private void showPlaylistPage(int playlistId, String playlistName) {
        setActiveNav(null);
        currentPlaylistId = playlistId;
        currentPlaylistContent = createPlaylistPageWithSongs(playlistId, playlistName); // ĐÃ GÁN
        mainContent.setContent(currentPlaylistContent);
        currentPlaylistContent.setVisible(true);
        hideOtherContents();

        // CHỜ SCENE SẴN SÀNG RỒI MỚI LOAD
        currentPlaylistContent.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(() -> {
                    ListView<SongChartItem> list = (ListView<SongChartItem>) currentPlaylistContent.getChildren().get(2);
                    Label countLabel = (Label) ((VBox) ((HBox) currentPlaylistContent.getChildren().get(0)).getChildren().get(1)).getChildren().get(1);
                    Button playAllBtn = (Button) ((HBox) currentPlaylistContent.getChildren().get(1)).getChildren().get(0);
                    loadPlaylistSongs(playlistId, list, countLabel, playAllBtn); // TẢI BÀI HÁT
                });
            }
        });
    }


    private void hideOtherContents() {
        if (homeContent != null) homeContent.setVisible(false);
        if (favoriteContent != null) favoriteContent.setVisible(false);
        if (recentContent != null) recentContent.setVisible(false);
        if (forYouContent != null) forYouContent.setVisible(false);
        if (currentPlaylistContent != null) currentPlaylistContent.setVisible(false);
    }

    // === SERVICE & USER ID ===
    private final PlaylistService playlistService = new PlaylistService();

    // === LẤY DANH SÁCH PLAYLIST ===
    private ObservableList<PlayList> getUserPlaylists() {
        User currentUser = App.getCurrentUser();
        if (currentUser == null) {
            return FXCollections.observableArrayList();
        }
        return playlistService.getPlaylistsByUser(currentUser.getUserId()); // ← DÙNG USER ĐANG ĐĂNG NHẬP
    }

    // === DIALOG TẠO PLAYLIST ===
    private void showCreatePlaylistDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Tạo Playlist Mới");
        dialog.setHeaderText("Nhập tên playlist:");
        dialog.setContentText("Tên:");

        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                User currentUser = App.getCurrentUser();
                if (currentUser == null) return;

                int newId = playlistService.createPlaylist(currentUser.getUserId(), name.trim());
                if (newId != -1) {
                    showMyPlaylistPage(newId);
                }
            }
        });
    }
//    // === PLAY BÀI HÁT TỪ ID ===
//    private void playSongFromChartList(int songId) {
//        // TODO: Gọi hàm play ở PlayerController
//        System.out.println("Đang phát bài hát ID: " + songId);
//        // Ví dụ: playerController.playSong(songId);
//    }
// === PLAY BÀI HÁT ===
private void playSong(int songId) {
    System.out.println("Phát bài hát ID: " + songId);
    // Gọi player: playerController.play(songId);
}
    private void showMyPlaylistPage(Integer selectedPlaylistId) {
        setActiveNav(myPlaylistBtn);

        VBox page = new VBox(20);
        page.getStyleClass().add("p-5");

        // === TIÊU ĐỀ ===
        Label titleLabel = new Label("Playlist của bạn");
        titleLabel.getStyleClass().add("section-header");
        titleLabel.setStyle("-fx-font-size: 36; -fx-font-weight: 800; -fx-text-fill: #ffffff;"); // TO HƠN

        // === NÚT TẠO PLAYLIST ===
         Button createPlaylistBtn = new Button("Tạo Playlist");
         createPlaylistBtn.setStyle( "-fx-background-color: linear-gradient(to right, #1db954, #1ed760); "
         + "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; "
         + "-fx-padding: 10 24 10 24; -fx-background-radius: 50; "
         + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 2); -fx-cursor: hand;" );
         createPlaylistBtn.setOnMouseEntered(e -> createPlaylistBtn.setStyle( "-fx-background-color: linear-gradient(to right, #1ed760, #22e66e); "
         + "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; "
         + "-fx-padding: 10 24 10 24; -fx-background-radius: 50; "
         + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 12, 0, 0, 3); "
         + "-fx-scale-x: 1.05; -fx-scale-y: 1.05; -fx-cursor: hand;" ));
         createPlaylistBtn.setOnMouseExited(e -> createPlaylistBtn.setStyle( "-fx-background-color: linear-gradient(to right, #1db954, #1ed760); "
         + "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; "
         + "-fx-padding: 10 24 10 24; -fx-background-radius: 50; "
         + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 2); -fx-cursor: hand;" ));
         createPlaylistBtn.setOnAction(e -> showCreatePlaylistDialog());

        // === DANH SÁCH PLAYLIST ===
        VBox playlistSection = new VBox(12);
        playlistSection.setPadding(new Insets(30, 0, 0, 0));

        Label playlistHeader = new Label("Danh sách playlist");
        playlistHeader.setStyle("-fx-font-size: 16px; -fx-font-weight: 600; -fx-text-fill: #e6edf3;");

        VBox playlistListBox = new VBox(8);
        playlistListBox.setStyle("-fx-background-color: #161b22; -fx-background-radius: 12; -fx-padding: 12;");

        // === DANH SÁCH BÀI HÁT ===
        VBox songSection = new VBox(10);
        songSection.setVisible(false); // ban đầu ẩn
        songSection.managedProperty().bind(songSection.visibleProperty());

        Label songHeader = new Label();
        songHeader.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        ListView<SongChartItem> songList = new ListView<>();
        songList.getStyleClass().add("chart-list");
        songList.setPrefHeight(500);
        songList.setCellFactory(HomeUserController::chartCellFactory);
        songList.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                SongChartItem selected = songList.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    playSong(selected.getSongId());
                }
            }
        });

        songSection.getChildren().addAll(songHeader, songList);

        // === TẢI DANH SÁCH PLAYLIST TỪ DB ===
        ObservableList<PlayList> userPlaylists = getUserPlaylists();

        if (userPlaylists.isEmpty()) {
            Label empty = new Label("Bạn chưa có playlist nào. Hãy tạo một cái!");
            empty.setStyle("-fx-text-fill: #8b949e; -fx-font-style: italic; -fx-padding: 10;");
            playlistListBox.getChildren().add(empty);
        } else {
            for (PlayList pl : userPlaylists) {
                HBox item = new HBox(12);
                item.setAlignment(Pos.CENTER_LEFT);
                item.setPadding(new Insets(10));
                item.setStyle("-fx-background-color: #21262d; -fx-background-radius: 10; -fx-cursor: hand;");

                Label icon = new Label("🎵");
                icon.setStyle("-fx-font-size: 18px;");

                VBox info = new VBox(2);
                Label name = new Label(pl.getName());
                name.setStyle("-fx-text-fill: #e6edf3; -fx-font-weight: bold;");
                Label count = new Label(pl.getSongCount() + " bài hát");
                count.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px;");
                info.getChildren().addAll(name, count);

                item.getChildren().addAll(icon, info);
                HBox.setHgrow(info, Priority.ALWAYS);

                // Hover effect
                item.setOnMouseEntered(e -> item.setStyle("-fx-background-color: #30363d; -fx-background-radius: 10;"));
                item.setOnMouseExited(e -> item.setStyle("-fx-background-color: #21262d; -fx-background-radius: 10;"));

                // Khi bấm vào playlist
                item.setOnMouseClicked(e -> {
                    ObservableList<SongChartItem> songs = playlistService.getSongsInPlaylist(pl.getId());
                    songList.setItems(songs);

                    int songCount = playlistService.getSongCount(pl.getId());
                    songHeader.setText(pl.getName() + " • " + songCount + " bài hát");

                    songSection.setVisible(true);
                });

                playlistListBox.getChildren().add(item);
            }
        }

        playlistSection.getChildren().addAll(playlistHeader, playlistListBox);

        // === THÊM VÀO PAGE ===
        page.getChildren().addAll(titleLabel, createPlaylistBtn, playlistSection, songSection);
        mainContent.setContent(page);
        hideOtherContents();

        // Thêm CSS file (nếu chưa có)
//        page.getStylesheets().add(getClass().getResource("/com/example/smartmusicplayer/styles/style.css").toExternalForm());
    }


    private void playSongFromChartList(ListView<SongChartItem> list) {
        SongChartItem selected = list.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String fullTitle = selected.getTitle() + " - " + selected.getArtist();

        currentPlaylist.clear();
        currentPlaylist.addAll(list.getItems().stream()
                .map(item -> item.getTitle() + " - " + item.getArtist())
                .toList());
        originalPlaylist.clear();
        originalPlaylist.addAll(currentPlaylist);

        currentSongIndex = currentPlaylist.indexOf(fullTitle);
        if (currentSongIndex == -1) return;

        playCurrentSong();
    }

    private void loadPlaylistSongsSimple(int playlistId, ListView<SongChartItem> list) {
        String sql = """
    SELECT 
        s.song_id,
        s.title, 
        a.name AS artist_name, 
        s.duration,
        s.cover_image, 
        ps.position
    FROM playlist_songs ps
    JOIN songs s ON ps.song_id = s.song_id
    LEFT JOIN artists a ON s.artist_id = a.artist_id
    WHERE ps.playlist_id = ?
    ORDER BY ps.position
    """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            ResultSet rs = ps.executeQuery();
            ObservableList<SongChartItem> items = FXCollections.observableArrayList();
            while (rs.next()) {
                items.add(new SongChartItem(
                        rs.getInt("position"),
                        rs.getString("title"),
                        rs.getString("artist_name") != null ? rs.getString("artist_name") : "Unknown",
                        rs.getInt("duration"),
                        rs.getString("cover_image"),
                        rs.getInt("song_id")
                ));
            }
            list.setItems(items);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Class PlaylistInfo
    public class PlaylistInfo {
        public int id;
        public String title;

        public PlaylistInfo(int id, String title) {
            this.id = id;
            this.title = title;
        }

        @Override
        public String toString() {
            return title; // ChoiceDialog sẽ hiển thị title
        }
    }

    // Method addToMyPlaylist
    private void addToMyPlaylist() {
        String currentSong = currentSongTitle.getText();
        if ("Chọn 1 bài để phát".equals(currentSong)) return;

        int songId = getSongIdFromTitle(currentSong);
        if (songId == -1) return;

        List<PlaylistInfo> userPlaylists = new ArrayList<>();
        String sql = "SELECT playlist_id, title FROM user_playlists WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, App.getCurrentUser().getUserId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                userPlaylists.add(new PlaylistInfo(rs.getInt("playlist_id"), rs.getString("title")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }

        if (userPlaylists.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thông báo");
            alert.setHeaderText(null);
            alert.setContentText("Bạn chưa có playlist nào. Vui lòng tạo playlist trước!");
            alert.showAndWait();
            return;
        }

        ChoiceDialog<PlaylistInfo> dialog = new ChoiceDialog<>(userPlaylists.get(0), userPlaylists);
        dialog.setTitle("Chọn Playlist");
        dialog.setHeaderText(null);
        dialog.setContentText("Chọn playlist để thêm bài:");

        Optional<PlaylistInfo> result = dialog.showAndWait();
        if (result.isEmpty()) return;

        PlaylistInfo selected = result.get();
        addSongToPlaylist(songId, selected.id); // ← GỌI HÀM ĐÃ SỬA

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Thành công");
        alert.setHeaderText(null);
        alert.setContentText("Đã thêm vào playlist: " + selected.title);
        alert.show();

        // === RELOAD ĐÚNG TRANG ĐANG MỞ ===
        Platform.runLater(() -> {
            Node currentPage = (Node) mainContent.getContent();

            // 1. Nếu đang ở trang chi tiết playlist (showPlaylistPage)
            if (currentPlaylistId == selected.id && currentPlaylistContent != null) {
                ListView<SongChartItem> list = (ListView<SongChartItem>) currentPlaylistContent.getChildren().get(2);
                Label countLabel = (Label) ((VBox) ((HBox) currentPlaylistContent.getChildren().get(0)).getChildren().get(1)).getChildren().get(1);
                Button playAllBtn = (Button) ((HBox) currentPlaylistContent.getChildren().get(1)).getChildren().get(0);
                loadPlaylistSongs(selected.id, list, countLabel, playAllBtn);
            }

            // 2. Nếu đang ở trang tổng hợp playlist (showMyPlaylistPage)
            else if (currentPage instanceof VBox page && page.getChildren().size() > 0) {
                Node firstChild = page.getChildren().get(0);
                if (firstChild instanceof Label label && "Playlist của bạn".equals(label.getText())) {
                    // Tìm songList và songHeader
                    VBox songSection = (VBox) page.getChildren().get(page.getChildren().size() - 1);
                    if (songSection.isVisible()) {
                        Label songHeader = (Label) songSection.getChildren().get(0);
                        ListView<SongChartItem> songList = (ListView<SongChartItem>) songSection.getChildren().get(1);

                        // Kiểm tra xem playlist đang mở có phải là cái vừa thêm không
                        String headerText = songHeader.getText();
                        if (headerText.startsWith(selected.title + " •")) {
                            ObservableList<SongChartItem> songs = playlistService.getSongsInPlaylist(selected.id);
                            songList.setItems(songs);
                            int count = playlistService.getSongCount(selected.id);
                            songHeader.setText(selected.title + " • " + count + " bài hát");
                        }
                    }
                }
            }

            // 3. Cập nhật số lượng trong "Của Tôi"
            if (mainContent.getContent() instanceof VBox myMusicPage
                    && myMusicPage.getChildren().size() > 0
                    && myMusicPage.getChildren().get(0) instanceof Label lbl
                    && "Của Tôi".equals(lbl.getText())) {
                showMyMusic(); // Cập nhật số bài trong playlist
            }
        });
    }
    private void playMyPlaylist(int playlistId) {
        String sql = """
        SELECT s.title, a.name
        FROM playlist_songs ps
        JOIN songs s ON ps.song_id = s.song_id
        LEFT JOIN artists a ON s.artist_id = a.artist_id
        WHERE ps.playlist_id = ?
        ORDER BY ps.position
        """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            ResultSet rs = ps.executeQuery();
            currentPlaylist.clear();
            originalPlaylist.clear();
            while (rs.next()) {
                String item = rs.getString("title") + " - " + (rs.getString("name") != null ? rs.getString("name") : "Unknown");
                currentPlaylist.add(item);
                originalPlaylist.add(item);
            }
            if (!currentPlaylist.isEmpty()) {
                currentSongIndex = 0;
                playCurrentSong();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    // === THAY ĐỔI TRONG initialize() ===
    @FXML
    private void initialize() {
        instance = this;
        User user = App.getCurrentUser();
        if (user != null) {
            greetingLabel.setText(getGreeting() + ", " + user.getFullName() + "!");

            // TỰ ĐỘNG TẠO PLAYLIST "Playlist của bạn"
            int myPlaylistId = ensureMyPlaylistExists();
            if (myPlaylistId != -1) {
                myPlaylistBtn.setOnAction(e -> showMyPlaylistPage(myPlaylistId));
            }
        }

        // === SIDEBAR NAVIGATION ===
        exploreBtn.setOnAction(e -> showHome());
        forYouBtn.setOnAction(e -> showForYou());
        myMusicBtn.setOnAction(e -> showMyMusic());
        favoriteNavBtn.setOnAction(e -> showFavorites());
        recentNavBtn.setOnAction(e -> showRecent());

        // === LISTVIEW CELL FACTORY ===
        top50List.setCellFactory(HomeUserController::chartCellFactory);
        vietList.setCellFactory(HomeUserController::chartCellFactory);
        remixList.setCellFactory(HomeUserController::chartCellFactory);

        // === LISTVIEW CLICK ===
        top50List.setOnMouseClicked(e -> playSongFromChartList(top50List));
        vietList.setOnMouseClicked(e -> playSongFromChartList(vietList));
        remixList.setOnMouseClicked(e -> playSongFromChartList(remixList));

        // === PLAYER BUTTONS ===
        playPauseBtn.setOnAction(e -> togglePlayPause());
        shuffleBtn.setOnAction(e -> toggleShuffle());
        prevBtn.setOnAction(e -> playPrevious());
        nextBtn.setOnAction(e -> playNext());
        repeatBtn.setOnAction(e -> toggleRepeat());
        likeBtn.setOnAction(e -> toggleFavorite());
        lyricsBtn.setOnAction(e -> openLyrics());
        setupMediaPlayer();

        // === NÚT TẠO PLAYLIST ===
        Platform.runLater(() -> {
            Button createPlaylistBtn = (Button) mainContent.getScene().lookup("#createPlaylistBtn");
            if (createPlaylistBtn != null) {
                createPlaylistBtn.setOnAction(e -> showCreatePlaylistDialog());
            }
        });


        // === NÚT THÊM VÀO PLAYLIST CỦA BẠN ===
        if (addToPlaylistBtn != null) {
            addToPlaylistBtn.setOnAction(e -> addToMyPlaylist());
        }

        // === SỬA LỖI FOCUS VÀO SEARCH KHI ĐĂNG NHẬP ===
        searchField.setFocusTraversable(false);
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            String keyword = newText.trim();
            if (keyword.isEmpty()) {
                showHome();
            } else {
                showSearchResults(keyword);
            }
        });

        loadGenresFromDB();
        showHome();
        Platform.runLater(this::updateAvatarDisplay);
        setupAvatarMenu();


        // Trong initialize() – sau khi khai báo volumeSlider
        volumeSlider.setValue(70); // Mặc định 70%

        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double percent = newVal.doubleValue(); // 0.0 → 100.0

            // CẬP NHẬT ÂM LƯỢNG
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(percent / 100.0);
            }

            // CSS INLINE: ĐỔ MÀU XANH TỪ TRÁI → PHẢI
            String filledTrack = String.format(
                    "-fx-background-color: linear-gradient(to right, " +
                            "#1db954 0%%, #1db954 %.2f%%, " +    // Phần xanh
                            "#30363d %.2f%%, #30363d 100%%); " + // Phần xám
                            "-fx-background-radius: 10; " +
                            "-fx-pref-height: 6;",
                    percent, percent
            );

            // Áp dụng cho thanh nền (track)
            volumeSlider.lookup(".track").setStyle(filledTrack);

            // NÚT KÉO (thumb) – inline đẹp
            volumeSlider.lookup(".thumb").setStyle(
                    "-fx-background-color: #1db954; " +
                            "-fx-background-radius: 50; " +
                            "-fx-pref-width: 14; -fx-pref-height: 14; " +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 1);"
            );
        });

// KHỞI TẠO BAN ĐẦU
        Platform.runLater(() -> {
            volumeSlider.lookup(".track").setStyle(
                    "-fx-background-color: #30363d; -fx-background-radius: 10; -fx-pref-height: 6;"
            );
            volumeSlider.lookup(".thumb").setStyle(
                    "-fx-background-color: #1db954; " +
                            "-fx-background-radius: 50; " +
                            "-fx-pref-width: 14; -fx-pref-height: 14; " +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 1);"
            );
        });



    }

    private void showSearchResults(String keyword) {
        if (searchTask != null && !searchTask.isDone()) {
            searchTask.cancel();
        }
        searchTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                Thread.sleep(300);
                if (isCancelled()) return null;
                Platform.runLater(() -> {
                    VBox searchPage = new VBox(20);
                    searchPage.getStyleClass().add("p-5");
                    Label title = new Label("Kết quả tìm kiếm cho \"" + keyword + "\"");
                    title.getStyleClass().add("section-header");
                    HBox tabBar = new HBox(20);
                    tabBar.getStyleClass().add("tab-bar");
                    Label allTab = new Label("Tất cả");
                    Label songTab = new Label("Bài hát");
                    allTab.getStyleClass().addAll("tab", "active");
                    songTab.getStyleClass().add("tab");
                    tabBar.getChildren().addAll(allTab, songTab);
                    VBox songSection = new VBox(10);
                    Label songHeader = new Label("Bài hát");
                    songHeader.getStyleClass().add("section-subheader");
                    ListView<SongChartItem> songList = new ListView<>();
                    songList.getStyleClass().add("chart-list");
                    songList.setPrefHeight(300);
                    // SỬA DÒNG NÀY
                    songList.setCellFactory(lv -> chartCellFactory(lv));
                    songList.setOnMouseClicked(e -> playSongFromChartList(songList));
                    loadSearchSongs(keyword, songList);
                    songSection.getChildren().addAll(songHeader, songList);
                    searchPage.getChildren().addAll(title, tabBar, songSection);
                    mainContent.setContent(searchPage);
                });
                return null;
            }
        };
        new Thread(searchTask).start();
    }





    private void showAddToPlaylistDialog() {
        if (currentSongTitle.getText().equals("Chọn 1 bài để phát")) return;
        String currentSong = currentSongTitle.getText();
        int songId = getSongIdFromTitle(currentSong);
        if (songId == -1) return;

        // Lấy danh sách playlist
        List<PlaylistInfo> userPlaylists = new ArrayList<>();
        String sql = "SELECT playlist_id, title FROM user_playlists WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, App.getCurrentUser().getUserId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                userPlaylists.add(new PlaylistInfo(rs.getInt("playlist_id"), rs.getString("title")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }

        if (userPlaylists.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thông báo");
            alert.setHeaderText(null);
            alert.setContentText("Bạn chưa có playlist nào. Vui lòng tạo playlist trước!");
            alert.showAndWait();
            return;
        }

        // Dùng ChoiceDialog với String
        ChoiceDialog<String> dialog = new ChoiceDialog<>();
        dialog.getItems().addAll(userPlaylists.stream().map(p -> p.title).toList());
        if (!dialog.getItems().isEmpty()) {
            dialog.setSelectedItem(dialog.getItems().get(0));
        }
        dialog.setTitle("Thêm vào playlist");
        dialog.setHeaderText("Chọn playlist để thêm:");
        dialog.setContentText("Playlist:");

        dialog.showAndWait().ifPresent(selectedTitle -> {
            PlaylistInfo selected = userPlaylists.stream()
                    .filter(p -> p.title.equals(selectedTitle))
                    .findFirst()
                    .orElse(null);
            // ... trong dialog.showAndWait().ifPresent(...)
            if (selected != null) {
                addSongToPlaylist(songId, selected.id);
                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setTitle("Thành công");
                success.setHeaderText(null);
                success.setContentText("Đã thêm \"" + currentSong + "\" vào playlist \"" + selected.title + "\"");
                success.showAndWait();

                // === REFRESH PLAYLIST ĐANG XEM ===
                if (currentPlaylistId == selected.id) {
                    showPlaylistPage(selected.id, selected.title); // REFRESH TOÀN BỘ
                }
            }
        });
    }

    private void addSongToPlaylist(int songId, int playlistId) {
        String sql = "INSERT INTO playlist_songs (playlist_id, song_id, position) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE position = VALUES(position)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            ps.setInt(2, songId);
            ps.setInt(3, getNextPosition(playlistId));
            ps.executeUpdate();

            // === RELOAD UI: 2 TRƯỜNG HỢP ===
            Platform.runLater(() -> {
                // 1. Nếu đang mở chi tiết playlist (dùng currentPlaylistContent)
                if (currentPlaylistId == playlistId && currentPlaylistContent != null) {
                    ListView<SongChartItem> list = (ListView<SongChartItem>) currentPlaylistContent.getChildren().get(2);
                    Label countLabel = (Label) ((VBox) ((HBox) currentPlaylistContent.getChildren().get(0)).getChildren().get(1)).getChildren().get(1);
                    Button playAllBtn = (Button) ((HBox) currentPlaylistContent.getChildren().get(1)).getChildren().get(0);
                    loadPlaylistSongs(playlistId, list, countLabel, playAllBtn);
                }

                // 2. Nếu đang ở trang "Playlist của bạn" (showMyPlaylistPage)
                if (mainContent.getContent() instanceof VBox page
                        && page.getChildren().size() > 0
                        && page.getChildren().get(0) instanceof Label label
                        && "Playlist của bạn".equals(label.getText())) {

                    // Tìm songList và songHeader
                    VBox songSection = (VBox) page.getChildren().get(3);
                    if (songSection.isVisible()) {
                        Label songHeader = (Label) songSection.getChildren().get(0);
                        ListView<SongChartItem> songList = (ListView<SongChartItem>) songSection.getChildren().get(1);

                        // Lấy tên playlist hiện tại từ header
                        String currentPlaylistName = songHeader.getText().split(" • ")[0];

                        // Kiểm tra xem playlist đang xem có phải là playlist vừa thêm không
//                        String sqlCheck = "SELECT title FROM user_playlists WHERE playlist_id = ?";
//                        try (PreparedStatement ps2 = conn.prepareStatement(sqlCheck)) {
//                            ps2.setInt(1, playlistId);
//                            ResultSet rs = ps2.executeQuery();
//                            if (rs.next, rs.next() && currentPlaylistName.equals(rs.getString("title"))) {
//                                // Reload danh sách bài hát
//                                ObservableList<SongChartItem> songs = playlistService.getSongsInPlaylist(playlistId);
//                                songList.setItems(songs);
//                                int count = playlistService.getSongCount(playlistId);
//                                songHeader.setText(currentPlaylistName + " • " + count + " bài hát");
//                            }
//                        }
                    }
                }
            });

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private int getNextPosition(int playlistId) {
        String sql = "SELECT COALESCE(MAX(position), 0) + 1 FROM playlist_songs WHERE playlist_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 1;
    }


    private void showFavorites() {
        setActiveNav(favoriteNavBtn);
        favoriteContent = createFavoritePage(); // TẢI LẠI MỖI LẦN
        mainContent.setContent(favoriteContent);
        favoriteContent.setVisible(true);
        homeContent.setVisible(false);
    }

    private void showRecent() {
        setActiveNav(recentNavBtn);
        recentContent = createRecentPage(); // TẢI LẠI MỖI LẦN
        mainContent.setContent(recentContent);
        recentContent.setVisible(true);
        homeContent.setVisible(false);
    }

    private VBox createRecentPage() {
        VBox page = new VBox(25);
        page.setAlignment(Pos.CENTER);
        page.getStyleClass().add("p-5");
        page.setStyle("-fx-background: linear-gradient(to bottom, #0f0f0f, #1a1a1a);");

        // === HEADER: ẢNH TRÁI + TIÊU ĐỀ PHẢI (KHÔNG NỀN) ===
        HBox headerBox = new HBox(25);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setMaxWidth(800);
        headerBox.setPadding(new Insets(0, 0, 20, 0)); // Chỉ padding dưới

        // --- ẢNH AVATAR BÊN TRÁI ---
        StackPane avatarContainer = new StackPane();
        avatarContainer.setPrefSize(90, 90);
        avatarContainer.setStyle(
                "-fx-background-color: #2a2a2a; " +
                        "-fx-background-radius: 45; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 3);"
        );

        ImageView avatarImg = new ImageView();
        avatarImg.setFitWidth(110);
        avatarImg.setFitHeight(110);
        avatarImg.setPreserveRatio(true);
        avatarImg.setSmooth(true);
        avatarImg.setStyle("-fx-background-radius: 40;");

        User user = App.getCurrentUser();
        if (user != null && user.getAvatar() != null && !user.getAvatar().equals("/images/default_avatar.png")) {
            String path = DBConnection.getSongFilePath(user.getAvatar());
            if (path != null) {
                avatarImg.setImage(new Image(path, 80, 80, true, true));
            }
        }
        avatarContainer.getChildren().add(avatarImg);

        // --- TIÊU ĐỀ BÊN PHẢI ---
        Label title = new Label("Nghe gần đây");
        title.setStyle(
                "-fx-font-size: 36; " +
                        "-fx-font-weight: 800; " +
                        "-fx-text-fill: #ffffff;"
        );
        title.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(title, Priority.ALWAYS); // Chiếm hết không gian

        headerBox.getChildren().addAll(avatarContainer, title);

        // === DANH SÁCH BÀI HÁT ===
        ListView<SongChartItem> fullRecentList = new ListView<>();
        fullRecentList.setPrefHeight(600);
        fullRecentList.setMaxWidth(900);
        fullRecentList.getStyleClass().add("chart-list");
        fullRecentList.setCellFactory(HomeUserController::chartCellFactory);
        loadFullRecent(App.getCurrentUser().getUserId(), fullRecentList);
        fullRecentList.setOnMouseClicked(e -> playSongFromChartList(fullRecentList));

        // === THÊM VÀO PAGE ===
        page.getChildren().addAll(headerBox, fullRecentList);
        return page;
    }

    private void loadFullRecent(int userId, ListView<SongChartItem> list) {
        String sql = """
    SELECT 
        s.song_id,
        s.title, 
        a.name AS artist_name, 
        s.duration,
        s.cover_image,
        uh.played_at
    FROM user_history uh
    JOIN songs s ON uh.song_id = s.song_id
    LEFT JOIN artists a ON s.artist_id = a.artist_id
    WHERE uh.user_id = ?
      AND uh.played_at = (
          SELECT MAX(played_at)
          FROM user_history uh2
          WHERE uh2.user_id = uh.user_id
            AND uh2.song_id = uh.song_id
      )
    ORDER BY uh.played_at DESC
    """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            ObservableList<SongChartItem> items = FXCollections.observableArrayList();
            int rank = 1;
            while (rs.next()) {
                items.add(new SongChartItem(
                        rank++,
                        rs.getString("title"),
                        rs.getString("artist_name") != null ? rs.getString("artist_name") : "Unknown",
                        rs.getInt("duration"),
                        rs.getString("cover_image"),
                        rs.getInt("song_id")
                ));
            }
            list.setItems(items);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void setActiveNav(Button activeBtn) {
        List<Button> navBtns = List.of(exploreBtn, forYouBtn, myMusicBtn, favoriteNavBtn, recentNavBtn);
        for (Button btn : navBtns) {
            if (btn != null) {
                btn.getStyleClass().remove("active");
                if (btn == activeBtn) btn.getStyleClass().add("active");
            }
        }
    }

    // === TẠO TRANG YÊU THÍCH ===
    private VBox createFavoritePage() {
        VBox page = new VBox(30);
        page.setAlignment(Pos.CENTER);
        page.getStyleClass().add("p-5");
        page.setStyle("-fx-background: linear-gradient(to bottom, #0f0f0f, #1a1a1a);");

        // === HEADER: ẢNH TRÁI + THÔNG TIN PHẢI ===
        HBox headerBox = new HBox(25);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setMaxWidth(800);

        // --- ẢNH AVATAR BÊN TRÁI ---
        StackPane avatarContainer = new StackPane();
        avatarContainer.setPrefSize(120, 120);
        avatarContainer.setStyle(
                "-fx-background-color: #2a2a2a; " +
                        "-fx-background-radius: 60; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 12, 0, 0, 4);"
        );

        ImageView avatarImg = new ImageView();
        avatarImg.setFitWidth(110);
        avatarImg.setFitHeight(110);
        avatarImg.setPreserveRatio(true);
        avatarImg.setSmooth(true);
        avatarImg.setStyle("-fx-background-radius: 55;");

        User user = App.getCurrentUser();
        if (user != null && user.getAvatar() != null && !user.getAvatar().equals("/images/default_avatar.png")) {
            String path = DBConnection.getSongFilePath(user.getAvatar());
            if (path != null) {
                avatarImg.setImage(new Image(path, 110, 110, true, true));
            }
        }
        avatarContainer.getChildren().add(avatarImg);

        // --- THÔNG TIN BÊN PHẢI ---
        VBox infoBox = new VBox(10);
        infoBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(infoBox, Priority.ALWAYS);

        Label title = new Label("Yêu thích của " + (user != null ? user.getFullName() : "Bạn"));
        title.setStyle(
                "-fx-font-size: 32; " +
                        "-fx-font-weight: 800; " +
                        "-fx-text-fill: #ffffff; " +
                        "-fx-padding: 0 0 8 0;"
        );

        Label countLabel = new Label(getFavoriteCount() + " bài hát yêu thích");
        countLabel.setStyle(
                "-fx-font-size: 16; " +
                        "-fx-font-weight: 600; " +
                        "-fx-text-fill: #8b949e;"
        );

        infoBox.getChildren().addAll(title, countLabel);

        headerBox.getChildren().addAll(avatarContainer, infoBox);

        // === DANH SÁCH BÀI HÁT ===
        ListView<SongChartItem> fullFavList = new ListView<>();
        fullFavList.setPrefHeight(600);
        fullFavList.setMaxWidth(900);
        fullFavList.getStyleClass().add("chart-list");
        fullFavList.setCellFactory(HomeUserController::chartCellFactory);
        loadFullFavorites(App.getCurrentUser().getUserId(), fullFavList);
        fullFavList.setOnMouseClicked(e -> playSongFromChartList(fullFavList));

        // === THÊM VÀO PAGE ===
        page.getChildren().addAll(headerBox, fullFavList);
        return page;
    }

    private void loadFullFavorites(int userId, ListView<SongChartItem> list) {
        String sql = """
    SELECT 
        s.song_id,
        s.title, 
        a.name AS artist_name, 
        s.duration,
        s.cover_image
    FROM user_favorites uf
    JOIN songs s ON uf.song_id = s.song_id
    LEFT JOIN artists a ON s.artist_id = a.artist_id
    WHERE uf.user_id = ?
    ORDER BY uf.added_at DESC
    """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            ObservableList<SongChartItem> items = FXCollections.observableArrayList();
            int rank = 1;
            while (rs.next()) {
                items.add(new SongChartItem(
                        rank++,
                        rs.getString("title"),
                        rs.getString("artist_name") != null ? rs.getString("artist_name") : "Unknown",
                        rs.getInt("duration"),
                        rs.getString("cover_image"),
                        rs.getInt("song_id")
                ));
            }
            list.setItems(items);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    // === PLAYER LOGIC (giữ nguyên) ===
    private void setupMediaPlayer() {
        volumeSlider.setValue(70);
        volumeSlider.valueProperty().addListener((obs, old, newVal) -> {
            if (mediaPlayer != null) mediaPlayer.setVolume(newVal.doubleValue() / 100.0);
        });
        progressSlider.setOnMousePressed(e -> seek());
        progressSlider.setOnMouseDragged(e -> seek());
    }

    private void seek() {
        if (mediaPlayer != null) {
            mediaPlayer.seek(Duration.seconds(progressSlider.getValue()));
        }
    }



    public void refreshLyricsIfOpen(String songTitle, String coverPath) {
        if (lyricsInclude != null && lyricsInclude.isVisible()) {
            LyricsController lyricsCtrl = (LyricsController) lyricsInclude.getUserData();
            if (lyricsCtrl != null) {
                String currentTitle = lyricsCtrl.getLyricsTitle().getText();
                if (currentTitle.equals(songTitle)) {
                    Platform.runLater(() -> {
                        String imagePath = DBConnection.getSongFilePath(coverPath);
                        if (imagePath != null) {
                            Image coverImage = new Image(imagePath);
                            lyricsCtrl.getLyricsCover().setImage(coverImage);
                            ImageView playerCover = (ImageView) lyricsInclude.lookup("#playerCover");
                            if (playerCover != null) {
                                playerCover.setImage(coverImage);
                            }
                        }
                    });
                }
            }
        }
    }

    // === PHƯƠNG THỨC CÔNG KHAI ĐỂ CẬP NHẬT ẢNH TỪ NGOÀI ===
    public void updatePlayerCoverIfSongMatches(String songTitle, String coverPath) {
        if (currentSongTitle.getText().equals(songTitle)) {
            ImageView playerCover = (ImageView) homePane.lookup("#playerCover");
            if (playerCover != null) {
                if (coverPath != null && !coverPath.trim().isEmpty()) {
                    String imagePath = DBConnection.getSongFilePath(coverPath);
                    if (imagePath != null) {
                        playerCover.setImage(new Image(imagePath));
                    }
                } else {
                    playerCover.setImage(null);
                }
            }
        }
    }

    private void playCurrentSong() {
        if (currentSongIndex < 0 || currentSongIndex >= currentPlaylist.size()) return;
        String selected = currentPlaylist.get(currentSongIndex);
        String title = extractTitle(selected);
        String artist = extractArtist(selected);

        if (!artist.equals("Unknown")) {
            ensureArtistExists(artist);
        }

        currentSongTitle.setText(title);
        currentSongArtist.setText(artist);

        String filePath = getFilePathFromTitle(title);
        String cover = getCoverFromTitle(title);

        ImageView playerCover = (ImageView) homePane.lookup("#playerCover");
        if (playerCover != null) {
            if (cover != null && !cover.trim().isEmpty()) {
                String imagePath = DBConnection.getSongFilePath(cover);
                if (imagePath != null) {
                    playerCover.setImage(new Image(imagePath));
                }
            } else {
                playerCover.setImage(null);
            }
        }

        if (filePath != null) {
            playMusic(filePath);
            saveToHistory(title);
            updateLikeButtonState(title);

            // REALTIME: CẬP NHẬT "NGHE GẦN ĐÂY" TRONG "CỦA TÔI"
            Platform.runLater(() -> {
                if (mainContent.getContent() instanceof VBox) {
                    VBox currentPage = (VBox) mainContent.getContent();
                    if (currentPage.getChildren().size() > 0 && currentPage.getChildren().get(0) instanceof Label) {
                        Label firstLabel = (Label) currentPage.getChildren().get(0);
                        if ("Của Tôi".equals(firstLabel.getText())) {
                            showMyMusic(); // SỐ "NGHE GẦN ĐÂY" TĂNG NGAY
                        }
                    }
                }
            });

        } else {
            currentSongTitle.setText("Không tìm thấy: " + title);
        }
    }

    private void playMusic(String dbPath) {
        String url = DBConnection.getSongFilePath(dbPath);
        if (url == null) {
            currentSongTitle.setText("File không tồn tại");
            return;
        }

        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }

        Media media = new Media(url);
        mediaPlayer = new MediaPlayer(media);
        // SAU DÒNG mediaPlayer = new MediaPlayer(media);
        homePane.setUserData(mediaPlayer); // LƯU mediaPlayer
        mediaPlayer.setAutoPlay(true);
        isPlaying = true;
        playPauseBtn.setText("⏸");

        mediaPlayer.setOnReady(() -> {
            totalTime.setText(formatDuration(media.getDuration()));
            progressSlider.setMax(media.getDuration().toSeconds());
        });

        mediaPlayer.currentTimeProperty().addListener((obs, old, newTime) -> {
            if (!progressSlider.isValueChanging()) {
                progressSlider.setValue(newTime.toSeconds());
                currentTime.setText(formatDuration(newTime));
            }
        });

        mediaPlayer.setOnEndOfMedia(() -> {
            if (isRepeat) {
                mediaPlayer.seek(Duration.ZERO);
                mediaPlayer.play();
            } else {
                playNext();
            }
        });
    }

    // === 5 NÚT GIỮA ===
    public void togglePlayPause() {
        if (mediaPlayer != null) {
            if (isPlaying) {
                mediaPlayer.pause();
                playPauseBtn.setText(" ▶ ");
            } else {
                mediaPlayer.play();
                playPauseBtn.setText("⏸");
            }
            isPlaying = !isPlaying;
        }
    }

    private void toggleShuffle() {
        if (currentPlaylist.isEmpty()) {
            return; // Dừng lại nếu không có bài
        }
        isShuffle = !isShuffle;
        // DÙNG CSS INLINE THAY CHO styleClass
        if (isShuffle) {
            shuffleBtn.setStyle(
                    "-fx-background-color: #1db954; " +           // Xanh Spotify
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-background-radius: 50; " +
                            "-fx-padding: 8 12; " +
                            "-fx-effect: dropshadow(gaussian, #1db954, 10, 0.4, 0, 0); " + // Bóng xanh
                            "-fx-cursor: hand;"
            );
        } else {
            shuffleBtn.setStyle(
                    "-fx-background-color: transparent; " +
                            "-fx-text-fill: #8b949e; " +                  // Xám
                            "-fx-border-color: #8b949e; " +
                            "-fx-border-width: 1.5; " +
                            "-fx-border-radius: 50; " +
                            "-fx-padding: 8 12; " +
                            "-fx-cursor: hand;"
            );
        }

        if (isShuffle && currentSongIndex >= 0) {
            List<String> shuffled = new ArrayList<>(currentPlaylist);
            String current = shuffled.get(currentSongIndex);
            shuffled.remove(currentSongIndex);
            Collections.shuffle(shuffled);
            shuffled.add(0, current);
            currentPlaylist.clear();
            currentPlaylist.addAll(shuffled);
            currentSongIndex = 0;
        } else {
            currentPlaylist.clear();
            currentPlaylist.addAll(originalPlaylist);
            currentSongIndex = originalPlaylist.indexOf(currentPlaylist.get(0));
        }
    }

    private void playNext() {
        if (currentPlaylist.isEmpty()) return;

        // Nếu đang ở bài cuối → quay lại bài đầu (nếu không repeat)
        if (currentSongIndex >= currentPlaylist.size() - 1) {
            if (isRepeat) {
                currentSongIndex = 0;
            } else {
                // TỰ ĐỘNG PHÁT LẠI TỪ ĐẦU PLAYLIST
                currentSongIndex = 0;
            }
        } else {
            currentSongIndex++;
        }
        playCurrentSong();
    }

    private void playPrevious() {
        if (currentPlaylist.isEmpty()) return;
        if (currentSongIndex > 0) {
            currentSongIndex--;
        } else if (isRepeat) {
            currentSongIndex = currentPlaylist.size() - 1;
        } else {
            return;
        }
        playCurrentSong();

    }



    private void toggleRepeat() {
        isRepeat = !isRepeat;
// DÙNG CSS INLINE THAY CHO styleClass
        if (isRepeat) {
            repeatBtn.setStyle(
                    "-fx-background-color: #1db954; " +           // Xanh Spotify
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-background-radius: 50; " +
                            "-fx-padding: 8 12; " +
                            "-fx-effect: dropshadow(gaussian, #1db954, 10, 0.4, 0, 0); " + // Bóng xanh
                            "-fx-cursor: hand;"
            );
        } else {
            repeatBtn.setStyle(
                    "-fx-background-color: transparent; " +
                            "-fx-text-fill: #8b949e; " +                  // Xám
                            "-fx-border-color: #8b949e; " +
                            "-fx-border-width: 1.5; " +
                            "-fx-border-radius: 50; " +
                            "-fx-padding: 8 12; " +
                            "-fx-cursor: hand;"
            );
        }
    }

    // === NÚT YÊU THÍCH ===
    private void toggleFavorite() {
        if (currentSongTitle.getText().equals("Chọn 1 bài để phát")) return;
        String title = currentSongTitle.getText();
        User user = App.getCurrentUser();
        if (user == null) return;

        int songId = getSongIdFromTitle(title);
        if (songId == -1) return;

        boolean isCurrentlyFavorite = isSongFavorite(user.getUserId(), songId);

        if (isCurrentlyFavorite) {
            removeFromFavorites(user.getUserId(), songId);
            likeBtn.setText("❤"); // trái tim rỗng
            likeBtn.setStyle("-fx-background-color: transparent;    \n" +
                    "-fx-font-size: 12px; \n" +
                    "-fx-text-fill: white; \n" +
                    "-fx-border-color: white;\n" +
                    "-fx-background-radius: 10;\n" +
                    "-fx-border-radius: 10;");
        } else {
            addToFavorites(user.getUserId(), songId);
            likeBtn.setText("❤"); // trái tim đầy màu đỏ
            likeBtn.setStyle("-fx-background-color: red;    \n" +
                    "-fx-font-size: 12px; \n" +
                    "-fx-text-fill: white; \n" +
                    "-fx-border-color: transparent;\n" +
                    "-fx-background-radius: 10;\n" +
                    "-fx-border-radius: 10;");
        }

        // REALTIME: CẬP NHẬT "CỦA TÔI" + TRANG YÊU THÍCH
        Platform.runLater(() -> {
            if (mainContent.getContent() instanceof VBox) {
                VBox currentPage = (VBox) mainContent.getContent();
                if (currentPage.getChildren().size() > 0 && currentPage.getChildren().get(0) instanceof Label) {
                    Label firstLabel = (Label) currentPage.getChildren().get(0);
                    if ("Của Tôi".equals(firstLabel.getText())) {
                        showMyMusic(); // SỐ YÊU THÍCH TĂNG/GIẢM NGAY
                    }
                }
            }
            if (mainContent.getContent() == favoriteContent) {
                showFavorites(); // Cập nhật danh sách yêu thích
            }
        });
    }

    // === BIẾN TOÀN CỤC ĐỂ LƯU LABEL CHỮ CÁI ĐẦU ===
    // === BIẾN TOÀN CỤC ĐỂ LƯU LABEL CHỮ CÁI ĐẦU ===
    private Label avatarInitialLabel = null;

    private void updateAvatarDisplay() {
        User user = App.getCurrentUser();
        if (user == null) return;
        String avatarPath = user.getAvatar();

        // XÓA LABEL CŨ
        if (avatarInitialLabel != null && avatarInitialLabel.getParent() != null) {
            avatarContainer.getChildren().remove(avatarInitialLabel);
        }

        avatarRect.setStyle(null);

        if (avatarPath != null && !avatarPath.equals("/images/default_avatar.png")) {
            try {
                String url = DBConnection.getSongFilePath(avatarPath);
                if (url != null) {
                    Image img = new Image(url, 32, 32, true, true);
                    if (!img.isError()) {
                        avatarRect.setStyle(
                                "-fx-fill: url('" + url + "'); " +
                                        "-fx-background-size: cover; " +
                                        "-fx-background-radius: 16; " +
                                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 5, 0, 0, 2);"
                        );
                        return;
                    }
                }
            } catch (Exception ignored) {}
        }

        // HIỂN THỊ CHỮ CÁI ĐẦU
        String fullName = user.getFullName();
        String initial = fullName != null && !fullName.trim().isEmpty()
                ? fullName.trim().substring(0, 1).toUpperCase()
                : "U";

        avatarRect.setStyle(
                "-fx-fill: linear-gradient(to bottom right, #667eea, #764ba2); " +
                        "-fx-background-radius: 16; " +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 5, 0, 0, 2);"
        );

        avatarInitialLabel = new Label(initial);
        avatarInitialLabel.setStyle(
                "-fx-font-size: 14; " +
                        "-fx-font-weight: bold; " +
                        "-fx-text-fill: white;"
        );
        avatarContainer.getChildren().add(avatarInitialLabel);
    }

    private void updateLikeButtonState(String title) {
        User user = App.getCurrentUser();
        if (user == null) return;

        int songId = getSongIdFromTitle(title);
        if (songId == -1) return;

        if (isSongFavorite(user.getUserId(), songId)) {
            likeBtn.setText("❤");
            likeBtn.setStyle("-fx-background-color: red;    \n" +
                    "-fx-font-size: 12px; \n" +
                    "-fx-text-fill: white; \n" +
                    "-fx-border-color: transparent;\n" +
                    "-fx-background-radius: 10;\n" +
                    "-fx-border-radius: 10;");
        } else {
            likeBtn.setText("❤");
            likeBtn.setStyle("-fx-background-color: transparent;    \n" +
                    "-fx-font-size: 12px; \n" +
                    "-fx-text-fill: white; \n" +
                    "-fx-border-color: white;\n" +
                    "-fx-background-radius: 10;\n" +
                    "-fx-border-radius: 10;");
        }
    }

    // === HELPER METHODS ===
    private String extractTitle(String item) {
        if (item.matches("\\d+\\. .*")) {
            return item.replaceFirst("^\\d+\\.\\s*", "").split(" - ", 2)[0];
        }
        return item.split(" - ", 2)[0];
    }

    private String extractArtist(String item) {
        String[] parts = item.split(" - ", 2);
        return parts.length > 1 ? parts[1] : "";
    }

    private String getFilePathFromTitle(String title) {
        String sql = "SELECT file_path FROM songs WHERE title = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("file_path");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private int getSongIdFromTitle(String title) {
        String sql = "SELECT song_id FROM songs WHERE title = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("song_id");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private boolean isSongFavorite(int userId, int songId) {
        String sql = "SELECT 1 FROM user_favorites WHERE user_id = ? AND song_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, songId);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void addToFavorites(int userId, int songId) {
        String sql = "INSERT INTO user_favorites (user_id, song_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, songId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void removeFromFavorites(int userId, int songId) {
        String sql = "DELETE FROM user_favorites WHERE user_id = ? AND song_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, songId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void saveToHistory(String title) {
        User user = App.getCurrentUser();
        if (user == null) return;

        String sql = """
        INSERT INTO user_history (user_id, song_id, played_at)
        SELECT ?, song_id, NOW() FROM songs WHERE title = ?
        ON DUPLICATE KEY UPDATE played_at = NOW()
        """;

        String updateCount = "UPDATE songs SET play_count = play_count + 1 WHERE title = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps1 = conn.prepareStatement(sql);
             PreparedStatement ps2 = conn.prepareStatement(updateCount)) {

            // 1. Lưu lịch sử
            ps1.setInt(1, user.getUserId());
            ps1.setString(2, title);
            ps1.executeUpdate();

            // 2. Tăng play_count
            ps2.setString(1, title);
            ps2.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private String formatDuration(Duration duration) {
        int minutes = (int) duration.toMinutes();
        int seconds = (int) (duration.toSeconds() % 60);
        return String.format("%02d:%02d", minutes, seconds);
    }

    private String getGreeting() {
        LocalTime time = LocalTime.now();
        int hour = time.getHour();
        if (hour < 12) return "Chào buổi sáng";
        if (hour < 18) return "Chào buổi chiều";
        return "Chào buổi tối";
    }

    private void loadUserData(int userId) {

        if (recentList != null) {
            loadRecentSongs(userId);
        }
    }


    private void loadRecentSongs(int userId) {
        String sql = """
    SELECT 
        s.song_id,
        s.title, 
        a.name AS artist_name, 
        s.duration,
        s.cover_image
    FROM user_history uh
    JOIN songs s ON uh.song_id = s.song_id
    LEFT JOIN artists a ON s.artist_id = a.artist_id
    WHERE uh.user_id = ?
    ORDER BY uh.played_at DESC
    LIMIT 10
    """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            ObservableList<SongChartItem> items = FXCollections.observableArrayList();
            int rank = 1;
            while (rs.next()) {
                items.add(new SongChartItem(
                        rank++,
                        rs.getString("title"),
                        rs.getString("artist_name") != null ? rs.getString("artist_name") : "Unknown",
                        rs.getInt("duration"),
                        rs.getString("cover_image"),
                        rs.getInt("song_id")
                ));
            }
            recentList.setItems(items);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void loadCharts() {
        loadChart("TOP50", top50List);
        loadChart("NHACVIET", vietList);
        loadChart("REMIX", remixList);
    }

    private void loadChart(String type, ListView<SongChartItem> list) {
        String sql;
        switch (type) {
            case "TOP50":
                sql = """
            SELECT 
                s.song_id,
                s.title, 
                a.name AS artist_name, 
                s.duration,
                s.cover_image
            FROM songs s
            LEFT JOIN artists a ON s.artist_id = a.artist_id
            WHERE s.is_active = TRUE
            ORDER BY s.play_count DESC
            LIMIT 5
            """;
                break;
            case "NHACVIET":
                sql = """
            SELECT 
                s.song_id,
                s.title, 
                a.name AS artist_name, 
                s.duration,
                s.cover_image
            FROM songs s
            LEFT JOIN artists a ON s.artist_id = a.artist_id
            JOIN genres g ON s.genre_id = g.genre_id
            WHERE s.is_active = TRUE AND g.name = 'Nhạc Việt'
            ORDER BY s.play_count DESC
            LIMIT 5
            """;
                break;
            case "REMIX":
                sql = """
            SELECT 
                s.song_id,
                s.title, 
                a.name AS artist_name, 
                s.duration,
                s.cover_image
            FROM songs s
            LEFT JOIN artists a ON s.artist_id = a.artist_id
            JOIN genres g ON s.genre_id = g.genre_id
            WHERE s.is_active = TRUE AND g.name = 'Remix'
            ORDER BY s.play_count DESC
            LIMIT 5
            """;
                break;
            default:
                return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ObservableList<SongChartItem> items = FXCollections.observableArrayList();
            int rank = 1;
            while (rs.next()) {
                items.add(new SongChartItem(
                        rank++,
                        rs.getString("title"),
                        rs.getString("artist_name") != null ? rs.getString("artist_name") : "Unknown",
                        rs.getInt("duration"),
                        rs.getString("cover_image"),
                        rs.getInt("song_id")
                ));
            }
            list.setItems(items);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private int ensureArtistExists(String artistName) {
        if (artistName == null || artistName.trim().isEmpty()) return -1;

        String selectSql = "SELECT artist_id FROM artists WHERE name = ?";
        String insertSql = "INSERT INTO artists (name) VALUES (?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement selectPs = conn.prepareStatement(selectSql)) {

            selectPs.setString(1, artistName);
            ResultSet rs = selectPs.executeQuery();
            if (rs.next()) {
                return rs.getInt("artist_id");
            }

            // Không tồn tại → thêm mới
            try (PreparedStatement insertPs = conn.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                insertPs.setString(1, artistName);
                insertPs.executeUpdate();
                ResultSet generatedKeys = insertPs.getGeneratedKeys();
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }


    private void openLyrics() {
        if (currentSongTitle.getText().equals("Chọn 1 bài để phát")) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/nhaccuatui/fxml/lyrics-view.fxml"));
            VBox lyricsRoot = loader.load();
            LyricsController lyricsController = loader.getController();

            lyricsInclude.setUserData(lyricsController);

            StackPane root = (StackPane) homePane.getParent();
            int index = root.getChildren().indexOf(lyricsInclude);
            if (index != -1) {
                root.getChildren().set(index, lyricsRoot);
            } else {
                root.getChildren().add(lyricsRoot);
            }
            lyricsInclude = lyricsRoot;
            homePane.setVisible(false);
            lyricsInclude.setVisible(true);

            // === CẬP NHẬT NGAY LẦN ĐẦU ===
            Platform.runLater(() -> {
                lyricsController.updatePlayerBinding();
                // GỌI CẬP NHẬT NGAY CHO BÀI ĐANG PHÁT
                String title = currentSongTitle.getText();
                if (!title.equals("Chọn 1 bài để phát")) {
                    String lyrics = getLyricsFromTitle(title);
                    String cover = getCoverFromTitle(title);
                    lyricsController.setSong(title, lyrics, cover);
                }
            });

        } catch (IOException e) {
            e.printStackTrace();
        }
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

    public void showHome() {
        setActiveNav(exploreBtn);
        searchField.clear();
        mainContent.setContent(homeContent);
        homeContent.setVisible(true);
        if (favoriteContent != null) favoriteContent.setVisible(false);

        Platform.runLater(() -> {
            loadCharts();           // CẬP NHẬT BXH
            loadGenresFromDB();     // CẬP NHẬT THỂ LOẠI
            loadUserPlaylists();
            loadTopArtists();
        });
    }

    public void refreshHome() {
        Platform.runLater(() -> {
            loadCharts(); // Cập nhật BXH
            loadGenresFromDB(); // Cập nhật thể loại
            loadUserPlaylists(); // Cập nhật playlist
            showHome(); // Hiển thị trang chủ + XÓA SEARCH

            // === TỰ ĐỘNG PHÁT LẠI SAU KHI REFRESH ===
            if (lastPlayedTitle != null && lastPlayedFilePath != null) {
                resumeLastSong();
            }

            // Cập nhật Lyrics nếu đang mở
            if (lyricsInclude != null && lyricsInclude.isVisible()) {
                LyricsController lyricsCtrl = (LyricsController) lyricsInclude.getUserData();
                if (lyricsCtrl != null) {
                    String title = currentSongTitle.getText();
                    if (!title.equals("Chọn 1 bài để phát")) {
                        String lyrics = getLyricsFromTitle(title);
                        String cover = getCoverFromTitle(title);
                        lyricsCtrl.setSong(title, lyrics, cover);
                    }
                }
            }

            // Cập nhật ảnh player
            String title = currentSongTitle.getText();
            if (!title.equals("Chọn 1 bài để phát")) {
                String cover = getCoverFromTitle(title);
                updatePlayerCoverIfSongMatches(title, cover);
            }
        });
    }

    @FXML
    private void showFullTop50() {
        showFullChart("Top 50 Bài Hát Thịnh Hành", """
        SELECT s.title, a.name, s.cover_image
        FROM songs s
        LEFT JOIN artists a ON s.artist_id = a.artist_id
        WHERE s.is_active = TRUE
        ORDER BY s.play_count DESC
        LIMIT 50
        """);
    }

    @FXML
    private void showFullViet() {
        showFullChart("Top 50 Nhạc Việt", """
        SELECT s.title, a.name, s.cover_image
        FROM songs s
        LEFT JOIN artists a ON s.artist_id = a.artist_id
        JOIN genres g ON s.genre_id = g.genre_id
        WHERE s.is_active = TRUE AND g.name = 'Nhạc Việt'
        ORDER BY s.play_count DESC
        LIMIT 50
        """);
    }

    @FXML
    private void showFullRemix() {
        showFullChart("Top 50 Remix", """
        SELECT s.title, a.name, s.cover_image
        FROM songs s
        LEFT JOIN artists a ON s.artist_id = a.artist_id
        JOIN genres g ON s.genre_id = g.genre_id
        WHERE s.is_active = TRUE AND g.name = 'Remix'
        ORDER BY s.play_count DESC
        LIMIT 50
        """);
    }

    private void showFullChart(String title, String sql) {
        setActiveNav(null);
        VBox page = new VBox(25);
        page.getStyleClass().add("p-5");

        // Header
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("section-header");
        Button playAllBtn = new Button("Phát tất cả");
        playAllBtn.getStyleClass().addAll("btn", "btn-success", "btn-lg");
        header.getChildren().addAll(titleLbl, new Region(), playAllBtn);
        HBox.setHgrow(header.getChildren().get(1), Priority.ALWAYS);

        // List
        ListView<SongChartItem> fullList = new ListView<>();
        fullList.getStyleClass().add("chart-list");
        fullList.setPrefHeight(700);
        fullList.setCellFactory(HomeUserController::chartCellFactory);
        fullList.setOnMouseClicked(e -> playSongFromChartList(fullList));

        // Load data
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ObservableList<SongChartItem> items = FXCollections.observableArrayList();
            int rank = 1;
            while (rs.next()) {
                items.add(new SongChartItem(
                        rank++,
                        rs.getString("title"),
                        rs.getString("name") != null ? rs.getString("name") : "Unknown",
                        rs.getInt("duration"),           // XANH
                        rs.getString("cover_image"),     // XANH
                        rs.getInt("song_id")             // XANH → DÙNG ĐỂ PLAY
                ));
            }
            fullList.setItems(items);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Phát tất cả
        playAllBtn.setOnAction(e -> {
            currentPlaylist.clear();
            originalPlaylist.clear();
            fullList.getItems().forEach(item ->
                    currentPlaylist.add(item.getTitle() + " - " + item.getArtist())
            );
            originalPlaylist.addAll(currentPlaylist);
            currentSongIndex = 0;
            playCurrentSong();
        });

        page.getChildren().addAll(header, fullList);
        mainContent.setContent(page);
        hideOtherContents();
    }

    @FXML private ScrollPane artistScrollPane;

    @FXML
    private void scrollArtistLeft() {
        if (artistScrollPane != null) {
            double current = artistScrollPane.getHvalue();
            artistScrollPane.setHvalue(Math.max(0, current - 0.35));
        }
    }

    @FXML
    private void scrollArtistRight() {
        if (artistScrollPane != null) {
            double current = artistScrollPane.getHvalue();
            artistScrollPane.setHvalue(Math.min(1, current + 0.35));
        }
    }
    @FXML
    private void showTopArtistsFull() {
        setActiveNav(null); // Tắt sidebar active

        VBox page = new VBox(30);
        page.getStyleClass().add("p-5");

        // Tiêu đề
        Label title = new Label("Tất Cả Nghệ Sĩ Thịnh Hành");
        title.getStyleClass().add("section-header");
        title.setStyle("-fx-font-size: 28; -fx-font-weight: 700; -fx-text-fill: #ffffff;");

        // Grid 5 cột
        GridPane grid = new GridPane();
        grid.setHgap(25);
        grid.setVgap(30);
        grid.setAlignment(Pos.CENTER);

        loadAllArtists(grid); // Tải tất cả nghệ sĩ

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        page.getChildren().addAll(title, scroll);
        mainContent.setContent(page);
        hideOtherContents();
    }
    private void loadAllArtists(GridPane grid) {
        String sql = """
        SELECT a.artist_id, a.name, a.avatar, COUNT(DISTINCT s.song_id) as song_count
        FROM artists a
        JOIN songs s ON a.artist_id = s.artist_id
        WHERE s.is_active = TRUE
        GROUP BY a.artist_id, a.name, a.avatar
        ORDER BY song_count DESC, a.name
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int col = 0, row = 0;
            while (rs.next()) {
                VBox card = createArtistCard(
                        rs.getInt("artist_id"),
                        rs.getString("name"),
                        rs.getString("avatar"),
                        rs.getInt("song_count")
                );
                grid.add(card, col, row);

                col++;
                if (col >= 5) { // 5 cột
                    col = 0;
                    row++;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



}