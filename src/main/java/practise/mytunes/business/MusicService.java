package practise.mytunes.business;

import practise.mytunes.dataaccess.MusicDao;
import practise.mytunes.entity.Playlist;
import practise.mytunes.entity.Song;

import java.sql.SQLException;
import java.util.List;

// checks song and playlist details before sending them to the database.
public class MusicService {
    private final MusicDao dao;

    public MusicService(MusicDao dao) {
        this.dao = dao;
    }

    public List<Song> getSongs() throws SQLException {
        return dao.getSongs();
    }

    public Song saveSong(Song song) throws SQLException {
        if (song.getTitle().isBlank()
                || song.getArtist().isBlank()
                || song.getFilePath().isBlank()) {
            throw new IllegalArgumentException("Title, artist and file are required.");
        }

        return dao.saveSong(song);
    }

    public void deleteSong(Song song) throws SQLException {
        dao.deleteSong(song.getId());
    }

    public List<Playlist> getPlaylists() throws SQLException {
        return dao.getPlaylists();
    }

    public Playlist savePlaylist(String name, Playlist existing) throws SQLException {
        if (name.isBlank()) {
            throw new IllegalArgumentException("Enter a playlist name.");
        }

        Playlist playlist;
        if (existing == null) {
            playlist = new Playlist(0, name.trim());
        } else {
            playlist = existing;
        }

        playlist.setName(name.trim());
        return dao.savePlaylist(playlist);
    }

    public void deletePlaylist(Playlist playlist) throws SQLException {
        dao.deletePlaylist(playlist.getId());
    }

    public List<Song> getPlaylistSongs(Playlist playlist) throws SQLException {
        return dao.getPlaylistSongs(playlist.getId());
    }

    public void addSong(Playlist playlist, Song song) throws SQLException {
        dao.addSongToPlaylist(playlist.getId(), song.getId());
    }

    public void removeSong(Playlist playlist, Song song) throws SQLException {
        dao.removeSongFromPlaylist(playlist.getId(), song.getId());
    }

    public void moveSong(Playlist playlist, Song song, int direction) throws SQLException {
        dao.moveSong(playlist.getId(), song.getId(), direction);
    }
}
