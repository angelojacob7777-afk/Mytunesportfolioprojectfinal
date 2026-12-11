package practise.mytunes.gui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import practise.mytunes.entity.Song;

import java.io.File;
import java.util.Optional;

// shows the form for adding or changing a song.
public class SongDialog {

    public static Optional<Song> showAndWait(Window owner, Song existingSong) {
        Dialog<Song> dialog = new Dialog<>();
        dialog.initOwner(owner);

        if (existingSong == null) {
            dialog.setTitle("New Song");
        } else {
            dialog.setTitle("Edit Song");
        }

        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        TextField titleField = new TextField(getValue(existingSong, "title"));
        TextField artistField = new TextField(getValue(existingSong, "artist"));
        TextField categoryField = new TextField(getValue(existingSong, "category"));
        TextField durationField = new TextField(getValue(existingSong, "duration"));
        TextField fileField = new TextField(getValue(existingSong, "file"));

        Button browseButton = new Button("Browse…");
        browseButton.setOnAction(event -> chooseFile(owner, fileField));

        GridPane form = makeForm(
                titleField, artistField, categoryField, durationField, fileField, browseButton);
        dialog.getDialogPane().setContent(form);
        dialog.setResultConverter(button -> {
            if (button != saveButton) {
                return null;
            }

            int songId = existingSong == null ? 0 : existingSong.getId();
            return new Song(
                    songId,
                    titleField.getText().trim(),
                    artistField.getText().trim(),
                    categoryField.getText().trim(),
                    durationField.getText().trim(),
                    fileField.getText().trim());
        });

        return dialog.showAndWait();
    }

    private static GridPane makeForm(
            TextField titleField,
            TextField artistField,
            TextField categoryField,
            TextField durationField,
            TextField fileField,
            Button browseButton) {
        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.setPadding(new Insets(10));
        form.addRow(0, new Label("Title"), titleField);
        form.addRow(1, new Label("Artist"), artistField);
        form.addRow(2, new Label("Category"), categoryField);
        form.addRow(3, new Label("Time (e.g. 3:45)"), durationField);

        HBox fileRow = new HBox(6, fileField, browseButton);
        HBox.setHgrow(fileField, Priority.ALWAYS);
        form.addRow(4, new Label("File"), fileRow);
        return form;
    }

    private static String getValue(Song song, String field) {
        if (song == null) {
            return "";
        }

        if (field.equals("title")) {
            return song.getTitle();
        }
        if (field.equals("artist")) {
            return song.getArtist();
        }
        if (field.equals("category")) {
            return song.getCategory();
        }
        if (field.equals("duration")) {
            return song.getDuration();
        }
        return song.getFilePath();
    }

    private static void chooseFile(Window owner, TextField fileField) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a song file");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Music files", "*.wav", "*.mp3"));

        File chosenFile = chooser.showOpenDialog(owner);
        if (chosenFile != null) {
            fileField.setText(chosenFile.getAbsolutePath());
        }
    }
}
