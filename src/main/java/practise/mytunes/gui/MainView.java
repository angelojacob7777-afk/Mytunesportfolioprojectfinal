package practise.mytunes.gui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import practise.mytunes.entity.Playlist;
import practise.mytunes.entity.Song;

// builds the controls and layout for the main window.
public class MainView {
    private final BorderPane root = new BorderPane();
    private final ListView<Playlist> playlists = new ListView<>();
    private final ListView<Song> playlistSongs = new ListView<>();
    private final TableView<Song> songTable = new TableView<>();
    private final TextField filterField = new TextField();
    private final Button filterButton = new Button("Filter");
    private final Label nowPlaying = new Label("No song playing");

    private final Button newPlaylistButton = new Button("New…");
    private final Button editPlaylistButton = new Button("Edit…");
    private final Button deletePlaylistButton = new Button("Delete");
    private final Button addToPlaylistButton = new Button("← Add selected library song");
    private final Button moveUpButton = new Button("↑");
    private final Button moveDownButton = new Button("↓");
    private final Button removeFromPlaylistButton = new Button("Delete song from playlist");
    private final Button newSongButton = new Button("New…");
    private final Button editSongButton = new Button("Edit…");
    private final Button deleteSongButton = new Button("Delete");
    private final Button previousButton = new Button("|◀");
    private final Button playButton = new Button("Play");
    private final Button pauseButton = new Button("Pause");
    private final Button stopButton = new Button("Stop");
    private final Button nextButton = new Button("▶|");

    public MainView() {
        buildWindow();
    }

    private void buildWindow() {
        root.getStyleClass().add("app-root");
        root.setPadding(new Insets(16));
        root.setTop(makeHeader());
        root.setLeft(makePlaylistPanel());
        root.setCenter(makePlaylistSongsPanel());
        root.setRight(makeSongPanel());
        root.setBottom(makePlayerPanel());
        root.setPrefSize(1120, 680);

        BorderPane.setMargin(root.getTop(), new Insets(0, 0, 14, 0));
        BorderPane.setMargin(root.getLeft(), new Insets(0, 10, 0, 0));
        BorderPane.setMargin(root.getCenter(), new Insets(0, 10, 0, 0));
        BorderPane.setMargin(root.getRight(), new Insets(0, 0, 0, 10));
        BorderPane.setMargin(root.getBottom(), new Insets(14, 0, 0, 0));
    }

    private VBox makeHeader() {
        Label title = new Label("MyTunes");
        title.getStyleClass().add("app-title");

        Label subtitle = new Label("Your music library");
        subtitle.getStyleClass().add("app-subtitle");

        return new VBox(3, title, subtitle);
    }

    private VBox makePlaylistPanel() {
        VBox panel = new VBox(8);
        panel.getStyleClass().add("panel");
        panel.setPrefWidth(210);
        panel.getChildren().add(makeSectionTitle("Playlists"));

        VBox.setVgrow(playlists, Priority.ALWAYS);
        setButtonWidth(newPlaylistButton);
        setButtonWidth(editPlaylistButton);
        setButtonWidth(deletePlaylistButton);
        panel.getChildren().addAll(
                playlists, newPlaylistButton, editPlaylistButton, deletePlaylistButton);

        return panel;
    }

    private VBox makePlaylistSongsPanel() {
        VBox panel = new VBox(8);
        panel.getStyleClass().add("panel");
        panel.setPrefWidth(250);
        panel.getChildren().add(makeSectionTitle("Songs in playlist"));

        VBox.setVgrow(playlistSongs, Priority.ALWAYS);
        setButtonWidth(addToPlaylistButton);
        setButtonWidth(moveUpButton);
        setButtonWidth(moveDownButton);
        setButtonWidth(removeFromPlaylistButton);
        panel.getChildren().addAll(
                addToPlaylistButton,
                playlistSongs,
                moveUpButton,
                moveDownButton,
                removeFromPlaylistButton);

        return panel;
    }

    private VBox makeSongPanel() {
        VBox panel = new VBox(8);
        panel.getStyleClass().add("panel");

        filterField.setPromptText("Title or artist");
        HBox filterPanel = new HBox(8, filterField, filterButton);
        HBox.setHgrow(filterField, Priority.ALWAYS);
        songTable.setPlaceholder(new Label("Your library is empty. Select New… to add a song."));
        addSongColumns();
        VBox.setVgrow(songTable, Priority.ALWAYS);

        HBox songButtons = new HBox(
                8, newSongButton, editSongButton, deleteSongButton);
        panel.getChildren().addAll(filterPanel, songTable, songButtons);

        return panel;
    }

    private void addSongColumns() {
        TableColumn<Song, String> titleColumn = new TableColumn<>("Title");
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Song, String> artistColumn = new TableColumn<>("Artist");
        artistColumn.setCellValueFactory(new PropertyValueFactory<>("artist"));

        TableColumn<Song, String> categoryColumn = new TableColumn<>("Category");
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Song, String> durationColumn = new TableColumn<>("Time");
        durationColumn.setCellValueFactory(new PropertyValueFactory<>("duration"));

        songTable.getColumns().addAll(
                titleColumn, artistColumn, categoryColumn, durationColumn);
        songTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private HBox makePlayerPanel() {
        HBox playerPanel = new HBox(
                10, previousButton, playButton, pauseButton, stopButton, nextButton, nowPlaying);
        playerPanel.getStyleClass().add("player-panel");
        nowPlaying.getStyleClass().add("now-playing");
        HBox.setHgrow(nowPlaying, Priority.ALWAYS);
        playerPanel.setPadding(new Insets(12));
        return playerPanel;
    }

    private Label makeSectionTitle(String text) {
        Label title = new Label(text);
        title.getStyleClass().add("section-title");
        return title;
    }

    private void setButtonWidth(Button button) {
        button.setMaxWidth(Double.MAX_VALUE);
    }

    public BorderPane getRoot() { return root; }
    public ListView<Playlist> getPlaylists() { return playlists; }
    public ListView<Song> getPlaylistSongs() { return playlistSongs; }
    public TableView<Song> getSongTable() { return songTable; }
    public TextField getFilterField() { return filterField; }
    public Button getFilterButton() { return filterButton; }
    public Label getNowPlaying() { return nowPlaying; }
    public Button getNewPlaylistButton() { return newPlaylistButton; }
    public Button getEditPlaylistButton() { return editPlaylistButton; }
    public Button getDeletePlaylistButton() { return deletePlaylistButton; }
    public Button getAddToPlaylistButton() { return addToPlaylistButton; }
    public Button getMoveUpButton() { return moveUpButton; }
    public Button getMoveDownButton() { return moveDownButton; }
    public Button getRemoveFromPlaylistButton() { return removeFromPlaylistButton; }
    public Button getNewSongButton() { return newSongButton; }
    public Button getEditSongButton() { return editSongButton; }
    public Button getDeleteSongButton() { return deleteSongButton; }
    public Button getPreviousButton() { return previousButton; }
    public Button getPlayButton() { return playButton; }
    public Button getPauseButton() { return pauseButton; }
    public Button getStopButton() { return stopButton; }
    public Button getNextButton() { return nextButton; }
}
