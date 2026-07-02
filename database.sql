-- XÓA DB CŨ
DROP DATABASE IF EXISTS nhaccuatui_db;
CREATE DATABASE IF NOT EXISTS nhaccuatui_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE nhaccuatui_db;

-- === BẢNG CƠ BẢN ===
CREATE TABLE users (
                       user_id INT AUTO_INCREMENT PRIMARY KEY,
                       email VARCHAR(100) UNIQUE NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       full_name VARCHAR(100),
                       avatar VARCHAR(255) DEFAULT '/images/default_avatar.png',
                       role ENUM('USER', 'ADMIN') DEFAULT 'USER',
                       created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                       last_login DATETIME NULL,
                       is_active BOOLEAN DEFAULT TRUE
);
CREATE TABLE genres (
                        genre_id INT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(50) UNIQUE NOT NULL,
                        icon VARCHAR(255)
);
CREATE TABLE artists (
                         artist_id INT AUTO_INCREMENT PRIMARY KEY,
                         name VARCHAR(100) NOT NULL,
                         bio TEXT,
                         avatar VARCHAR(255),
                         created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE albums (
                        album_id INT AUTO_INCREMENT PRIMARY KEY,
                        title VARCHAR(150) NOT NULL,
                        artist_id INT,
                        release_year YEAR,
                        cover_image VARCHAR(255),
                        created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (artist_id) REFERENCES artists(artist_id) ON DELETE SET NULL
);
CREATE TABLE songs (
                       song_id INT AUTO_INCREMENT PRIMARY KEY,
                       title VARCHAR(150) NOT NULL,
                       artist_id INT,
                       album_id INT NULL,
                       genre_id INT,
                       duration INT NOT NULL,
                       file_path VARCHAR(255) NOT NULL,
                       cover_image VARCHAR(255),
                       lyrics TEXT,
                       play_count INT DEFAULT 0,
                       upload_date DATETIME DEFAULT CURRENT_TIMESTAMP,
                       is_active BOOLEAN DEFAULT TRUE,
                       FOREIGN KEY (artist_id) REFERENCES artists(artist_id) ON DELETE SET NULL,
                       FOREIGN KEY (album_id) REFERENCES albums(album_id) ON DELETE SET NULL,
                       FOREIGN KEY (genre_id) REFERENCES genres(genre_id)
);
CREATE TABLE chart_entries (
                               chart_id INT AUTO_INCREMENT PRIMARY KEY,
                               song_id INT,
                               chart_type ENUM('TOP50', 'V-POP', 'K-POP', 'REMIX', 'CHILL', 'INDIE', 'NHACVIET', 'NHACHOA') NOT NULL,
                               rank_position INT NOT NULL,
                               week_start DATE NOT NULL,
                               UNIQUE(chart_type, week_start, rank_position),
                               FOREIGN KEY (song_id) REFERENCES songs(song_id) ON DELETE CASCADE
);
-- === BẢNG LIÊN KẾT VỚI USERS ===
CREATE TABLE user_favorites (
                                user_id INT,
                                song_id INT,
                                added_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                PRIMARY KEY (user_id, song_id),
                                FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
                                FOREIGN KEY (song_id) REFERENCES songs(song_id) ON DELETE CASCADE
);
CREATE TABLE user_playlists (
                                playlist_id INT AUTO_INCREMENT PRIMARY KEY,
                                user_id INT,
                                title VARCHAR(150) NOT NULL,
                                cover_image VARCHAR(255) DEFAULT '/images/default_playlist.jpg',
                                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                is_public BOOLEAN DEFAULT FALSE,
                                FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);
CREATE TABLE playlist_songs (
                                playlist_id INT,
                                song_id INT,
                                position INT NOT NULL,
                                added_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                PRIMARY KEY (playlist_id, song_id),
                                FOREIGN KEY (playlist_id) REFERENCES user_playlists(playlist_id) ON DELETE CASCADE,
                                FOREIGN KEY (song_id) REFERENCES songs(song_id) ON DELETE CASCADE
);
CREATE TABLE user_history (
                              history_id INT AUTO_INCREMENT PRIMARY KEY,
                              user_id INT,
                              song_id INT,
                              played_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                              FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
                              FOREIGN KEY (song_id) REFERENCES songs(song_id) ON DELETE CASCADE
);

-- === THÊM DỮ LIỆU MẪU ===
-- Users
INSERT INTO users (email, password, full_name, role, is_active) VALUES
                                                                    ('admin@nct.com', '$2a$12$LGday05fA/Z6vQc8Q6sE8Og4MGjVz.5.KTmQAZvVCsjwkAVZ3Ql8O', 'Admin NCT', 'ADMIN', TRUE),
                                                                    ('tuyen@nct.com', '$2a$12$LGday05fA/Z6vQc8Q6sE8Og4MGjVz.5.KTmQAZvVCsjwkAVZ3Ql8O', 'Tuyen User', 'USER', TRUE),
                                                                    ('minh@nct.com', '$2a$12$LGday05fA/Z6vQc8Q6sE8Og4MGjVz.5.KTmQAZvVCsjwkAVZ3Ql8O', 'Minh Pro', 'USER', TRUE);

-- Genres
INSERT INTO genres (name, icon) VALUES
                                    ('V-Pop', '/images/vpop.png'), ('K-Pop', '/images/kpop.png'), ('Remix', '/images/remix.png'),
                                    ('Chill', '/images/chill.png'), ('Indie', '/images/indie.png'), ('Hip-Hop', '/images/hiphop.png'),
                                    ('Nhạc Việt', '/images/viet.png'), ('Nhạc Hoa', '/images/hoa.png'),
                                    ('Ballad', '/images/ballad.png'), ('Rap Việt', '/images/rapviet.png');

-- Artists
INSERT INTO artists (name, bio, avatar) VALUES
                                            ('Sơn Tùng M-TP', 'Ca sĩ V-Pop hàng đầu', '/images/sontung.jpg'),
                                            ('BLACKPINK', 'Nhóm nữ K-Pop toàn cầu', '/images/blackpink.jpg'),
                                            ('Đen Vâu', 'Rapper kể chuyện đời', '/images/denvau.jpg'),
                                            ('MCK', 'Rapper Gen Z', '/images/mck.jpg'),
                                            ('Bích Phương', 'Nữ hoàng ballad', '/images/bichphuong.jpg'),
                                            ('MIN', 'Ca sĩ V-Pop', '/images/min.jpg'),
                                            ('Erik', 'Hoàng tử V-Pop', '/images/erik.jpg'),
                                            ('Hồ Ngọc Hà', 'Diva Việt Nam', '/images/hongocha.jpg'),
                                            ('Hương Tràm', 'Ca sĩ ballad cảm xúc', '/images/huongtram.jpg'),
                                            ('Vũ Cát Tường', 'Nhạc sĩ đa tài', '/images/vucattuong.jpg');

-- Albums
INSERT INTO albums (title, artist_id, release_year, cover_image) VALUES
                                                                     ('Sky Decade', 1, 2023, '/images/skydecade.jpg'),
                                                                     ('Born Pink', 2, 2022, '/images/bornpink.jpg'),
                                                                     ('Đưa Nhau Đi Trốn', 3, 2021, '/images/ditrong.jpg'),
                                                                     ('Love', 6, 2023, '/images/love.jpg'),
                                                                     ('Em Đồng Ý', 7, 2022, '/images/emdongy.jpg'),
                                                                     ('Góc Ban Công', 9, 2020, '/images/gocbancong.jpg');

-- === 15 BÀI HÁT ===
INSERT INTO songs (title, artist_id, album_id, genre_id, duration, file_path, cover_image, lyrics, play_count) VALUES
                                                                                                                   ('Hãy Trao Cho Anh', 1, 1, 1, 241, '/music/Hãy Trao Cho Anh.mp3', '/images/htca.jpg', 'Hãy trao cho anh...', 0),
                                                                                                                   ('How You Like That', 2, 2, 2, 180, '/music/How You Like That.mp3', '/images/hylt.jpg', 'BLACKPINK in your area...', 0),
                                                                                                                   ('Shape Of You', NULL, NULL, 1, 256, '/music/Shape Of You.mp3', '/images/htn.jpg', 'Hai triệu năm...', 0),
                                                                                                                   ('Chỉ Là Muốn Nói', 4, NULL, 6, 198, '/music/Chỉ Là Muốn Nói.mp3', '/images/clmn.jpg', 'Chỉ là muốn nói...', 0),
                                                                                                                   ('Bống Bống Bang Bang', 5, NULL, 1, 210, '/music/BỐNG BỐNG BANG BANG.mp3', '/images/bbbb.jpg', 'Bống bống bang bang...', 0),
                                                                                                                   ('What It Sounds Like', NULL, NULL, 2, 250, '/music/What It Sounds Like.mp3', '/images/wisl.jpg', 'Nothing but the truth now...', 0),
                                                                                                                   ('7 Years', NULL, NULL, 7, 306, '/music/7 Years.mp3', '/images/thl.jpg', 'Tiên hay lủi...', 0),
                                                                                                                   ('In Love', 1, 1, 7, 200, '/music/In Love.mp3', '/images/inlove.jpg', 'I am in love...', 0),
                                                                                                                   ('Panorama', NULL, NULL, 7, 205, '/music/Panorama.mp3', '/images/panorama.jpg', 'Panorama...', 0),
                                                                                                                   ('Địa Ngục Trần Gian (Remix)', NULL, NULL, 1, 190, '/music/Địa Ngục Trần Gian (Remix).mp3', '/images/genz.jpg', 'Gen Z...', 0),
                                                                                                                   ('See Tình', 6, 4, 7, 195, '/music/See Tình.mp3', '/images/seetinh.jpg', 'See tình see tình...', 0),
                                                                                                                   ('Em Đồng Ý (I Do)', 7, 5, 7, 210, '/music/Em Đồng Ý (I Do).mp3', '/images/emdongy.jpg', 'Em đồng ý...', 0),
                                                                                                                   ('Cô Đơn Trên Sofa', 8, NULL, 7, 240, '/music/Cô Đơn Trên Sofa.mp3', '/images/sofa.jpg', 'Cô đơn trên sofa...', 0),
                                                                                                                   ('chẳng phải tình đầu sao đau đến thế', 9, 6, 1, 235, '/music/chẳng phải tình đầu sao đau đến thế.mp3', '/images/gocbancong.jpg', 'Góc ban công có cây si...', 0),
                                                                                                                   ('Một Nhà', 10, NULL, 1, 220, '/music/Một Nhà.mp3', '/images/motnha.jpg', 'Một nhà, một đời...', 0);

-- === BẢNG XẾP HẠNG ===
INSERT INTO chart_entries (song_id, chart_type, rank_position, week_start) VALUES
                                                                               (1, 'TOP50', 1, '2025-10-27'), (2, 'TOP50', 2, '2025-10-27'), (3, 'TOP50', 3, '2025-10-27'),
                                                                               (6, 'TOP50', 4, '2025-10-27'), (11, 'TOP50', 5, '2025-10-27');
INSERT INTO chart_entries (song_id, chart_type, rank_position, week_start) VALUES
                                                                               (1, 'NHACVIET', 1, '2025-10-27'), (3, 'NHACVIET', 2, '2025-10-27'), (11, 'NHACVIET', 3, '2025-10-27'),
                                                                               (12, 'NHACVIET', 4, '2025-10-27'), (13, 'NHACVIET', 5, '2025-10-27');
INSERT INTO chart_entries (song_id, chart_type, rank_position, week_start) VALUES
                                                                               (4, 'REMIX', 1, '2025-10-27'), (11, 'REMIX', 2, '2025-10-27'), (12, 'REMIX', 3, '2025-10-27'),
                                                                               (5, 'REMIX', 4, '2025-10-27'), (13, 'REMIX', 5, '2025-10-27');

-- === DỮ LIỆU CÁ NHÂN USER ===
INSERT INTO user_favorites (user_id, song_id) VALUES (2, 1), (2, 11), (2, 12), (2, 5), (2, 3);
INSERT INTO user_playlists (user_id, title, cover_image, is_public) VALUES
                                                                        (2, 'My Chill Vibes', '/images/chill_playlist.jpg', TRUE),
                                                                        (2, 'Gym Pump', '/images/gym_playlist.jpg', FALSE),
                                                                        (2, 'V-Pop Favorites', '/images/vpop_playlist.jpg', TRUE);
INSERT INTO playlist_songs (playlist_id, song_id, position) VALUES
                                                                (1, 11, 1), (1, 13, 2), (1, 5, 3),
                                                                (2, 1, 1), (2, 4, 2), (2, 3, 3),
                                                                (3, 1, 1), (3, 11, 2), (3, 12, 3);

-- Lịch sử nghe
INSERT INTO user_history (user_id, song_id, played_at) VALUES
                                                           (2, 1, '2025-10-30 08:15:00'),
                                                           (2, 11, '2025-10-30 09:20:00'),
                                                           (2, 12, '2025-10-30 10:05:00'),
                                                           (2, 1, '2025-10-30 11:30:00'),
                                                           (2, 5, '2025-10-30 12:45:00'),
                                                           (3, 2, '2025-10-30 13:00:00'),
                                                           (3, 14, '2025-10-30 14:00:00');

INSERT INTO user_favorites (user_id, song_id) VALUES (3, 2), (3, 14), (3, 15);
INSERT INTO user_playlists (user_id, title) VALUES (3, 'K-Pop Hits');
INSERT INTO playlist_songs (playlist_id, song_id, position) VALUES (4, 2, 1), (4, 6, 2);

-- === LỜI BÀI HÁT ===
UPDATE songs SET lyrics = 'Bóng ai đó nhẹ nhàng\nvụt qua nơi đây\nQuyến rũ ngây ngất\nloạn nhịp làm tim mê say\n...'
WHERE title = 'Hãy Trao Cho Anh';

-- === VIEW ===
CREATE VIEW top_songs_by_genre AS
SELECT
    g.name AS genre_name,
    s.title,
    a.name AS artist_name,
    s.play_count,
    ROW_NUMBER() OVER (PARTITION BY g.genre_id ORDER BY s.play_count DESC) AS rank_in_genre
FROM songs s
         JOIN genres g ON s.genre_id = g.genre_id
         JOIN artists a ON s.artist_id = a.artist_id
WHERE s.is_active = TRUE;

-- === KIỂM TRA ===
SELECT * FROM songs;
SELECT name, icon FROM genres WHERE name IN ('Hip-Hop', 'Rap Việt');

-- CẬP NHẬT genre_id CHO NHẠC VIỆT
UPDATE songs s
    JOIN genres g ON g.name = 'Nhạc Việt'
    SET s.genre_id = g.genre_id
WHERE s.title IN ('Hãy Trao Cho Anh', 'See Tình', 'Em Đồng Ý (I Do)', 'Cô Đơn Trên Sofa', 'Một Nhà');

-- CẬP NHẬT REMIX
UPDATE songs s
    JOIN genres g ON g.name = 'Remix'
    SET s.genre_id = g.genre_id
WHERE s.title LIKE '%(Remix)%' OR s.title = 'Địa Ngục Trần Gian (Remix)';

-- CẬP NHẬT NHẠC QUỐC TẾ (không phải Nhạc Việt, không phải Remix)
UPDATE songs s
    JOIN genres g ON g.name = 'K-Pop'
    SET s.genre_id = g.genre_id
WHERE s.title IN ('How You Like That', 'What It Sounds Like');

UPDATE songs s
    JOIN genres g ON g.name = 'V-Pop'
    SET s.genre_id = g.genre_id
WHERE s.title = 'Shape Of You'; -- hoặc để null nếu không thuộc genre nào

-- 1. TẠO GENRE MỚI CHO NHẠC QUỐC TẾ (nếu chưa có)
INSERT IGNORE INTO genres (name, icon) VALUES ('International', '/images/international.png');

-- 2. LẤY genre_id CỦA "International"
SET @international_genre_id = (SELECT genre_id FROM genres WHERE name = 'International');

-- 3. GÁN 7 Years, Panorama → International
UPDATE songs
SET genre_id = @international_genre_id
WHERE title IN ('7 Years', 'Panorama');

-- 4. GÁN Địa Ngục Trần Gian (Remix) → Remix
SET @remix_genre_id = (SELECT genre_id FROM genres WHERE name = 'Remix');
UPDATE songs
SET genre_id = @remix_genre_id
WHERE title = 'Địa Ngục Trần Gian (Remix)';

-- 5. GÁN Shape Of You → International (nếu muốn)
UPDATE songs
SET genre_id = @international_genre_id
WHERE title = 'Shape Of You';

-- THÊM MỚI VỚI PNG
INSERT INTO genres (name, icon) VALUES
                                    ('Yêu Thích', '/images/heart-icon.png'),
                                    ('Nghe gần đây', '/images/history-icon.png'),
                                    ('Playlist của tôi', '/images/playlist-icon.png');

-- THÊM ICON CHO NÚT UP/DOWN TRONG "DÀNH CHO BẠN"
INSERT INTO genres (name, icon) VALUES
                                    ('Up Button', '/images/up-icon.png'),
                                    ('Down Button', '/images/down-icon.png');

INSERT INTO genres (name, icon) VALUES
                                    ('Left Arrow', '/images/icons/left-arrow.png'),
                                    ('Right Arrow', '/images/icons/right-arrow.png');



select * from genres;




