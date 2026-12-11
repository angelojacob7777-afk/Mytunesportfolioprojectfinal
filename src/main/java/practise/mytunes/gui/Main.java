package practise.mytunes.gui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import practise.mytunes.business.MusicService;
import practise.mytunes.dataaccess.Database;
import practise.mytunes.dataaccess.MusicDao;

// starts the mytunes app.
public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Database database = new Database();
        MusicDao musicDao = new MusicDao(database);
        MusicService musicService = new MusicService(musicDao);

        MainView mainView = new MainView();
        MainController controller = new MainController(musicService, mainView);
        controller.loadData();

        Scene scene = new Scene(mainView.getRoot());
        scene.getStylesheets().add(getClass().getResource("mytunes.css").toExternalForm());

        stage.setTitle("MyTunes");
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
