package cl.duoc.huellasur;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/cl/duoc/huellasur/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1120, 680);
        stage.setTitle("Clínica Veterinaria HuellaSur - Gestión de Atenciones (DSY1102)");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(620);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
