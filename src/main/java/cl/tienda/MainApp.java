package cl.tienda;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("/cl/tienda/view/MainView.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 960, 560);
        stage.setTitle("Tienda de Videojuegos Digitales - DSY1102");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
