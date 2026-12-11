package practise.mytunes.gui;

import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import practise.mytunes.business.MusicService;
import practise.mytunes.entity.Playlist;
import practise.mytunes.entity.Song;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// handles the buttons and passes actions to the service.
public class MainController {
    private final MusicService service;
    private final MainView view;
    private MediaPlayer player;
    private int currentSongId = -1;

    public MainController(MusicService service, MainView view) {
        this.service = service;
        this.view = view;
        connectButtons();
    }

    private void connectButtons() {
        view.getNewSongButton().setOnAction(event -> editSong(null));
        view.getEditSongButton().setOnAction(event -> editSelectedSong());
        view.getDeleteSongButton().setOnAction(event -> deleteSong());
        view.getFilterButton().setOnAction(event -> filterSongs());

        view.getNewPlaylistButton().setOnAction(event -> editPlaylist(null));
        view.getEditPlaylistButton().setOnAction(event -> editSelectedPlaylist());
        view.getDeletePlaylistButton().setOnAction(event -> deletePlaylist());
        view.getAddToPlaylistButton().setOnAction(event -> addSongToPlaylist());
        view.getMoveUpButton().setOnAction(event -> movePlaylistSong(-1));
        view.getMoveDownButton().setOnAction(event -> movePlaylistSong(1));
        view.getRemoveFromPlaylistButton().setOnAction(event -> removePlaylistSong());

        view.getPreviousButton().setOnAction(event -> playRelative(-1));
        view.getPlayButton().setOnAction(event -> playSelectedSong());
        view.getPauseButton().setOnAction(event -> pausePlayer());
        view.getStopButton().setOnAction(event -> stopPlayer());
        view.getNextButton().setOnAction(event -> playRelative(1));

        view.getPlaylists().getSelectionModel().selectedItemProperty().addListener(
                (observable, oldPlaylist, newPlaylist) -> refreshPlaylistSongs());
    }

    public void loadData() {
        refreshSongs();
        refreshPlaylists();
    }

