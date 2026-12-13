package cl.duoc.videogamestore;

import cl.duoc.videogamestore.util.Tema;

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
        Scene escena = new Scene(root, 1160, 680);
        Tema.aplicarHojaEstilos(escena);
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
