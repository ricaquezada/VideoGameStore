package cl.duoc.videogamestore;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(
                getClass().getResource("/cl/duoc/videogamestore/view/MainView.fxml"));
        stage.setTitle("VideoGameStore - Tienda de videojuegos");
        stage.setScene(new Scene(root, 1160, 680));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
