package com.example.nhaccuatui.controller;
import javax.sound.sampled.*;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import com.example.nhaccuatui.App;
import com.example.nhaccuatui.dao.*;
import com.example.nhaccuatui.model.*;
import com.example.nhaccuatui.service.DBConnection;
import com.example.nhaccuatui.util.PasswordHash;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

// Thêm import
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class AdminPanelController {

    // === FXML Fields ===
    @FXML private Label totalUsersLabel, totalSongsLabel, totalPlaysLabel;
    @FXML private PieChart pieChart;

    // Sidebar
    @FXML private Button dashboardBtn, songsBtn, usersBtn, artistsBtn, albumsBtn, genresBtn;
    @FXML private VBox dashboardPane, songsPane, usersPane, artistsPane, albumsPane, genresPane;

    // Songs
    @FXML private TextField songTitleField, durationField;
    @FXML private ComboBox<Artist> artistComboBox;
    @FXML private ComboBox<Album> albumComboBox;
    @FXML private ComboBox<Genre> genreComboBox;
    @FXML private TextArea lyricsArea;
    @FXML private Label songFileLabel, coverFileLabel;
    @FXML private ListView<Song> songListView;

    // Users
    @FXML private TextField newEmailField, newPassField, newNameField;
    @FXML private ListView<User> userListView;

    // Artists
    @FXML private TextField artistNameField, artistBioField;
    @FXML private ListView<Artist> artistListView;

    // Albums
    @FXML private TextField albumTitleField, albumYearField;
    @FXML private ComboBox<Artist> albumArtistComboBox;
    @FXML private ListView<Album> albumListView;

    // Genres
    @FXML private TextField genreNameField;
    @FXML private ListView<Genre> genreListView;

    // File chooser
    private File selectedSongFile, selectedCoverFile;
    private final FileChooser fileChooser = new FileChooser();

    // DAOs
    private final SongDAO songDAO = new SongDAO();
    private final ArtistDAO artistDAO = new ArtistDAO();
    private final AlbumDAO albumDAO = new AlbumDAO();
    private final GenreDAO genreDAO = new GenreDAO();
    private final UserDAO userDAO = new UserDAO();

    // Edit mode
    private Song editingSong;
    private Artist editingArtist;
    private Album editingAlbum;
    private Genre editingGenre;

    @FXML
    private void initialize() {
        setupSidebar();
        loadAllData();
        loadStats();
        loadPieChart();
        showDashboard();
    }

    private void setupSidebar() {
        dashboardBtn.setOnAction(e -> showDashboard());
        songsBtn.setOnAction(e -> showSongs());
        usersBtn.setOnAction(e -> showUsers());
        artistsBtn.setOnAction(e -> showArtists());
        albumsBtn.setOnAction(e -> showAlbums());
        genresBtn.setOnAction(e -> showGenres());
    }

    public void showDashboard() { setActive(dashboardBtn); hideAll(); dashboardPane.setVisible(true); }
    public void showSongs() { setActive(songsBtn); hideAll(); songsPane.setVisible(true); loadSongs(); }
    public void showUsers() { setActive(usersBtn); hideAll(); usersPane.setVisible(true); loadUsers(); }
    public void showArtists() { setActive(artistsBtn); hideAll(); artistsPane.setVisible(true); loadArtists(); }
    public void showAlbums() { setActive(albumsBtn); hideAll(); albumsPane.setVisible(true); loadAlbums(); }
    public void showGenres() { setActive(genresBtn); hideAll(); genresPane.setVisible(true); loadGenres(); }

    private void hideAll() {
        List.of(dashboardPane, songsPane, usersPane, artistsPane, albumsPane, genresPane)
                .forEach(p -> p.setVisible(false));
    }

    private File cropToSquare(File inputFile) throws IOException {
        BufferedImage original = ImageIO.read(inputFile);
        if (original == null) {
            throw new IOException("Không thể đọc ảnh: " + inputFile.getName());
        }

        // Kiểm tra kích thước tối thiểu
        if (original.getWidth() < 100 || original.getHeight() < 100) {
            throw new IOException("Ảnh quá nhỏ! Vui lòng chọn ảnh ≥ 100x100px");
        }

        int size = Math.min(original.getWidth(), original.getHeight());
        int x = (original.getWidth() - size) / 2;
        int y = (original.getHeight() - size) / 2;

        BufferedImage cropped = original.getSubimage(x, y, size, size);

        // Resize về 500x500
        BufferedImage resized = new BufferedImage(500, 500, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = resized.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.drawImage(cropped, 0, 0, 500, 500, null);
        g2d.dispose();

        // LẤY ĐỊNH DẠNG GỐC (png, jpg, gif, ...)
        String originalName = inputFile.getName().toLowerCase();
        String format = "png"; // mặc định
        if (originalName.endsWith(".jpg") || originalName.endsWith(".jpeg")) {
            format = "jpg";
        } else if (originalName.endsWith(".gif")) {
            format = "gif";
        } else if (originalName.endsWith(".bmp")) {
            format = "bmp";
        }
        // PNG giữ trong suốt → dùng ARGB

        // Tạo file tạm với đúng định dạng
        File tempFile = File.createTempFile("cropped_", "." + format);
        tempFile.deleteOnExit();

        ImageIO.write(resized, format, tempFile);
        return tempFile;
    }

    private void setActive(Button btn) {
        List.of(dashboardBtn, songsBtn, usersBtn, artistsBtn, albumsBtn, genresBtn)
                .forEach(b -> b.getStyleClass().remove("active"));
        btn.getStyleClass().add("active");
    }

    // === LOAD DATA ===
    private void loadAllData() {
        loadArtists();
        loadAlbums();
        loadGenres();
        loadSongs();
        loadUsers();
    }

    private void loadArtists() {
        List<Artist> list = artistDAO.getAll();
        artistComboBox.setItems(FXCollections.observableArrayList(list));
        albumArtistComboBox.setItems(FXCollections.observableArrayList(list));
        artistListView.setItems(FXCollections.observableArrayList(list));
    }

    private void loadAlbums() {
        List<Album> list = albumDAO.getAll();
        albumComboBox.setItems(FXCollections.observableArrayList(list));
        albumListView.setItems(FXCollections.observableArrayList(list));
    }

    private void loadGenres() {
        List<Genre> list = genreDAO.getAll();
        genreComboBox.setItems(FXCollections.observableArrayList(list));
        genreListView.setItems(FXCollections.observableArrayList(list));
    }

    private void loadSongs() {
        songListView.setItems(FXCollections.observableArrayList(songDAO.getAllActive()));
    }

    private void loadUsers() {
        userListView.setItems(FXCollections.observableArrayList(userDAO.getAllUsers()));
    }

    // === FILE CHOOSER ===
    @FXML private void chooseSongFile() {
        fileChooser.getExtensionFilters().setAll(new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav"));
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            selectedSongFile = file;
            songFileLabel.setText(file.getName());
        }
    }

    @FXML private void chooseCoverFile() {
        fileChooser.getExtensionFilters().setAll(new FileChooser.ExtensionFilter("Images", "*.jpg", "*.png"));
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            selectedCoverFile = file;
            coverFileLabel.setText(file.getName());
        }
    }

    // === UPLOAD SONG ===
    @FXML
    private void uploadSong() {
        String title = songTitleField.getText().trim();
        if (title.isEmpty()) {
            showAlert("Vui lòng nhập tên bài hát!");
            return;
        }

        try {
            String filePath = null;
            String coverPath = null;
            int duration = 180;

            if (selectedSongFile != null) {
                filePath = copyFileToResources(selectedSongFile, "music");
                duration = getAudioDuration(selectedSongFile);
                if (duration <= 0) duration = 180;
            }

            if (selectedCoverFile != null) {
                coverPath = copyFileToResources(selectedCoverFile, "images");
            }

            Song song = new Song(
                    editingSong != null ? editingSong.getSongId() : 0,
                    title,
                    artistComboBox.getValue() != null ? artistComboBox.getValue().getArtistId() : null,
                    null,
                    albumComboBox.getValue() != null ? albumComboBox.getValue().getAlbumId() : null,
                    null,
                    genreComboBox.getValue() != null ? genreComboBox.getValue().getGenreId() : null,
                    null,
                    duration,
                    filePath != null ? filePath : (editingSong != null ? editingSong.getFilePath() : null),
                    coverPath != null ? coverPath : (editingSong != null ? editingSong.getCoverImage() : null),
                    lyricsArea.getText(),
                    0,
                    true
            );

            if (editingSong == null) {
                String sql = "INSERT INTO songs (title, artist_id, album_id, genre_id, duration, file_path, cover_image, lyrics, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, song.getTitle());
                    ps.setObject(2, song.getArtistId());
                    ps.setObject(3, song.getAlbumId());
                    ps.setObject(4, song.getGenreId());
                    ps.setInt(5, song.getDuration());
                    ps.setString(6, song.getFilePath());
                    ps.setString(7, song.getCoverImage());
                    ps.setString(8, song.getLyrics());
                    ps.setBoolean(9, true);
                    ps.executeUpdate();
                    showAlert("Thêm bài hát thành công!");
                }
            } else {
                songDAO.update(song);
                showAlert("Cập nhật bài hát thành công!");
            }

            clearSongForm(); // ĐÃ FIX: KHÔNG CÒN durationField
            loadSongs();
            loadStats();
            loadPieChart();
            loadAllData();

            final String finalTitle = title;
            final String finalCoverPath = coverPath;

            Platform.runLater(() -> {
                try {
                    StackPane root = (StackPane) songListView.getScene().getRoot();
                    Node homeNode = root.getChildren().get(0);
                    if (homeNode instanceof BorderPane) {
                        BorderPane homePane = (BorderPane) homeNode;
                        HomeUserController homeController = (HomeUserController) homePane.getUserData();
                        if (homeController != null) {
                            homeController.loadCharts();
                            homeController.loadGenresFromDB();
                            homeController.loadUserPlaylists();
                            homeController.showHome();
                            homeController.refreshLyricsIfOpen(finalTitle, finalCoverPath);
                            homeController.updatePlayerCoverIfSongMatches(finalTitle, finalCoverPath);
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi: " + e.getMessage());
        }
    }

    private String copyFileToResources(File file, String subfolder) throws IOException {
        Path destDir = Paths.get("src/main/resources/com/example/nhaccuatui/" + subfolder);
        if (!Files.exists(destDir)) Files.createDirectories(destDir);

        File processedFile = file;

        // CHỈ CẮT ẢNH
        if ("images".equals(subfolder)) {
            processedFile = cropToSquare(file); // Crop + giữ định dạng
        }

        String originalName = file.getName();
        String nameWithoutExt = originalName.contains(".")
                ? originalName.substring(0, originalName.lastIndexOf('.'))
                : originalName;
        String ext = processedFile.getName().substring(processedFile.getName().lastIndexOf('.'));

        Path dest = destDir.resolve(nameWithoutExt + ext);
        int count = 1;
        while (Files.exists(dest)) {
            dest = destDir.resolve(nameWithoutExt + " (" + count++ + ")" + ext);
        }

        Files.copy(processedFile.toPath(), dest);

        // LUÔN TRẢ VỀ /images/ hoặc /music/
        return "/" + subfolder + "/" + dest.getFileName();
    }


    private int getAudioDuration(File file) {
        try (AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(file)) {
            AudioFormat format = audioInputStream.getFormat();
            long frames = audioInputStream.getFrameLength();
            double durationInSeconds = (frames + 0.0) / format.getFrameRate();
            return (int) Math.round(durationInSeconds);
        } catch (Exception e) {

            return 180; // TRẢ VỀ MẶC ĐỊNH, KHÔNG LỖI
        }
    }


    // === CRUD SONG ===
    @FXML
    private void editSong() {
        editingSong = songListView.getSelectionModel().getSelectedItem();
        if (editingSong == null) {
            showAlert("Chọn bài hát để sửa!");
            return;
        }
        songTitleField.setText(editingSong.getTitle());
        // durationField.setText(...) → ĐÃ XÓA
        lyricsArea.setText(editingSong.getLyrics() != null ? editingSong.getLyrics() : "");
        songFileLabel.setText(editingSong.getFilePath() != null ? editingSong.getFilePath() : "Giữ nguyên");
        coverFileLabel.setText(editingSong.getCoverImage() != null ? editingSong.getCoverImage() : "Giữ nguyên");
        Integer artistId = editingSong.getArtistId();
        Integer albumId = editingSong.getAlbumId();
        Integer genreId = editingSong.getGenreId();
        artistComboBox.setValue(artistId != null ?
                artistDAO.getAll().stream()
                        .filter(a -> a.getArtistId() == artistId)
                        .findFirst().orElse(null) : null);
        albumComboBox.setValue(albumId != null ?
                albumDAO.getAll().stream()
                        .filter(a -> a.getAlbumId() == albumId)
                        .findFirst().orElse(null) : null);
        genreComboBox.setValue(genreId != null ?
                genreDAO.getAll().stream()
                        .filter(g -> g.getGenreId() == genreId)
                        .findFirst().orElse(null) : null);
    }

    @FXML
    private void deleteSong() {
        Song s = songListView.getSelectionModel().getSelectedItem();
        if (s == null) return;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Xóa \"" + s.getTitle() + "\"?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                String sql = "DELETE FROM songs WHERE song_id = ?";
                try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, s.getSongId());
                    ps.executeUpdate();
                    showAlert("Đã xóa bài hát thành công!");
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert("Lỗi khi xóa: " + e.getMessage());
                    return;
                }

                // CẬP NHẬT GIAO DIỆN
                loadSongs();
                loadStats();

                // REFRESH TOÀN BỘ HOME NGAY LẬP TỨC
                Platform.runLater(() -> {
                    StackPane root = (StackPane) songListView.getScene().getRoot();
                    Node home = root.getChildren().get(0);
                    if (home instanceof BorderPane) {
                        HomeUserController homeController = (HomeUserController) ((BorderPane) home).getUserData();
                        if (homeController != null) {
                            homeController.loadCharts();
                            homeController.loadGenresFromDB();
                            homeController.loadUserPlaylists();
                            homeController.showHome();
                        }
                    }
                });
            }
        });
    }

    // === CRUD USER ===
    @FXML private void addUser() {
        String email = newEmailField.getText().trim();
        String pass = newPassField.getText();
        String name = newNameField.getText().trim();
        if (!email.contains("@") || pass.length() < 6) {
            showAlert("Email hoặc mật khẩu không hợp lệ!");
            return;
        }
        if (userDAO.insertUser(email, pass, name)) {
            showAlert("Thêm user thành công!");
            clearUserForm();
            loadUsers();
            loadStats();
        }
    }

    @FXML private void deleteUser() {
        User u = userListView.getSelectionModel().getSelectedItem();
        if (u == null || "admin@nct.com".equals(u.getEmail())) {
            showAlert("Không thể xóa!");
            return;
        }
        if (userDAO.deleteUser(u.getEmail())) {
            loadUsers();
            loadStats();
            showAlert("Đã xóa!");
        }
    }

    @FXML private void promoteUser() {
        User u = userListView.getSelectionModel().getSelectedItem();
        if (u == null) return;
        if (userDAO.promoteToAdmin(u.getEmail())) {
            loadUsers();
            showAlert("Đã đặt làm Admin!");
        }
    }

    // === CRUD ARTIST ===
    @FXML private void addArtist() {
        String name = artistNameField.getText().trim();
        String bio = artistBioField.getText().trim();
        if (name.isEmpty()) {
            showAlert("Nhập tên ca sĩ!");
            return;
        }
        Artist a = new Artist(0, name, bio, null);
        if (artistDAO.insert(a) != -1) {
            showAlert("Thêm ca sĩ thành công!");
            clearArtistForm();
            loadArtists();
        }
    }

    @FXML private void editArtist() {
        editingArtist = artistListView.getSelectionModel().getSelectedItem();
        if (editingArtist == null) {
            showAlert("Chọn ca sĩ để sửa!");
            return;
        }
        artistNameField.setText(editingArtist.getName());
        artistBioField.setText(editingArtist.getBio() != null ? editingArtist.getBio() : "");
    }

    @FXML private void deleteArtist() {
        Artist a = artistListView.getSelectionModel().getSelectedItem();
        if (a == null) return;
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Xóa \"" + a.getName() + "\"?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                artistDAO.delete(a.getArtistId());
                loadArtists();
                showAlert("Đã xóa!");
            }
        });
    }

    // === CRUD ALBUM ===
    @FXML private void addAlbum() {
        String title = albumTitleField.getText().trim();
        Integer year = albumYearField.getText().isEmpty() ? null : Integer.parseInt(albumYearField.getText());
        Artist artist = albumArtistComboBox.getValue();
        if (title.isEmpty() || artist == null) {
            showAlert("Nhập đầy đủ thông tin!");
            return;
        }
        Album a = new Album(0, title, artist.getArtistId(), artist.getName(), year, null);
        if (albumDAO.insert(a) != -1) {
            showAlert("Thêm album thành công!");
            clearAlbumForm();
            loadAlbums();
        }
    }

    @FXML private void editAlbum() {
        editingAlbum = albumListView.getSelectionModel().getSelectedItem();
        if (editingAlbum == null) {
            showAlert("Chọn album để sửa!");
            return;
        }
        albumTitleField.setText(editingAlbum.getTitle());
        albumYearField.setText(editingAlbum.getReleaseYear() != null ? String.valueOf(editingAlbum.getReleaseYear()) : "");
        albumArtistComboBox.setValue(artistDAO.getAll().stream().filter(a -> a.getArtistId() == editingAlbum.getArtistId()).findFirst().orElse(null));
    }

    @FXML private void deleteAlbum() {
        Album a = albumListView.getSelectionModel().getSelectedItem();
        if (a == null) return;
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Xóa \"" + a.getTitle() + "\"?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                albumDAO.delete(a.getAlbumId());
                loadAlbums();
                showAlert("Đã xóa!");
            }
        });
    }

    // === CRUD GENRE ===
    @FXML private void addGenre() {
        String name = genreNameField.getText().trim();
        if (name.isEmpty()) {
            showAlert("Nhập tên thể loại!");
            return;
        }
        Genre g = new Genre(0, name, null);
        if (genreDAO.insert(g) != -1) {
            showAlert("Thêm thể loại thành công!");
            genreNameField.clear();
            loadGenres();
        }
    }

    @FXML private void editGenre() {
        editingGenre = genreListView.getSelectionModel().getSelectedItem();
        if (editingGenre == null) {
            showAlert("Chọn thể loại để sửa!");
            return;
        }
        genreNameField.setText(editingGenre.getName());
    }

    @FXML private void deleteGenre() {
        Genre g = genreListView.getSelectionModel().getSelectedItem();
        if (g == null) return;
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Xóa \"" + g.getName() + "\"?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                genreDAO.delete(g.getGenreId());
                loadGenres();
                showAlert("Đã xóa!");
            }
        });
    }

    // === STATS ===
    private void loadStats() {
        try (Connection c = DBConnection.getConnection()) {
            totalUsersLabel.setText(String.valueOf(getCount(c, "SELECT COUNT(*) FROM users")));
            totalSongsLabel.setText(String.valueOf(getCount(c, "SELECT COUNT(*) FROM songs WHERE is_active = TRUE")));
            totalPlaysLabel.setText(String.valueOf(getCount(c, "SELECT COALESCE(SUM(play_count), 0) FROM songs")));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadPieChart() {
        try (Connection c = DBConnection.getConnection()) {
            int users = getCount(c, "SELECT COUNT(*) FROM users");
            int songs = getCount(c, "SELECT COUNT(*) FROM songs WHERE is_active = TRUE");
            int plays = getCount(c, "SELECT COALESCE(SUM(play_count), 0) FROM songs");
            pieChart.setData(FXCollections.observableArrayList(
                    new PieChart.Data("Người dùng (" + users + ")", users),
                    new PieChart.Data("Bài hát (" + songs + ")", songs),
                    new PieChart.Data("Lượt nghe (" + plays + ")", plays)
            ));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private int getCount(Connection c, String sql) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql); var rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // === UTILS ===
    private void clearSongForm() {
        songTitleField.clear();
        lyricsArea.clear();
        songFileLabel.setText("Chưa chọn");
        coverFileLabel.setText("Chưa chọn");
        selectedSongFile = null;
        selectedCoverFile = null;
        editingSong = null;
        artistComboBox.setValue(null);
        albumComboBox.setValue(null);
        genreComboBox.setValue(null);
    }

    private void clearUserForm() { newEmailField.clear(); newPassField.clear(); newNameField.clear(); }
    private void clearArtistForm() { artistNameField.clear(); artistBioField.clear(); editingArtist = null; }
    private void clearAlbumForm() { albumTitleField.clear(); albumYearField.clear(); albumArtistComboBox.setValue(null); editingAlbum = null; }

    private void showAlert(String msg) {
        Platform.runLater(() -> {
            Alert a = new Alert(Alert.AlertType.INFORMATION, msg);
            a.setHeaderText(null);
            a.show();
        });
    }

    @FXML
    private void goBackToHome() {
        StackPane root = (StackPane) dashboardBtn.getScene().getRoot();
        Node home = root.getChildren().get(0);
        Node admin = root.getChildren().get(root.getChildren().size() - 1);

        admin.setVisible(false);
        admin.setManaged(false);
        home.setVisible(true);
        home.setManaged(true);

        // === CHỈ GỌI REFRESHHOME – TỰ ĐỘNG XỬ LÝ TẤT CẢ ===
        Platform.runLater(() -> {
            if (home instanceof BorderPane) {
                BorderPane homePane = (BorderPane) home;
                HomeUserController homeController = (HomeUserController) homePane.getUserData();
                if (homeController != null) {
                    homeController.refreshHome(); // TỰ ĐỘNG REFRESH + PHÁT LẠI + XÓA SEARCH
                }
            }
        });
    }

}