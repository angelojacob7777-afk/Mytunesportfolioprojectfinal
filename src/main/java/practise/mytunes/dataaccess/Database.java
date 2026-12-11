package practise.mytunes.dataaccess;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// opens the sqlite database and makes its tables if they are missing.
public class Database {
    private final String url;

    public Database() throws IOException, SQLException {
        Path folder = Path.of("data");
        Files.createDirectories(folder);
        url = "jdbc:sqlite:" + folder.resolve("mytunes.db").toAbsolutePath();
        createTables();
    }

    public Connection connect() throws SQLException {
        Connection connection = DriverManager.getConnection(url);

        // sqlite needs this setting on each connection.
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            return connection;
        } catch (SQLException exception) {
            connection.close();
            throw exception;
        }
    }

    private void createTables() throws SQLException {
        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS songs ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "title TEXT NOT NULL, "
                    + "artist TEXT NOT NULL, "
                    + "category TEXT, "
                    + "duration TEXT, "
                    + "file_path TEXT NOT NULL)");

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS playlists ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "name TEXT NOT NULL)");

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS playlist_songs ("
                    + "playlist_id INTEGER NOT NULL, "
                    + "song_id INTEGER NOT NULL, "
                    + "position INTEGER NOT NULL, "
                    + "FOREIGN KEY(playlist_id) REFERENCES playlists(id) ON DELETE CASCADE, "
                    + "FOREIGN KEY(song_id) REFERENCES songs(id) ON DELETE CASCADE)");
        }
    }
}