    private void refreshSongs() {
        try {
            view.getSongTable().setItems(
                    FXCollections.observableArrayList(service.getSongs()));
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private void refreshPlaylists() {
        try {
            Playlist selectedPlaylist = view.getPlaylists()
                    .getSelectionModel().getSelectedItem();
            view.getPlaylists().setItems(
                    FXCollections.observableArrayList(service.getPlaylists()));

            if (selectedPlaylist != null) {
                for (Playlist playlist : view.getPlaylists().getItems()) {
                    if (playlist.getId() == selectedPlaylist.getId()) {
                        view.getPlaylists().getSelectionModel().select(playlist);
                        break;
                    }
                }
            }

            refreshPlaylistSongs();
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private void refreshPlaylistSongs() {
        Playlist playlist = view.getPlaylists().getSelectionModel().getSelectedItem();

        try {
            List<Song> songs;
            if (playlist == null) {
                songs = new ArrayList<>();
            } else {
                songs = service.getPlaylistSongs(playlist);
            }

            view.getPlaylistSongs().setItems(FXCollections.observableArrayList(songs));
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private void filterSongs() {
        if (view.getFilterButton().getText().equals("Filter")) {
            applyFilter();
        } else {
            view.getFilterField().clear();
            view.getFilterButton().setText("Filter");
            refreshSongs();
        }
    }

    private void applyFilter() {
        String query = view.getFilterField().getText().trim().toLowerCase();

        try {
            List<Song> matches = new ArrayList<>();
            for (Song song : service.getSongs()) {
                boolean titleMatches = song.getTitle().toLowerCase().contains(query);
                boolean artistMatches = song.getArtist().toLowerCase().contains(query);
                if (titleMatches || artistMatches) {
                    matches.add(song);
                }
            }

            view.getSongTable().setItems(FXCollections.observableArrayList(matches));
            view.getFilterButton().setText("Clear");
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private void editSelectedSong() {
        Song song = view.getSongTable().getSelectionModel().getSelectedItem();
        if (song != null) {
            editSong(song);
        }
    }

    private void editSong(Song existingSong) {
        Optional<Song> result = SongDialog.showAndWait(
                view.getRoot().getScene().getWindow(), existingSong);

        if (result.isPresent()) {
            saveSong(result.get());
        }
    }

    private void saveSong(Song song) {
        try {
            service.saveSong(song);
            refreshSongs();
            refreshPlaylistSongs();
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private void deleteSong() {
        Song song = view.getSongTable().getSelectionModel().getSelectedItem();
        if (song == null) {
            return;
        }

        String question = "Delete '" + song.getTitle()
                + "'? It will also be removed from playlists.";
        if (confirm(question)) {
            try {
                service.deleteSong(song);
                refreshSongs();
                refreshPlaylistSongs();
            } catch (Exception exception) {
                showError(exception);
            }
        }
    }

    private void editSelectedPlaylist() {
        Playlist playlist = view.getPlaylists().getSelectionModel().getSelectedItem();
        if (playlist != null) {
            editPlaylist(playlist);
        }
    }

    private void editPlaylist(Playlist existingPlaylist) {
        String currentName = "";
        if (existingPlaylist != null) {
            currentName = existingPlaylist.getName();
        }

        TextInputDialog dialog = new TextInputDialog(currentName);
        if (existingPlaylist == null) {
            dialog.setTitle("New Playlist");
        } else {
            dialog.setTitle("Edit Playlist");
        }
        dialog.setHeaderText("Enter a playlist name");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            savePlaylist(result.get(), existingPlaylist);
        }
    }

    private void savePlaylist(String name, Playlist existingPlaylist) {
        try {
            Playlist savedPlaylist = service.savePlaylist(name, existingPlaylist);
            refreshPlaylists();

            for (Playlist playlist : view.getPlaylists().getItems()) {
                if (playlist.getId() == savedPlaylist.getId()) {
                    view.getPlaylists().getSelectionModel().select(playlist);
                    break;
                }
            }
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private void deletePlaylist() {
        Playlist playlist = view.getPlaylists().getSelectionModel().getSelectedItem();
        if (playlist == null) {
            return;
        }

        String question = "Delete playlist '" + playlist.getName()
                + "'? The songs will stay in your library.";
        if (confirm(question)) {
            try {
                service.deletePlaylist(playlist);
                view.getPlaylists().getSelectionModel().clearSelection();
                refreshPlaylists();
            } catch (Exception exception) {
                showError(exception);
            }
        }
    }

    private void addSongToPlaylist() {
        Playlist playlist = view.getPlaylists().getSelectionModel().getSelectedItem();
        Song song = view.getSongTable().getSelectionModel().getSelectedItem();

        if (playlist == null || song == null) {
            showMessage("Select a playlist and a song first.");
            return;
        }

        try {
            service.addSong(playlist, song);
            refreshPlaylistSongs();
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private void removePlaylistSong() {
        Playlist playlist = view.getPlaylists().getSelectionModel().getSelectedItem();
        Song song = view.getPlaylistSongs().getSelectionModel().getSelectedItem();
        if (playlist == null || song == null) {
            return;
        }

        try {
            service.removeSong(playlist, song);
            refreshPlaylistSongs();
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private void movePlaylistSong(int direction) {
        Playlist playlist = view.getPlaylists().getSelectionModel().getSelectedItem();
        Song selectedSong = view.getPlaylistSongs().getSelectionModel().getSelectedItem();
        if (playlist == null || selectedSong == null) {
            return;
        }

        try {
            service.moveSong(playlist, selectedSong, direction);
            refreshPlaylistSongs();

            for (Song song : view.getPlaylistSongs().getItems()) {
                if (song.getId() == selectedSong.getId()) {
                    view.getPlaylistSongs().getSelectionModel().select(song);
                    break;
                }
            }
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private List<Song> getCurrentQueue() {
        Playlist playlist = view.getPlaylists().getSelectionModel().getSelectedItem();
        if (playlist != null) {
            return new ArrayList<>(view.getPlaylistSongs().getItems());
        }

        return new ArrayList<>(view.getSongTable().getItems());
    }

    private void playSelectedSong() {
        Playlist playlist = view.getPlaylists().getSelectionModel().getSelectedItem();
        Song song;

        if (playlist == null) {
            song = view.getSongTable().getSelectionModel().getSelectedItem();
        } else {
            song = view.getPlaylistSongs().getSelectionModel().getSelectedItem();
        }

        if (song == null) {
            showMessage("Select a song to play.");
            return;
        }

        playSong(song);
    }

    private void playSong(Song song) {
        try {
            stopPlayer();
            File file = new File(song.getFilePath());
            if (!file.isFile()) {
                showMessage("The song file could not be found:\n" + song.getFilePath());
                return;
            }

            player = new MediaPlayer(new Media(file.toURI().toString()));
            currentSongId = song.getId();
            view.getNowPlaying().setText(
                    "Playing: " + song.getTitle() + " — " + song.getArtist());
            player.setOnEndOfMedia(() -> playRelative(1));
            player.setOnError(() -> showMessage(
                    "Could not play this file. Try a WAV or MP3 file."));
            player.play();
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private void pausePlayer() {
        if (player != null) {
            player.pause();
        }
    }

    private void playRelative(int direction) {
        List<Song> queue = getCurrentQueue();
        if (queue.isEmpty()) {
            return;
        }

        int currentIndex = -1;
        for (int i = 0; i < queue.size(); i++) {
            if (queue.get(i).getId() == currentSongId) {
                currentIndex = i;
                break;
            }
        }

        int nextIndex = 0;
        if (currentIndex >= 0) {
            nextIndex = currentIndex + direction;

            if (nextIndex < 0) {
                nextIndex = queue.size() - 1;
            } else if (nextIndex >= queue.size()) {
                nextIndex = 0;
            }
        }

        playSong(queue.get(nextIndex));
    }

    private void stopPlayer() {
        if (player != null) {
            player.stop();
            player.dispose();
            player = null;
        }

        view.getNowPlaying().setText("No song playing");
    }

    private boolean confirm(String question) {
        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION, question, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.showAndWait();
    }

    private void showError(Exception exception) {
        String message = exception.getMessage();
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.showAndWait();
    }
}
