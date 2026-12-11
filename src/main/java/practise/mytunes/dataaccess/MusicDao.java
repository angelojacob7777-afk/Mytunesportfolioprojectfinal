package practise.mytunes.dataaccess;

import practise.mytunes.entity.Playlist;
import practise.mytunes.entity.Song;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// saves and loads songs and playlists with jdbc.
public class MusicDao {
    private final Database database;

    public MusicDao(Database database) {
        this.database = database;
    }

    public List<Song> getSongs() throws SQLException {
        List<Song> songs = new ArrayList<>();
        String sql = "SELECT * FROM songs ORDER BY title COLLATE NOCASE";

        try (Connection connection = database.connect();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
            while (results.next()) {
                songs.add(readSong(results));
            }
        }

        return songs;
    }

    public Song saveSong(Song song) throws SQLException {
        String sql;
        if (song.getId() == 0) {
            sql = "INSERT INTO songs(title,artist,category,duration,file_path) VALUES(?,?,?,?,?)";
        } else {
            sql = "UPDATE songs SET title=?,artist=?,category=?,duration=?,file_path=? WHERE id=?";
        }

        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, song.getTitle());
            statement.setString(2, song.getArtist());
            statement.setString(3, song.getCategory());
            statement.setString(4, song.getDuration());
            statement.setString(5, song.getFilePath());

            if (song.getId() != 0) {
                statement.setInt(6, song.getId());
            }

            statement.executeUpdate();

            if (song.getId() == 0) {
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        song.setId(keys.getInt(1));
                    }
                }
            }
        }

        return song;
    }

    public void deleteSong(int id) throws SQLException {
        try (Connection connection = database.connect()) {
            String deletePlaylistSongs = "DELETE FROM playlist_songs WHERE song_id=?";
            try (PreparedStatement statement = connection.prepareStatement(deletePlaylistSongs)) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }

            String deleteSong = "DELETE FROM songs WHERE id=?";
            try (PreparedStatement statement = connection.prepareStatement(deleteSong)) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }
        }
    }

    public List<Playlist> getPlaylists() throws SQLException {
        List<Playlist> playlists = new ArrayList<>();
        String sql = "SELECT * FROM playlists ORDER BY name COLLATE NOCASE";

        try (Connection connection = database.connect();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
            while (results.next()) {
                Playlist playlist = new Playlist(
                        results.getInt("id"), results.getString("name"));
                playlists.add(playlist);
            }
        }

        return playlists;
    }

    public Playlist savePlaylist(Playlist playlist) throws SQLException {
        String sql;
        if (playlist.getId() == 0) {
            sql = "INSERT INTO playlists(name) VALUES(?)";
        } else {
            sql = "UPDATE playlists SET name=? WHERE id=?";
        }

        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, playlist.getName());

            if (playlist.getId() != 0) {
                statement.setInt(2, playlist.getId());
            }

            statement.executeUpdate();

            if (playlist.getId() == 0) {
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        return new Playlist(keys.getInt(1), playlist.getName());
                    }
                }
            }
        }

        return playlist;
    }

    public void deletePlaylist(int id) throws SQLException {
        try (Connection connection = database.connect()) {
            String deletePlaylistSongs = "DELETE FROM playlist_songs WHERE playlist_id=?";
            try (PreparedStatement statement = connection.prepareStatement(deletePlaylistSongs)) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }

            String deletePlaylist = "DELETE FROM playlists WHERE id=?";
            try (PreparedStatement statement = connection.prepareStatement(deletePlaylist)) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }
        }
    }

    public List<Song> getPlaylistSongs(int playlistId) throws SQLException {
        List<Song> songs = new ArrayList<>();
        String sql = "SELECT s.* FROM songs s "
                + "JOIN playlist_songs ps ON s.id=ps.song_id "
                + "WHERE ps.playlist_id=? ORDER BY ps.position";

        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, playlistId);

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    songs.add(readSong(results));
                }
            }
        }

        return songs;
    }

    public void addSongToPlaylist(int playlistId, int songId) throws SQLException {
        String sql = "INSERT INTO playlist_songs(playlist_id,song_id,position) "
                + "SELECT ?,?,COALESCE(MAX(position)+1,0) "
                + "FROM playlist_songs WHERE playlist_id=?";

        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, playlistId);
            statement.setInt(2, songId);
            statement.setInt(3, playlistId);
            statement.executeUpdate();
        }
    }

    public void removeSongFromPlaylist(int playlistId, int songId) throws SQLException {
        String sql = "DELETE FROM playlist_songs WHERE playlist_id=? AND song_id=?";

        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, playlistId);
            statement.setInt(2, songId);
            statement.executeUpdate();
        }

        normalizePositions(playlistId);
    }

    public void moveSong(int playlistId, int songId, int direction) throws SQLException {
        List<Song> songs = getPlaylistSongs(playlistId);
        int selectedIndex = -1;

        for (int i = 0; i < songs.size(); i++) {
            if (songs.get(i).getId() == songId) {
                selectedIndex = i;
                break;
            }
        }

        int otherIndex = selectedIndex + direction;
        if (selectedIndex < 0 || otherIndex < 0 || otherIndex >= songs.size()) {
            return;
        }

        Song selectedSong = songs.get(selectedIndex);
        songs.set(selectedIndex, songs.get(otherIndex));
        songs.set(otherIndex, selectedSong);

        String sql = "UPDATE playlist_songs SET position=? WHERE playlist_id=? AND song_id=?";
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < songs.size(); i++) {
                statement.setInt(1, i);
                statement.setInt(2, playlistId);
                statement.setInt(3, songs.get(i).getId());
                statement.addBatch();
            }

            statement.executeBatch();
        }
    }

    private void normalizePositions(int playlistId) throws SQLException {
        List<Song> songs = getPlaylistSongs(playlistId);
        String sql = "UPDATE playlist_songs SET position=? WHERE playlist_id=? AND song_id=?";

        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < songs.size(); i++) {
                statement.setInt(1, i);
                statement.setInt(2, playlistId);
                statement.setInt(3, songs.get(i).getId());
                statement.addBatch();
            }

            statement.executeBatch();
        }
    }

    private Song readSong(ResultSet results) throws SQLException {
        int id = results.getInt("id");
        String title = results.getString("title");
        String artist = results.getString("artist");
        String category = results.getString("category");
        String duration = results.getString("duration");
        String filePath = results.getString("file_path");

        return new Song(id, title, artist, category, duration, filePath);
    }
}
